package com.example.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import com.example.model.ConnectionStatus
import com.example.model.DiscoveredRoom
import com.example.model.GameWorldState
import com.example.model.LobbyPlayer
import com.example.model.MultiplayerRole
import com.example.model.MultiplayerState
import com.example.model.PlayerInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap

class LanMultiplayerManager(private val context: Context) {

    companion object {
        const val TCP_PORT = 45454
        const val UDP_DISCOVERY_PORT = 45455
        const val NSD_TYPE = "_pikosquad._tcp."
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(MultiplayerState())
    val state: StateFlow<MultiplayerState> = _state.asStateFlow()

    private val _clientWorldSnapshots = MutableSharedFlow<GameWorldState>(extraBufferCapacity = 16)
    val clientWorldSnapshots: SharedFlow<GameWorldState> = _clientWorldSnapshots.asSharedFlow()

    private val _clientEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val clientEvents: SharedFlow<String> = _clientEvents.asSharedFlow()

    private val clientInputs = ConcurrentHashMap<String, PlayerInput>()
    private val connectedClients = ConcurrentHashMap<String, ClientConnection>()

    private var serverSocket: ServerSocket? = null
    private var udpSocket: DatagramSocket? = null
    private var clientSocket: Socket? = null
    private var clientWriter: PrintWriter? = null
    private var multicastLock: WifiManager.MulticastLock? = null

    private var nsdManager: NsdManager? = null
    private var nsdRegListener: NsdManager.RegistrationListener? = null
    private var nsdDiscoveryListener: NsdManager.DiscoveryListener? = null

    private var acceptJob: Job? = null
    private var beaconJob: Job? = null
    private var discoveryJob: Job? = null
    private var clientReadJob: Job? = null

    fun refreshLocalIps() {
        val ips = detectLocalIpv4Addresses()
        _state.update { it.copy(localIps = ips) }
    }

    fun getRemotePlayerInputs(): Map<String, PlayerInput> {
        val copy = clientInputs.toMap()
        // Consume one-shot jumpJustPressed flags after reading
        clientInputs.forEach { (id, inp) ->
            if (inp.jumpJustPressed) {
                clientInputs[id] = inp.copy(jumpJustPressed = false)
            }
        }
        return copy
    }

    fun startHosting(hostPlayer: LobbyPlayer, roomName: String, levelId: String) {
        stopAll()
        acquireMulticastLock()
        val ips = detectLocalIpv4Addresses()
        val cleanRoom = roomName.trim().ifEmpty { "اتاق ${hostPlayer.name}" }
        _state.value = MultiplayerState(
            role = MultiplayerRole.HOST,
            status = ConnectionStatus.HOSTING,
            localIps = ips,
            roomName = cleanRoom,
            selectedLevelId = levelId,
            players = listOf(hostPlayer.copy(isHost = true)),
            errorMessage = null
        )

        acceptJob = scope.launch {
            try {
                val srv = ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress(TCP_PORT))
                }
                serverSocket = srv
                while (isActive && !srv.isClosed) {
                    val sock = srv.accept()
                    sock.tcpNoDelay = true
                    launch { handleIncomingClient(sock) }
                }
            } catch (t: Throwable) {
                if (isActive) {
                    _state.update {
                        it.copy(
                            status = ConnectionStatus.ERROR,
                            errorMessage = "خطا در راه‌اندازی سرور لوکال: ${t.localizedMessage ?: "پورت اشغال است"}"
                        )
                    }
                }
            }
        }

        // UDP Beacon + Probe responder for both Wi-Fi & Mobile Hotspot
        beaconJob = scope.launch {
            try {
                val ds = DatagramSocket(UDP_DISCOVERY_PORT).apply {
                    reuseAddress = true
                    broadcast = true
                    soTimeout = 1000
                }
                udpSocket = ds
                val buf = ByteArray(1024)
                var lastBroadcast = 0L
                while (isActive && !ds.isClosed) {
                    val now = System.currentTimeMillis()
                    if (now - lastBroadcast >= 1100L) {
                        lastBroadcast = now
                        broadcastHostBeacon(ds)
                    }
                    try {
                        val packet = DatagramPacket(buf, buf.size)
                        ds.receive(packet)
                        val msg = String(packet.data, 0, packet.length, Charsets.UTF_8)
                        if (msg.startsWith("PIKO_DISCOVER")) {
                            sendHostBeaconTo(ds, packet.address, packet.port)
                        }
                    } catch (_: Throwable) {
                        // Socket timeout is expected every 1s
                    }
                }
            } catch (_: Throwable) {
                // UDP port busy is non-fatal since direct IP & NSD still work
            }
        }

        registerNsdService(cleanRoom)
    }

    fun updateHostLevel(levelId: String) {
        if (_state.value.role != MultiplayerRole.HOST) return
        _state.update { it.copy(selectedLevelId = levelId) }
        broadcastLobbyState()
    }

    fun updateHostProfile(hostPlayer: LobbyPlayer) {
        if (_state.value.role != MultiplayerRole.HOST) return
        _state.update { st ->
            val updated = st.players.map {
                if (it.id == hostPlayer.id) hostPlayer.copy(isHost = true) else it
            }
            st.copy(players = updated)
        }
        broadcastLobbyState()
    }

    fun hostBroadcastStartMatch(levelId: String) {
        _state.update { it.copy(selectedLevelId = levelId, inActiveMatch = true) }
        val payload = NetworkSerializer.encodeStartMatch(levelId)
        broadcastTcpLine(payload)
    }

    fun hostBroadcastReturnLobby() {
        _state.update { it.copy(inActiveMatch = false) }
        broadcastTcpLine(NetworkSerializer.encodeReturnLobby())
    }

    fun hostBroadcastWorldState(worldState: GameWorldState) {
        if (connectedClients.isEmpty()) return
        val line = NetworkSerializer.encodeWorldState(worldState)
        broadcastTcpLine(line)
    }

    fun startDiscovery() {
        if (_state.value.role == MultiplayerRole.HOST) return
        stopDiscoveryOnly()
        acquireMulticastLock()
        _state.update { it.copy(localIps = detectLocalIpv4Addresses(), errorMessage = null) }

        discoveryJob = scope.launch {
            var ds: DatagramSocket? = null
            try {
                ds = DatagramSocket().apply {
                    broadcast = true
                    soTimeout = 700
                }
                udpSocket = ds
                val probe = "PIKO_DISCOVER".toByteArray(Charsets.UTF_8)
                val targets = collectBroadcastAddresses()
                val buf = ByteArray(2048)
                var lastProbe = 0L

                while (isActive) {
                    val now = System.currentTimeMillis()
                    if (now - lastProbe >= 1200L) {
                        lastProbe = now
                        for (addr in targets) {
                            runCatching {
                                ds.send(DatagramPacket(probe, probe.size, addr, UDP_DISCOVERY_PORT))
                            }
                        }
                        // Prune rooms unseen for > 5 seconds
                        _state.update { st ->
                            st.copy(discoveredRooms = st.discoveredRooms.filter { now - it.lastSeenMs < 5500L })
                        }
                    }

                    try {
                        val packet = DatagramPacket(buf, buf.size)
                        ds.receive(packet)
                        val msg = String(packet.data, 0, packet.length, Charsets.UTF_8)
                        if (msg.startsWith("{")) {
                            val obj = JSONObject(msg)
                            if (obj.optString("t") == "beacon") {
                                val room = DiscoveredRoom(
                                    roomName = obj.optString("room", "اتاق پیکو"),
                                    hostName = obj.optString("host", "میزبان"),
                                    hostIp = packet.address.hostAddress ?: obj.optString("ip"),
                                    port = obj.optInt("port", TCP_PORT),
                                    playerCount = obj.optInt("cnt", 1),
                                    lastSeenMs = System.currentTimeMillis()
                                )
                                upsertDiscoveredRoom(room)
                            }
                        }
                    } catch (_: Throwable) {
                        // Receive timeout
                    }
                }
            } catch (_: Throwable) {
            } finally {
                runCatching { ds?.close() }
            }
        }

        // Also listen passively on UDP_DISCOVERY_PORT for active host beacons
        scope.launch {
            var listener: DatagramSocket? = null
            try {
                listener = DatagramSocket(UDP_DISCOVERY_PORT).apply {
                    reuseAddress = true
                    soTimeout = 1000
                }
                val buf = ByteArray(2048)
                while (isActive && discoveryJob?.isActive == true) {
                    try {
                        val pkt = DatagramPacket(buf, buf.size)
                        listener.receive(pkt)
                        val msg = String(pkt.data, 0, pkt.length, Charsets.UTF_8)
                        if (msg.startsWith("{")) {
                            val obj = JSONObject(msg)
                            if (obj.optString("t") == "beacon") {
                                val room = DiscoveredRoom(
                                    roomName = obj.optString("room", "اتاق پیکو"),
                                    hostName = obj.optString("host", "میزبان"),
                                    hostIp = pkt.address.hostAddress ?: obj.optString("ip"),
                                    port = obj.optInt("port", TCP_PORT),
                                    playerCount = obj.optInt("cnt", 1),
                                    lastSeenMs = System.currentTimeMillis()
                                )
                                upsertDiscoveredRoom(room)
                            }
                        }
                    } catch (_: Throwable) {
                    }
                }
            } catch (_: Throwable) {
            } finally {
                runCatching { listener?.close() }
            }
        }

        startNsdDiscovery()
    }

    fun connectToHost(hostIp: String, port: Int = TCP_PORT, localPlayer: LobbyPlayer) {
        val cleanIp = hostIp.trim()
        if (cleanIp.isEmpty()) {
            _state.update { it.copy(errorMessage = "لطفاً آدرس IP میزبان را وارد کنید") }
            return
        }
        stopDiscoveryOnly()
        clientReadJob?.cancel()
        runCatching { clientSocket?.close() }

        _state.update {
            it.copy(
                role = MultiplayerRole.CLIENT,
                status = ConnectionStatus.CONNECTING,
                errorMessage = null
            )
        }

        clientReadJob = scope.launch {
            try {
                val sock = Socket()
                sock.connect(InetSocketAddress(cleanIp, port), 5000)
                sock.tcpNoDelay = true
                clientSocket = sock
                val writer = PrintWriter(sock.getOutputStream(), true)
                clientWriter = writer
                val reader = BufferedReader(InputStreamReader(sock.getInputStream()))

                // Send join packet
                writer.println(NetworkSerializer.encodeJoin(localPlayer))
                _state.update { it.copy(status = ConnectionStatus.CONNECTED) }

                while (isActive && !sock.isClosed) {
                    val line = reader.readLine() ?: break
                    val obj = runCatching { JSONObject(line) }.getOrNull() ?: continue
                    when (obj.optString("t")) {
                        "lobby" -> {
                            val roomName = obj.optString("room", "اتاق پیکو")
                            val lvl = obj.optString("lvl", "s1_l1")
                            val players = NetworkSerializer.decodeLobbyPlayers(obj.getJSONArray("players"))
                            _state.update {
                                it.copy(
                                    roomName = roomName,
                                    selectedLevelId = lvl,
                                    players = players
                                )
                            }
                        }
                        "start" -> {
                            val lvl = obj.optString("lvl", "s1_l1")
                            _state.update { it.copy(selectedLevelId = lvl, inActiveMatch = true) }
                            _clientEvents.tryEmit("start:$lvl")
                        }
                        "lobby_return" -> {
                            _state.update { it.copy(inActiveMatch = false) }
                            _clientEvents.tryEmit("lobby_return")
                        }
                        "state" -> {
                            val world = NetworkSerializer.decodeWorldState(obj)
                            _clientWorldSnapshots.tryEmit(world)
                        }
                    }
                }
                if (isActive) {
                    _state.update {
                        it.copy(
                            status = ConnectionStatus.ERROR,
                            inActiveMatch = false,
                            errorMessage = "ارتباط با میزبان قطع شد"
                        )
                    }
                }
            } catch (t: Throwable) {
                if (isActive) {
                    _state.update {
                        it.copy(
                            role = MultiplayerRole.NONE,
                            status = ConnectionStatus.ERROR,
                            inActiveMatch = false,
                            errorMessage = "اتصال ناموفق به $cleanIp (${t.localizedMessage ?: "مطمئن شوید هر دو به یک وای‌فای یا هات‌اسپات وصل هستید"})"
                        )
                    }
                }
            }
        }
    }

    fun sendClientInput(playerId: String, input: PlayerInput) {
        val writer = clientWriter ?: return
        scope.launch {
            runCatching {
                writer.println(NetworkSerializer.encodeInput(playerId, input))
            }
        }
    }

    fun stopAll() {
        acceptJob?.cancel()
        beaconJob?.cancel()
        stopDiscoveryOnly()
        clientReadJob?.cancel()

        runCatching { serverSocket?.close() }
        serverSocket = null
        runCatching { udpSocket?.close() }
        udpSocket = null
        runCatching { clientSocket?.close() }
        clientSocket = null
        clientWriter = null

        connectedClients.values.forEach { runCatching { it.socket.close() } }
        connectedClients.clear()
        clientInputs.clear()
        unregisterNsdService()
        releaseMulticastLock()

        _state.value = MultiplayerState(localIps = detectLocalIpv4Addresses())
    }

    private fun stopDiscoveryOnly() {
        discoveryJob?.cancel()
        discoveryJob = null
        stopNsdDiscovery()
    }

    private suspend fun handleIncomingClient(sock: Socket) {
        var joinedId: String? = null
        try {
            val writer = PrintWriter(sock.getOutputStream(), true)
            val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
            while (!sock.isClosed) {
                val line = reader.readLine() ?: break
                val obj = runCatching { JSONObject(line) }.getOrNull() ?: continue
                when (obj.optString("t")) {
                    "join" -> {
                        val id = obj.getString("id")
                        joinedId = id
                        val player = LobbyPlayer(
                            id = id,
                            name = obj.optString("name", "بازیکن"),
                            characterId = obj.optString("char", "cat"),
                            colorId = obj.optString("color", "blue"),
                            accessoryId = obj.optString("acc", "none"),
                            isHost = false
                        )
                        connectedClients[id] = ClientConnection(id, sock, writer)
                        _state.update { st ->
                            val filtered = st.players.filterNot { it.id == id }
                            st.copy(players = (filtered + player).take(8))
                        }
                        broadcastLobbyState()
                        if (_state.value.inActiveMatch) {
                            writer.println(NetworkSerializer.encodeStartMatch(_state.value.selectedLevelId))
                        }
                    }
                    "input" -> {
                        val id = obj.getString("id")
                        val prev = clientInputs[id] ?: PlayerInput()
                        val jp = obj.optBoolean("jp", false)
                        clientInputs[id] = PlayerInput(
                            moveDir = obj.optInt("dir", 0),
                            jumpHeld = obj.optBoolean("jh", false),
                            jumpJustPressed = prev.jumpJustPressed || jp
                        )
                    }
                }
            }
        } catch (_: Throwable) {
        } finally {
            joinedId?.let { id ->
                connectedClients.remove(id)
                clientInputs.remove(id)
                _state.update { st ->
                    st.copy(players = st.players.filterNot { it.id == id })
                }
                broadcastLobbyState()
            }
            runCatching { sock.close() }
        }
    }

    private fun broadcastLobbyState() {
        val st = _state.value
        val payload = NetworkSerializer.encodeLobby(st.roomName, st.selectedLevelId, st.players)
        broadcastTcpLine(payload)
    }

    private fun broadcastTcpLine(line: String) {
        connectedClients.values.forEach { conn ->
            runCatching { conn.writer.println(line) }
        }
    }

    private fun broadcastHostBeacon(ds: DatagramSocket) {
        val st = _state.value
        val hostName = st.players.firstOrNull { it.isHost }?.name ?: "میزبان"
        val json = JSONObject().apply {
            put("t", "beacon")
            put("room", st.roomName)
            put("host", hostName)
            put("ip", st.localIps.firstOrNull() ?: "")
            put("port", TCP_PORT)
            put("cnt", st.players.size)
        }.toString().toByteArray(Charsets.UTF_8)

        for (addr in collectBroadcastAddresses()) {
            runCatching {
                ds.send(DatagramPacket(json, json.size, addr, UDP_DISCOVERY_PORT))
            }
        }
    }

    private fun sendHostBeaconTo(ds: DatagramSocket, addr: InetAddress, port: Int) {
        val st = _state.value
        val hostName = st.players.firstOrNull { it.isHost }?.name ?: "میزبان"
        val json = JSONObject().apply {
            put("t", "beacon")
            put("room", st.roomName)
            put("host", hostName)
            put("ip", st.localIps.firstOrNull() ?: "")
            put("port", TCP_PORT)
            put("cnt", st.players.size)
        }.toString().toByteArray(Charsets.UTF_8)
        runCatching {
            ds.send(DatagramPacket(json, json.size, addr, port))
        }
    }

    private fun upsertDiscoveredRoom(room: DiscoveredRoom) {
        if (room.hostIp.isBlank()) return
        _state.update { st ->
            val others = st.discoveredRooms.filterNot { it.hostIp == room.hostIp }
            st.copy(discoveredRooms = (others + room).sortedBy { it.roomName })
        }
    }

    private fun registerNsdService(roomName: String) {
        runCatching {
            val mgr = context.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return
            nsdManager = mgr
            val info = NsdServiceInfo().apply {
                serviceName = "PikoSquad_$roomName".take(28)
                serviceType = NSD_TYPE
                port = TCP_PORT
            }
            val listener = object : NsdManager.RegistrationListener {
                override fun onServiceRegistered(serviceInfo: NsdServiceInfo?) {}
                override fun onRegistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {}
                override fun onServiceUnregistered(serviceInfo: NsdServiceInfo?) {}
                override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {}
            }
            nsdRegListener = listener
            mgr.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun unregisterNsdService() {
        runCatching {
            nsdRegListener?.let { nsdManager?.unregisterService(it) }
        }
        nsdRegListener = null
    }

    private fun startNsdDiscovery() {
        runCatching {
            val mgr = context.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return
            nsdManager = mgr
            val listener = object : NsdManager.DiscoveryListener {
                override fun onDiscoveryStarted(regType: String?) {}
                override fun onServiceFound(service: NsdServiceInfo?) {
                    if (service == null) return
                    if (service.serviceType.contains("pikosquad")) {
                        runCatching {
                            mgr.resolveService(service, object : NsdManager.ResolveListener {
                                override fun onResolveFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {}
                                override fun onServiceResolved(resolved: NsdServiceInfo?) {
                                    val ip = resolved?.host?.hostAddress ?: return
                                    val cleanName = resolved.serviceName.removePrefix("PikoSquad_")
                                    upsertDiscoveredRoom(
                                        DiscoveredRoom(
                                            roomName = cleanName,
                                            hostName = "میزبان لوکال",
                                            hostIp = ip,
                                            port = resolved.port,
                                            playerCount = 1
                                        )
                                    )
                                }
                            })
                        }
                    }
                }
                override fun onServiceLost(service: NsdServiceInfo?) {}
                override fun onDiscoveryStopped(serviceType: String?) {}
                override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) {}
                override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) {}
            }
            nsdDiscoveryListener = listener
            mgr.discoverServices(NSD_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun stopNsdDiscovery() {
        runCatching {
            nsdDiscoveryListener?.let { nsdManager?.stopServiceDiscovery(it) }
        }
        nsdDiscoveryListener = null
    }

    private fun detectLocalIpv4Addresses(): List<String> {
        val result = mutableListOf<String>()
        runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addrs = iface.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        addr.hostAddress?.let { result.add(it) }
                    }
                }
            }
        }
        // Prioritize typical Wi-Fi & Android Hotspot addresses (192.168.43.1, 192.168.x.x, 10.x.x.x)
        return result.distinct().sortedByDescending { ip ->
            when {
                ip.startsWith("192.168.43.") -> 3
                ip.startsWith("192.168.") -> 2
                ip.startsWith("10.") -> 1
                else -> 0
            }
        }
    }

    private fun collectBroadcastAddresses(): List<InetAddress> {
        val addrs = mutableSetOf<InetAddress>()
        runCatching { addrs.add(InetAddress.getByName("255.255.255.255")) }
        runCatching { addrs.add(InetAddress.getByName("192.168.43.255")) }
        runCatching { addrs.add(InetAddress.getByName("192.168.49.255")) }
        runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                for (ia in iface.interfaceAddresses) {
                    ia.broadcast?.let { addrs.add(it) }
                }
            }
        }
        return addrs.toList()
    }

    private fun acquireMulticastLock() {
        runCatching {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            if (multicastLock == null && wm != null) {
                multicastLock = wm.createMulticastLock("pikosquad_lan").apply {
                    setReferenceCounted(false)
                    acquire()
                }
            }
        }
    }

    private fun releaseMulticastLock() {
        runCatching {
            if (multicastLock?.isHeld == true) multicastLock?.release()
        }
        multicastLock = null
    }

    private data class ClientConnection(
        val id: String,
        val socket: Socket,
        val writer: PrintWriter
    )
}
