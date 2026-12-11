package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.CosmeticCatalog
import com.example.model.PlayerProfile
import com.example.ui.components.CatPreviewCanvas
import com.example.ui.theme.PikoBlue
import com.example.ui.theme.PikoCream
import com.example.ui.theme.PikoInk
import com.example.ui.theme.PikoMint
import com.example.ui.theme.PikoOrange
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ShopScreen(
    profile: PlayerProfile,
    onSelectOrBuyCharacter: (characterId: String, price: Int) -> Unit,
    onSelectOrBuyColor: (colorId: String, price: Int) -> Unit,
    onSelectOrBuyAccessory: (accessoryId: String, price: Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Characters, 1 = Colors, 2 = Accessories
    val jumpY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val selectedChar = CosmeticCatalog.characterById(profile.selectedCharacterId)
    val selectedColor = CosmeticCatalog.colorById(profile.selectedColorId)
    val selectedAcc = CosmeticCatalog.accessoryById(profile.selectedAccessoryId)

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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("btn_back_shop")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = PikoInk)
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "فروشگاه شخصیت، رنگ و اکسسوری",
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
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.MonetizationOn, contentDescription = "سکه", tint = PikoOrange, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${profile.coins} سکه",
                        style = MaterialTheme.typography.labelLarge,
                        color = PikoInk
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Landscape Split: Left Live Character Preview, Right 3-Tab Shop Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left Live Interactive Preview
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .border(2.5.dp, PikoInk, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .clickable {
                        scope.launch {
                            jumpY.animateTo(-42f, spring())
                            jumpY.animateTo(0f, spring(dampingRatio = 0.55f))
                        }
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "پیش‌نمایش زنده (ضربه بزنید!)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    CatPreviewCanvas(
                        characterId = profile.selectedCharacterId,
                        colorId = profile.selectedColorId,
                        accessoryId = profile.selectedAccessoryId,
                        playerName = profile.playerName,
                        showNameTag = profile.showNamesAbovePlayers,
                        modifier = Modifier
                            .size(156.dp)
                            .offset { IntOffset(0, jumpY.value.roundToInt()) }
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = selectedChar.nameFa,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PikoInk
                        )
                        Text(
                            text = "${selectedColor.nameFa} • ${selectedAcc.nameFa}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PikoOrange
                        )
                    }
                }
            }

            // Right Catalog Tabs + Grid
            Column(
                modifier = Modifier
                    .weight(0.65f)
                    .fillMaxHeight()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShopTabButton(
                        title = "شخصیت (${CosmeticCatalog.characters.size})",
                        selected = selectedTab == 0,
                        testTag = "tab_shop_characters",
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    ShopTabButton(
                        title = "رنگ (${CosmeticCatalog.colors.size})",
                        selected = selectedTab == 1,
                        testTag = "tab_shop_colors",
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    ShopTabButton(
                        title = "اکسسوری (${CosmeticCatalog.accessories.size})",
                        selected = selectedTab == 2,
                        testTag = "tab_shop_accessories",
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))

                when (selectedTab) {
                    0 -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 152.dp),
                            contentPadding = PaddingValues(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(CosmeticCatalog.characters, key = { it.id }) { item ->
                                val unlocked = item.id in profile.unlockedCharacterIds
                                val equipped = item.id == profile.selectedCharacterId
                                val canAfford = profile.coins >= item.price

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (equipped) Color(0xFFEAF2FF) else Color.White,
                                    modifier = Modifier
                                        .testTag("shop_char_${item.id}")
                                        .border(
                                            width = if (equipped) 3.dp else 2.dp,
                                            color = if (equipped) PikoBlue else PikoInk,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onSelectOrBuyCharacter(item.id, item.price) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CatPreviewCanvas(
                                            characterId = item.id,
                                            colorId = profile.selectedColorId,
                                            accessoryId = "none",
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Text(
                                            text = item.nameFa,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PikoInk
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        ShopPriceBadge(
                                            unlocked = unlocked,
                                            equipped = equipped,
                                            price = item.price,
                                            canAfford = canAfford
                                        )
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 148.dp),
                            contentPadding = PaddingValues(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(CosmeticCatalog.colors, key = { it.id }) { item ->
                                val unlocked = item.id in profile.unlockedColorIds
                                val equipped = item.id == profile.selectedColorId
                                val canAfford = profile.coins >= item.price

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (equipped) Color(0xFFFFF3D6) else Color.White,
                                    modifier = Modifier
                                        .testTag("shop_color_${item.id}")
                                        .border(
                                            width = if (equipped) 3.dp else 2.dp,
                                            color = if (equipped) PikoOrange else PikoInk,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onSelectOrBuyColor(item.id, item.price) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(item.primaryColor)
                                                .border(2.5.dp, PikoInk, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (equipped) {
                                                Icon(Icons.Filled.Check, contentDescription = "انتخاب شده", tint = Color.White)
                                            } else if (!unlocked) {
                                                Icon(Icons.Filled.Lock, contentDescription = "قفل", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = item.nameFa,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PikoInk
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        ShopPriceBadge(unlocked = unlocked, equipped = equipped, price = item.price, canAfford = canAfford)
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 156.dp),
                            contentPadding = PaddingValues(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(CosmeticCatalog.accessories, key = { it.id }) { item ->
                                val unlocked = item.id in profile.unlockedAccessoryIds
                                val equipped = item.id == profile.selectedAccessoryId
                                val canAfford = profile.coins >= item.price

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (equipped) Color(0xFFD9F7F4) else Color.White,
                                    modifier = Modifier
                                        .testTag("shop_acc_${item.id}")
                                        .border(
                                            width = if (equipped) 3.dp else 2.dp,
                                            color = if (equipped) PikoMint else PikoInk,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onSelectOrBuyAccessory(item.id, item.price) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CatPreviewCanvas(
                                            characterId = profile.selectedCharacterId,
                                            colorId = profile.selectedColorId,
                                            accessoryId = item.id,
                                            modifier = Modifier.size(62.dp)
                                        )
                                        Text(
                                            text = item.nameFa,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PikoInk
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        ShopPriceBadge(unlocked = unlocked, equipped = equipped, price = item.price, canAfford = canAfford)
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

@Composable
private fun ShopTabButton(
    title: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) PikoInk else Color.White,
        modifier = modifier
            .testTag(testTag)
            .border(2.dp, PikoInk, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else PikoInk
            )
        }
    }
}

@Composable
private fun ShopPriceBadge(
    unlocked: Boolean,
    equipped: Boolean,
    price: Int,
    canAfford: Boolean
) {
    val label = when {
        equipped -> "انتخاب‌شده"
        unlocked -> "آزاد شده"
        else -> "$price سکه"
    }
    val color = when {
        equipped -> PikoMint
        unlocked -> Color(0xFF4CAF50)
        canAfford -> PikoOrange
        else -> Color(0xFF9AA0A6)
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}
