package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LevelCatalog
import com.example.data.PlayerPreferencesRepository
import com.example.engine.GamePhysicsEngine
import com.example.engine.SoundEngine
import com.example.model.GameSfxEvent
import com.example.model.GameWorldState
import com.example.model.LevelDefinition
import com.example.model.LobbyPlayer
import com.example.model.MultiplayerRole
import com.example.model.MultiplayerState
import com.example.model.PlayerInput
import com.example.model.PlayerProfile
import com.example.model.PlayerState
import com.example.network.LanMultiplayerManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AppScreen {
    data object Home : AppScreen
    data object SeasonSelect : AppScreen
    data object MultiplayerLobby : AppScreen
    data object Shop : AppScreen
    data object Settings : AppScreen
    data class Gameplay(val levelId: String, val isMultiplayer: Boolean) : AppScreen
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PlayerPreferencesRepository(application)
    private val physics = GamePhysicsEngine()
    val soundEngine = SoundEngine()
    val lanManager = LanMultiplayerManager(application)

    val localPlayerId: String = UUID.randomUUID().toString().take(10)

    val profile: StateFlow<PlayerProfile> = prefsRepo.profileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PlayerProfile()
    )

    val multiplayerState: StateFlow<MultiplayerState> = lanManager.state

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedSeasonId = MutableStateFlow("s1")
    val selectedSeasonId: StateFlow<String> = _selectedSeasonId.asStateFlow()

    private val _worldState = MutableStateFlow(GameWorldState("s1_l1"))
    val worldState: StateFlow<GameWorldState> = _worldState.asStateFlow()

    private val _lastAwardedCoins = MutableStateFlow(0)
    val lastAwardedCoins: StateFlow<Int> = _lastAwardedCoins.asStateFlow()

    // In Solo mode with Duo Companion enabled, user can swap between Cat 1 and Cat 2
    private val _controlledSoloPlayerId = MutableStateFlow(localPlayerId)
    val controlledSoloPlayerId: StateFlow<String> = _controlledSoloPlayerId.asStateFlow()

    private var localMoveDir: Int = 0
    private var localJumpHeld: Boolean = false
    private var localJumpJustPressed: Boolean = false

    private var gameLoopJob: Job? = null
    private var stageClearRecorded = false

    init {
        viewModelScope.launch {
            profile.collect { p ->
                soundEngine.enabled = p.soundEnabled
                if (lanManager.state.value.role == MultiplayerRole.HOST && !lanManager.state.value.inActiveMatch) {
                    lanManager.updateHostProfile(
                        LobbyPlayer(
                            id = localPlayerId,
                            name = p.playerName,
                            characterId = p.selectedCharacterId,
                            colorId = p.selectedColorId,
                            accessoryId = p.selectedAccessoryId,
                            isHost = true
                        )
                    )
                }
            }
        }

        // Listen for incoming world snapshots when acting as Multiplayer Client
        viewModelScope.launch {
            lanManager.clientWorldSnapshots.collect { snapshot ->
                _worldState.value = snapshot
                snapshot.sfxEvents.forEach { soundEngine.play(it) }
                if (snapshot.stageCleared && !stageClearRecorded) {
                    stageClearRecorded = true
                    val lvl = LevelCatalog.levelById(snapshot.levelId)
                    val earned = prefsRepo.recordStageClear(lvl.id, lvl.rewardCoins)
                    _lastAwardedCoins.value = earned
                } else if (!snapshot.stageCleared) {
                    stageClearRecorded = false
                }
            }
        }

        // Listen for Host start/return commands when acting as Client
        viewModelScope.launch {
            lanManager.clientEvents.collect { evt ->
                if (evt.startsWith("start:")) {
                    val lvlId = evt.removePrefix("start:")
                    stageClearRecorded = false
                    _lastAwardedCoins.value = 0
                    _currentScreen.value = AppScreen.Gameplay(lvlId, isMultiplayer = true)
                } else if (evt == "lobby_return") {
                    _currentScreen.value = AppScreen.MultiplayerLobby
                }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen is AppScreen.MultiplayerLobby) {
            lanManager.refreshLocalIps()
            if (lanManager.state.value.role == MultiplayerRole.NONE) {
                lanManager.startDiscovery()
            }
        }
        _currentScreen.value = screen
    }

    fun selectSeason(seasonId: String) {
        _selectedSeasonId.value = seasonId
    }

    fun goBackHome() {
        stopGameLoop()
        if (lanManager.state.value.role != MultiplayerRole.NONE) {
            lanManager.stopAll()
        }
        _currentScreen.value = AppScreen.Home
    }

    // ================= SETTINGS & SHOP =================

    fun updatePlayerName(name: String) {
        viewModelScope.launch { prefsRepo.updatePlayerName(name) }
    }

    fun setShowNamesAbovePlayers(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowNamesAbovePlayers(show) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
    }

    fun setSoloDuoCompanion(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoloDuoCompanion(enabled) }
    }

    fun setHudOpacity(opacity: Float) {
        viewModelScope.launch { prefsRepo.setHudOpacity(opacity) }
    }

    fun setHudScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setHudScale(scale) }
    }

    fun buyOrSelectCharacter(characterId: String, price: Int) {
        viewModelScope.launch {
            val ok = prefsRepo.purchaseCharacter(characterId, price)
            if (ok) soundEngine.playCoin()
        }
    }

    fun buyOrSelectColor(colorId: String, price: Int) {
        viewModelScope.launch {
            val ok = prefsRepo.purchaseColor(colorId, price)
            if (ok) soundEngine.playCoin()
        }
    }

    fun buyOrSelectAccessory(accessoryId: String, price: Int) {
        viewModelScope.launch {
            val ok = prefsRepo.purchaseAccessory(accessoryId, price)
            if (ok) soundEngine.playCoin()
        }
    }

    // ================= MULTIPLAYER LOBBY =================

    fun hostRoom(roomName: String) {
        val p = profile.value
        val hostPlayer = LobbyPlayer(
            id = localPlayerId,
            name = p.playerName,
            characterId = p.selectedCharacterId,
            colorId = p.selectedColorId,
            accessoryId = p.selectedAccessoryId,
            isHost = true
        )
        lanManager.startHosting(hostPlayer, roomName, "s1_l1")
    }

    fun selectHostLevel(levelId: String) {
        lanManager.updateHostLevel(levelId)
    }

    fun joinRoom(ip: String, port: Int = LanMultiplayerManager.TCP_PORT) {
        val p = profile.value
        val me = LobbyPlayer(
            id = localPlayerId,
            name = p.playerName,
            characterId = p.selectedCharacterId,
            colorId = p.selectedColorId,
            accessoryId = p.selectedAccessoryId,
            isHost = false
        )
        lanManager.connectToHost(ip, port, me)
    }

    fun refreshRooms() {
        lanManager.startDiscovery()
    }

    fun leaveLobby() {
        stopGameLoop()
        lanManager.stopAll()
        _currentScreen.value = AppScreen.Home
    }

    // ================= GAMEPLAY START & CONTROLS =================

    fun startSoloLevel(levelId: String) {
        stopGameLoop()
        val level = LevelCatalog.levelById(levelId)
        val p = profile.value
        val players = mutableListOf(
            PlayerState(
                id = localPlayerId,
                name = p.playerName,
                characterId = p.selectedCharacterId,
                colorId = p.selectedColorId,
                accessoryId = p.selectedAccessoryId,
                x = level.spawnX,
                y = level.spawnY
            )
        )
        if (p.soloDuoCompanion) {
            val companionColor = if (p.selectedColorId == "blue") "mint" else "blue"
            players.add(
                PlayerState(
                    id = "${localPlayerId}_buddy",
                    name = "همراه پیکو",
                    characterId = if (p.selectedCharacterId == "cat") "koala" else "cat",
                    colorId = companionColor,
                    accessoryId = "none",
                    x = level.spawnX + 52f,
                    y = level.spawnY
                )
            )
        }
        _controlledSoloPlayerId.value = localPlayerId
        startAuthoritativeLoop(level, players, isMultiplayer = false)
        _currentScreen.value = AppScreen.Gameplay(level.id, isMultiplayer = false)
    }

    fun startMultiplayerMatch(levelId: String) {
        if (lanManager.state.value.role != MultiplayerRole.HOST) return
        val level = LevelCatalog.levelById(levelId)
        val lobbyPlayers = lanManager.state.value.players.ifEmpty {
            val p = profile.value
            listOf(
                LobbyPlayer(localPlayerId, p.playerName, p.selectedCharacterId, p.selectedColorId, p.selectedAccessoryId, isHost = true)
            )
        }
        val players = lobbyPlayers.mapIndexed { idx, lp ->
            PlayerState(
                id = lp.id,
                name = lp.name,
                characterId = lp.characterId,
                colorId = lp.colorId,
                accessoryId = lp.accessoryId,
                x = level.spawnX + idx * 50f,
                y = level.spawnY
            )
        }
        lanManager.hostBroadcastStartMatch(level.id)
        startAuthoritativeLoop(level, players, isMultiplayer = true)
        _currentScreen.value = AppScreen.Gameplay(level.id, isMultiplayer = true)
    }

    fun restartCurrentLevel() {
        val scr = _currentScreen.value as? AppScreen.Gameplay ?: return
        if (!scr.isMultiplayer) {
            startSoloLevel(scr.levelId)
        } else if (lanManager.state.value.role == MultiplayerRole.HOST) {
            startMultiplayerMatch(scr.levelId)
        }
    }

    fun goToNextLevel() {
        val scr = _currentScreen.value as? AppScreen.Gameplay ?: return
        val next = LevelCatalog.nextLevel(scr.levelId)
        if (next == null) {
            exitGameplay()
            return
        }
        if (!scr.isMultiplayer) {
            startSoloLevel(next.id)
        } else if (lanManager.state.value.role == MultiplayerRole.HOST) {
            lanManager.updateHostLevel(next.id)
            startMultiplayerMatch(next.id)
        }
    }

    fun exitGameplay() {
        stopGameLoop()
        val scr = _currentScreen.value as? AppScreen.Gameplay
        if (scr?.isMultiplayer == true) {
            if (lanManager.state.value.role == MultiplayerRole.HOST) {
                lanManager.hostBroadcastReturnLobby()
                _currentScreen.value = AppScreen.MultiplayerLobby
            } else {
                lanManager.stopAll()
                _currentScreen.value = AppScreen.Home
            }
        } else {
            _currentScreen.value = AppScreen.SeasonSelect
        }
    }

    fun switchSoloControlledCat() {
        val players = _worldState.value.players
        if (players.size <= 1) return
        val current = _controlledSoloPlayerId.value
        val next = players.firstOrNull { it.id != current } ?: return
        _controlledSoloPlayerId.value = next.id
        localMoveDir = 0
        localJumpHeld = false
    }

    fun updateInput(moveDir: Int, jumpHeld: Boolean, jumpJustPressed: Boolean) {
        localMoveDir = moveDir
        localJumpHeld = jumpHeld
        if (jumpJustPressed) {
            localJumpJustPressed = true
        }
        val scr = _currentScreen.value as? AppScreen.Gameplay ?: return
        if (scr.isMultiplayer && lanManager.state.value.role == MultiplayerRole.CLIENT) {
            lanManager.sendClientInput(
                localPlayerId,
                PlayerInput(moveDir, jumpHeld, jumpJustPressed)
            )
        }
    }

    private fun startAuthoritativeLoop(
        level: LevelDefinition,
        players: List<PlayerState>,
        isMultiplayer: Boolean
    ) {
        stopGameLoop()
        stageClearRecorded = false
        _lastAwardedCoins.value = 0
        _worldState.value = physics.createInitialState(level, players)

        gameLoopJob = viewModelScope.launch {
            var lastTimeNs = System.nanoTime()
            var networkTick = 0
            while (isActive) {
                val nowNs = System.nanoTime()
                val dt = ((nowNs - lastTimeNs) / 1_000_000_000f).coerceIn(0.005f, 0.033f)
                lastTimeNs = nowNs

                val localInput = PlayerInput(
                    moveDir = localMoveDir,
                    jumpHeld = localJumpHeld,
                    jumpJustPressed = localJumpJustPressed
                )
                localJumpJustPressed = false

                val activeTargetId = if (isMultiplayer) localPlayerId else _controlledSoloPlayerId.value
                val allInputs = mutableMapOf<String, PlayerInput>()
                if (isMultiplayer) {
                    allInputs.putAll(lanManager.getRemotePlayerInputs())
                }
                allInputs[activeTargetId] = localInput

                val nextState = physics.step(_worldState.value, level, allInputs, dt)
                _worldState.value = nextState

                nextState.sfxEvents.forEach { soundEngine.play(it) }

                if (nextState.stageCleared && !stageClearRecorded) {
                    stageClearRecorded = true
                    val earned = prefsRepo.recordStageClear(level.id, level.rewardCoins)
                    _lastAwardedCoins.value = earned
                }

                if (isMultiplayer) {
                    networkTick++
                    // Broadcast at ~30Hz or immediately on important SFX/clear events
                    if (networkTick % 2 == 0 || nextState.sfxEvents.isNotEmpty() || nextState.stageCleared) {
                        lanManager.hostBroadcastWorldState(nextState)
                    }
                }

                delay(16L)
            }
        }
    }

    private fun stopGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = null
        localMoveDir = 0
        localJumpHeld = false
        localJumpJustPressed = false
    }

    override fun onCleared() {
        super.onCleared()
        stopGameLoop()
        lanManager.stopAll()
    }
}
