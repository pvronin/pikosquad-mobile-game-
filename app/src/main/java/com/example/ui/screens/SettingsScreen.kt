package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PlayerProfile
import com.example.ui.components.CatPreviewCanvas
import com.example.ui.theme.PikoBlue
import com.example.ui.theme.PikoCream
import com.example.ui.theme.PikoInk
import com.example.ui.theme.PikoMint
import com.example.ui.theme.PikoOrange
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    profile: PlayerProfile,
    onUpdateName: (String) -> Unit,
    onToggleShowNames: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleSoloCompanion: (Boolean) -> Unit,
    onHudOpacityChange: (Float) -> Unit,
    onHudScaleChange: (Float) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var nameDraft by remember(profile.playerName) { mutableStateOf(profile.playerName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PikoCream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("btn_back_settings")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = PikoInk)
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = "تنظیمات شخصی و هاد کنترل",
                style = MaterialTheme.typography.titleLarge,
                color = PikoInk
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left Column: Player Name + Personal Name Above Head Toggle
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(2.5.dp, PikoInk, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Badge, contentDescription = null, tint = PikoOrange)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "هویت و نمایش نام",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PikoInk
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { if (it.length <= 16) nameDraft = it },
                            label = { Text("نام بازیکن شما") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_player_name")
                        )
                        Button(
                            onClick = { onUpdateName(nameDraft) },
                            colors = ButtonDefaults.buttonColors(containerColor = PikoMint),
                            modifier = Modifier.testTag("btn_save_name")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = "ذخیره نام")
                            Spacer(Modifier.width(4.dp))
                            Text("ذخیره")
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF3F8FF),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, PikoBlue, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "نمایش نام بالای سر بازیکن‌ها",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PikoInk
                                )
                                Text(
                                    text = "تنظیم شخصی (فقط روی صفحه گوشی خودتان اعمال می‌شود)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Switch(
                                checked = profile.showNamesAbovePlayers,
                                onCheckedChange = onToggleShowNames,
                                modifier = Modifier.testTag("switch_show_names")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CatPreviewCanvas(
                            characterId = profile.selectedCharacterId,
                            colorId = profile.selectedColorId,
                            accessoryId = profile.selectedAccessoryId,
                            playerName = profile.playerName,
                            showNameTag = profile.showNamesAbovePlayers,
                            modifier = Modifier.size(96.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = if (profile.showNamesAbovePlayers) "نام بالای سر روشن است" else "نام بالای سر مخفی است",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PikoInk
                        )
                    }
                }
            }

            // Right Column: HUD Opacity & Scale Sliders + Audio/Haptics/Companion
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(2.5.dp, PikoInk, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = PikoBlue)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "تنظیمات دکمه‌ها (HUD) و صدا",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PikoInk
                        )
                    }

                    // HUD Opacity + Scale Card with Live Preview
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PikoCream,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, PikoInk.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "شفافیت دکمه‌ها و هاد: ${(profile.hudOpacity * 100).roundToInt()}٪",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PikoInk
                                )
                                // Live Mini Preview of buttons
                                Row(
                                    modifier = Modifier.alpha(profile.hudOpacity),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size((28f * profile.hudScale).dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White)
                                            .border(1.5.dp, PikoInk, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = PikoInk, modifier = Modifier.size(16.dp))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size((32f * profile.hudScale).dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .border(1.5.dp, PikoInk, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null, tint = PikoOrange, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Slider(
                                value = profile.hudOpacity,
                                onValueChange = onHudOpacityChange,
                                valueRange = 0.15f..1.0f,
                                modifier = Modifier.testTag("slider_hud_opacity")
                            )

                            Text(
                                text = "اندازه دکمه‌های کنترل: ${(profile.hudScale * 100).roundToInt()}٪",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = PikoInk
                            )
                            Slider(
                                value = profile.hudScale,
                                onValueChange = onHudScaleChange,
                                valueRange = 0.65f..1.35f,
                                modifier = Modifier.testTag("slider_hud_scale")
                            )
                        }
                    }

                    SettingToggleCard(
                        title = "جلوه‌های صوتی بازی",
                        subtitle = "صدای پرش، کلید و باز شدن در",
                        checked = profile.soundEnabled,
                        testTag = "switch_sound",
                        onCheckedChange = onToggleSound
                    )

                    SettingToggleCard(
                        title = "لرزش دکمه‌های لمسی",
                        subtitle = "بازخورد لرزشی هنگام پرش",
                        checked = profile.hapticsEnabled,
                        testTag = "switch_haptics",
                        onCheckedChange = onToggleHaptics
                    )

                    SettingToggleCard(
                        title = "گربه همراه در حالت تک‌نفره",
                        subtitle = "حضور بازیکن دوم برای تمرین همکاری",
                        checked = profile.soloDuoCompanion,
                        testTag = "switch_companion",
                        onCheckedChange = onToggleSoloCompanion
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PikoCream,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, PikoInk.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PikoInk
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
