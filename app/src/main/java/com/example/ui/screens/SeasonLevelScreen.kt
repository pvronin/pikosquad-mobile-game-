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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LevelCatalog
import com.example.model.PlayerProfile
import com.example.ui.theme.PikoCream
import com.example.ui.theme.PikoInk
import com.example.ui.theme.PikoMint
import com.example.ui.theme.PikoOrange

@Composable
fun SeasonLevelScreen(
    profile: PlayerProfile,
    selectedSeasonId: String,
    onSelectSeason: (String) -> Unit,
    onToggleSoloCompanion: (Boolean) -> Unit,
    onPlayLevel: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val activeSeason = LevelCatalog.seasonById(selectedSeasonId)
    val seasonLevels = LevelCatalog.levelsForSeason(selectedSeasonId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PikoCream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("btn_back_seasons")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = PikoInk)
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "انتخاب فصل و مرحله",
                    style = MaterialTheme.typography.titleLarge,
                    color = PikoInk
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                modifier = Modifier.border(2.dp, PikoInk, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "همراه در تک‌نفره",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PikoInk
                    )
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = profile.soloDuoCompanion,
                        onCheckedChange = onToggleSoloCompanion,
                        modifier = Modifier.testTag("switch_solo_duo")
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Clean Landscape Split: Left Season List, Right Spacious 2x2 Stages Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(LevelCatalog.seasons) { season ->
                    val isSelected = season.id == selectedSeasonId
                    val accent = Color(season.accentColorHex)
                    val clearedInSeason = LevelCatalog.levelsForSeason(season.id)
                        .count { it.id in profile.clearedStageIds }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) accent else Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("season_${season.id}")
                            .border(
                                width = if (isSelected) 3.dp else 2.dp,
                                color = PikoInk,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectSeason(season.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = season.titleFa,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) Color.White else PikoInk
                                )
                                val totalInSeason = LevelCatalog.levelsForSeason(season.id).size
                                Text(
                                    text = "$clearedInSeason/$totalInSeason",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) Color.White else accent
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = season.subtitleFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Right: Clean 2x2 Stages Grid (no cluttered tutorial box)
            Column(
                modifier = Modifier
                    .weight(0.60f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val rows = seasonLevels.chunked(2)
                rows.forEach { rowLevels ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowLevels.forEach { level ->
                            val isCleared = level.id in profile.clearedStageIds
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("level_${level.id}")
                                    .border(2.5.dp, PikoInk, RoundedCornerShape(20.dp))
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onPlayLevel(level.id) }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(Color(activeSeason.accentColorHex)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${level.stageNumber}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                        if (isCleared) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "تکمیل شده",
                                                tint = PikoMint,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.MonetizationOn,
                                                    contentDescription = null,
                                                    tint = PikoOrange,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Text(
                                                    text = "+${level.rewardCoins}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = PikoInk
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = level.titleFa,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PikoInk
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "شروع مرحله",
                                            tint = Color(activeSeason.accentColorHex),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
