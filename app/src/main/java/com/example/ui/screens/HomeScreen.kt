package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlayerProfile
import com.example.ui.components.drawPicoCat
import com.example.ui.components.drawPlayerNameBadge
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.PikoBlue
import com.example.ui.theme.PikoCoral
import com.example.ui.theme.PikoCream
import com.example.ui.theme.PikoInk
import com.example.ui.theme.PikoMint
import com.example.ui.theme.PikoOrange
import com.example.ui.theme.PikoPurple
import com.example.ui.theme.PikoYellow
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.sin

@Composable
fun HomeScreen(
    profile: PlayerProfile,
    onPlaySolo: () -> Unit,
    onMultiplayer: () -> Unit,
    onShop: () -> Unit,
    onSettings: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "home_cats")
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200),
            repeatMode = RepeatMode.Restart
        ),
        label = "bounce"
    )
    val measurer = rememberTextMeasurer()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(PikoCream, Color(0xFFFFF1D0))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: Title + Coin Pill + Player Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PikoOrange)
                            .border(2.5.dp, PikoInk, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "P",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "PikoSquad • پیکو اسکواد",
                            style = MaterialTheme.typography.titleLarge,
                            color = PikoInk
                        )
                        Text(
                            text = "۴ فصل چالشی • بازی گروهی با هات‌اسپات و وای‌فای",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Coin + Progress Badge
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        modifier = Modifier.border(2.dp, PikoInk, RoundedCornerShape(50))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = "سکه",
                                tint = PikoOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${profile.coins} سکه",
                                style = MaterialTheme.typography.labelLarge,
                                color = PikoInk
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Main Landscape Split: Left Animated Cat Squad Showcase, Right 2x2 Action Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Showcase Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .border(3.dp, PikoInk, RoundedCornerShape(24.dp))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val floorY = size.height * 0.78f
                            // Ground block
                            drawRect(
                                color = PikoOrange,
                                topLeft = Offset(0f, floorY),
                                size = androidx.compose.ui.geometry.Size(size.width, size.height - floorY)
                            )
                            drawLine(
                                color = PikoInk,
                                start = Offset(0f, floorY),
                                end = Offset(size.width, floorY),
                                strokeWidth = 4f
                            )

                            val catW = 54f
                            val catH = 56f
                            // Stack of 2 friendly cats on left + user's customized cat jumping on right
                            val jump1 = sin(bounce.toDouble()).toFloat().coerceAtLeast(0f) * 18f
                            val jump2 = sin((bounce + 1.8f).toDouble()).toFloat().coerceAtLeast(0f) * 14f

                            val squadX = size.width * 0.25f
                            // Bottom buddy cat
                            drawPicoCat(
                                x = squadX - catW * 0.5f,
                                y = floorY - catH,
                                width = catW,
                                height = catH,
                                characterId = "wolf",
                                colorId = "blue",
                                accessoryId = "sunglasses",
                                facingRight = true
                            )
                            // Stacked koala on top of wolf's head!
                            drawPicoCat(
                                x = squadX - catW * 0.5f,
                                y = floorY - catH * 2f - jump2 * 0.3f,
                                width = catW,
                                height = catH,
                                characterId = "koala",
                                colorId = "mint",
                                accessoryId = "headphones",
                                facingRight = true
                            )

                            // User's active customized character!
                            val userX = size.width * 0.68f - catW * 0.5f
                            val userY = floorY - catH - jump1
                            drawPicoCat(
                                x = userX,
                                y = userY,
                                width = catW + 6f,
                                height = catH + 6f,
                                characterId = profile.selectedCharacterId,
                                colorId = profile.selectedColorId,
                                accessoryId = profile.selectedAccessoryId,
                                facingRight = false
                            )
                            if (profile.showNamesAbovePlayers) {
                                drawPlayerNameBadge(
                                    textMeasurer = measurer,
                                    name = profile.playerName,
                                    centerX = userX + (catW + 6f) * 0.5f,
                                    headTopY = userY
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PikoYellow,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                                .border(2.dp, PikoInk, RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = "مراحل تکمیل‌شده: ${profile.clearedStageIds.size} / ۱۶",
                                style = MaterialTheme.typography.labelLarge,
                                color = PikoInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Right Navigation Cards (2x2 Grid)
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HomeActionCard(
                            title = "شروع بازی و فصل‌ها",
                            subtitle = "۴ فصل با مکانیک‌های جدید",
                            icon = Icons.Filled.PlayArrow,
                            bgColor = PikoOrange,
                            testTag = "btn_play_solo",
                            onClick = onPlaySolo,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        HomeActionCard(
                            title = "چندنفره لوکال",
                            subtitle = "وای‌فای و هات‌اسپات (۲ تا ۸ نفر)",
                            icon = Icons.Filled.Wifi,
                            bgColor = PikoBlue,
                            testTag = "btn_multiplayer",
                            onClick = onMultiplayer,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HomeActionCard(
                            title = "فروشگاه ظاهر",
                            subtitle = "رنگ کاراکتر و اکسسوری‌ها",
                            icon = Icons.Filled.ShoppingBag,
                            bgColor = PikoMint,
                            testTag = "btn_shop",
                            onClick = onShop,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        HomeActionCard(
                            title = "تنظیمات شخصی",
                            subtitle = "نام، نمایش اسم بالای سر و صدا",
                            icon = Icons.Filled.Settings,
                            bgColor = PikoPurple,
                            testTag = "btn_settings",
                            onClick = onSettings,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bgColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        modifier = modifier
            .testTag(testTag)
            .border(3.dp, PikoInk, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}
