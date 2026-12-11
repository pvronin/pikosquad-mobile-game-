package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.model.ConnectionStatus
import com.example.model.MultiplayerRole
import com.example.model.MultiplayerState
import com.example.model.PlayerProfile
import com.example.ui.components.CatPreviewCanvas
import com.example.ui.theme.PikoBlue
import com.example.ui.theme.PikoCoral
import com.example.ui.theme.PikoCream
import com.example.ui.theme.PikoInk
import com.example.ui.theme.PikoMint
import com.example.ui.theme.PikoOrange

@Composable
fun MultiplayerLobbyScreen(
    profile: PlayerProfile,
    mpState: MultiplayerState,
    onHostRoom: (String) -> Unit,
    onJoinIp: (String, Int) -> Unit,
    onRefreshRooms: () -> Unit,
    onSelectHostLevel: (String) -> Unit,
    onStartMatch: (String) -> Unit,
    onLeaveLobby: () -> Unit
) {
    BackHandler(onBack = onLeaveLobby)

    var roomNameInput by remember { mutableStateOf("تیم ${profile.playerName}") }
    var directIpInput by remember { mutableStateOf("192.168.43.1") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PikoCream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onLeaveLobby,
                    modifier = Modifier.testTag("btn_back_mp")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = PikoInk)
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "چندنفره لوکال (Wi-Fi و هات‌اسپات)",
                    style = MaterialTheme.typography.titleLarge,
                    color = PikoInk
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White,
                modifier = Modifier.border(2.dp, PikoInk, RoundedCornerShape(50))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Router, contentDescription = null, tint = PikoBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "IP دستگاه: ${mpState.localIps.firstOrNull() ?: "آفلاین"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = PikoInk
                    )
                }
            }
        }

        mpState.errorMessage?.let { err ->
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PikoCoral.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, PikoCoral, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PikoCoral,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (mpState.role == MultiplayerRole.NONE) {
            // Host vs Join 2-Column Layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left: Host Room Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                        .border(2.5.dp, PikoInk, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.WifiTethering, contentDescription = null, tint = PikoOrange, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "میزبان شوید (Host)",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PikoInk
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "هات‌اسپات گوشی را روشن کنید یا همه به یک مودم Wi-Fi وصل شوید و اتاق بسازید.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(14.dp))
                            OutlinedTextField(
                                value = roomNameInput,
                                onValueChange = { if (it.length <= 20) roomNameInput = it },
                                label = { Text("نام اتاق") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_room_name")
                            )
                        }

                        Button(
                            onClick = { onHostRoom(roomNameInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = PikoOrange),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("btn_host_room")
                        ) {
                            Text(
                                text = "ساخت اتاق و میزبانی",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }

                // Right: Join Room Card (Auto-Discovered + Direct IP)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .border(2.5.dp, PikoInk, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Wifi, contentDescription = null, tint = PikoBlue, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "اتاق‌های پیدا شده در شبکه",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PikoInk
                                )
                            }
                            IconButton(
                                onClick = onRefreshRooms,
                                modifier = Modifier.testTag("btn_refresh_rooms")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "جستجوی مجدد", tint = PikoBlue)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 6.dp)
                        ) {
                            if (mpState.status == ConnectionStatus.CONNECTING) {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = PikoBlue)
                                    Spacer(Modifier.height(8.dp))
                                    Text("در حال اتصال به میزبان...", style = MaterialTheme.typography.bodyMedium)
                                }
                            } else if (mpState.discoveredRooms.isEmpty()) {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "هنوز اتاقی پیدا نشد (در حال اسکن خودکار...)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "می‌توانید پایین مستقیماً IP میزبان را وارد کنید",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PikoBlue
                                    )
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(mpState.discoveredRooms, key = { it.hostIp }) { room ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = PikoCream,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(2.dp, PikoBlue, RoundedCornerShape(14.dp))
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onJoinIp(room.hostIp, room.port) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = room.roomName,
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = PikoInk
                                                    )
                                                    Text(
                                                        text = "میزبان: ${room.hostName} • ${room.hostIp}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = "${room.playerCount}/${room.maxPlayers} پیوستن",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = PikoBlue
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Direct IP fallback (crucial for some hotspots)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = directIpInput,
                                onValueChange = { directIpInput = it },
                                label = { Text("IP میزبان (مثلاً 192.168.43.1)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_host_ip")
                            )
                            Button(
                                onClick = { onJoinIp(directIpInput, 45454) },
                                colors = ButtonDefaults.buttonColors(containerColor = PikoBlue),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("btn_connect_ip")
                            ) {
                                Text("اتصال", color = Color.White)
                            }
                        }
                    }
                }
            }
        } else {
            // Active Room Lobby (Host or Client)
            val isHost = mpState.role == MultiplayerRole.HOST
            val selectedLvl = LevelCatalog.levelById(mpState.selectedLevelId)
            val selectedSeason = LevelCatalog.seasonById(selectedLvl.seasonId)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left: Connected Players List
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .border(2.5.dp, PikoInk, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${mpState.roomName} (${mpState.players.size}/۸)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PikoInk
                            )
                            if (isHost && mpState.localIps.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PikoOrange.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "IP اتصال: ${mpState.localIps.first()}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PikoOrange,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(mpState.players, key = { it.id }) { p ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = PikoCream,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, PikoInk.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CatPreviewCanvas(
                                                characterId = p.characterId,
                                                colorId = p.colorId,
                                                accessoryId = p.accessoryId,
                                                modifier = Modifier.size(44.dp)
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = p.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = PikoInk
                                            )
                                        }
                                        if (p.isHost) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = PikoOrange
                                            ) {
                                                Text(
                                                    text = "میزبان",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = onLeaveLobby,
                            modifier = Modifier.fillMaxWidth().testTag("btn_leave_room")
                        ) {
                            Text("خروج از اتاق")
                        }
                    }
                }

                // Right: Stage Selector (Host) or Waiting Status (Client)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                        .border(2.5.dp, PikoInk, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مرحله انتخابی:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${selectedSeason.titleFa} • ${selectedLvl.titleFa}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(selectedSeason.accentColorHex)
                            )
                            Spacer(Modifier.height(8.dp))

                            if (isHost) {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(LevelCatalog.levels, key = { it.id }) { lvl ->
                                        val s = LevelCatalog.seasonById(lvl.seasonId)
                                        val active = lvl.id == mpState.selectedLevelId
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (active) Color(s.accentColorHex).copy(alpha = 0.2f) else PikoCream,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(
                                                    width = if (active) 2.dp else 1.dp,
                                                    color = if (active) Color(s.accentColorHex) else PikoInk.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSelectHostLevel(lvl.id) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "فصل ${s.number} - ${lvl.stageNumber}: ${lvl.titleFa}",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = PikoInk
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "متصل به اتاق! منتظر باشید تا میزبان بازی را شروع کند...",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = PikoInk
                                    )
                                }
                            }
                        }

                        if (isHost) {
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onStartMatch(mpState.selectedLevelId) },
                                colors = ButtonDefaults.buttonColors(containerColor = PikoMint),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("btn_start_mp_match")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "شروع بازی تیمی!",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
