package com.example.model

data class DiscoveredRoom(
    val roomName: String,
    val hostName: String,
    val hostIp: String,
    val port: Int,
    val playerCount: Int,
    val maxPlayers: Int = 8,
    val lastSeenMs: Long = System.currentTimeMillis()
)

data class LobbyPlayer(
    val id: String,
    val name: String,
    val characterId: String = "cat",
    val colorId: String,
    val accessoryId: String,
    val isHost: Boolean = false,
    val isReady: Boolean = true
)

enum class MultiplayerRole {
    NONE,
    HOST,
    CLIENT
}

enum class ConnectionStatus {
    IDLE,
    HOSTING,
    CONNECTING,
    CONNECTED,
    ERROR
}

data class MultiplayerState(
    val role: MultiplayerRole = MultiplayerRole.NONE,
    val status: ConnectionStatus = ConnectionStatus.IDLE,
    val localIps: List<String> = emptyList(),
    val roomName: String = "اتاق پیکو",
    val selectedLevelId: String = "s1_l1",
    val players: List<LobbyPlayer> = emptyList(),
    val discoveredRooms: List<DiscoveredRoom> = emptyList(),
    val errorMessage: String? = null,
    val inActiveMatch: Boolean = false
)
