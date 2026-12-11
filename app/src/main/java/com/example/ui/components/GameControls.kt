package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PikoBlue
import com.example.ui.theme.PikoInk
import com.example.ui.theme.PikoOrange

@Composable
fun LandscapeGameControls(
    showSwitchCat: Boolean,
    hapticsEnabled: Boolean,
    hudOpacity: Float,
    hudScale: Float,
    onInputChanged: (moveDir: Int, jumpHeld: Boolean, jumpJustPressed: Boolean) -> Unit,
    onSwitchCat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var leftPressed by remember { mutableStateOf(false) }
    var rightPressed by remember { mutableStateOf(false) }
    var jumpPressed by remember { mutableStateOf(false) }

    val moveDir = when {
        leftPressed && !rightPressed -> -1
        rightPressed && !leftPressed -> 1
        else -> 0
    }

    LaunchedEffect(moveDir, jumpPressed) {
        onInputChanged(moveDir, jumpPressed, false)
    }

    val dirBtnSize = (56f * hudScale).coerceIn(42f, 84f)
    val jumpBtnSize = (64f * hudScale).coerceIn(48f, 94f)
    val effectiveAlpha = hudOpacity.coerceIn(0.15f, 1.0f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Left & Right D-Pad tucked cleanly into bottom-left corner
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .alpha(effectiveAlpha),
            horizontalArrangement = Arrangement.spacedBy((10f * hudScale).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TouchControlButton(
                pressed = leftPressed,
                accentColor = PikoInk,
                sizeDp = dirBtnSize,
                testTag = "btn_move_left",
                onPressChange = { isDown ->
                    if (isDown && !leftPressed && hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    leftPressed = isDown
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "حرکت به چپ",
                    tint = if (leftPressed) Color.White else PikoInk,
                    modifier = Modifier.size((dirBtnSize * 0.56f).dp)
                )
            }

            TouchControlButton(
                pressed = rightPressed,
                accentColor = PikoInk,
                sizeDp = dirBtnSize,
                testTag = "btn_move_right",
                onPressChange = { isDown ->
                    if (isDown && !rightPressed && hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    rightPressed = isDown
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "حرکت به راست",
                    tint = if (rightPressed) Color.White else PikoInk,
                    modifier = Modifier.size((dirBtnSize * 0.56f).dp)
                )
            }
        }

        // Jump + compact Switch Cat tucked cleanly into bottom-right corner
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .alpha(effectiveAlpha),
            horizontalArrangement = Arrangement.spacedBy((10f * hudScale).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showSwitchCat) {
                Surface(
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSwitchCat()
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = PikoBlue,
                    modifier = Modifier
                        .testTag("btn_switch_cat")
                        .border(2.dp, PikoInk, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = (10f * hudScale).dp,
                            vertical = (10f * hudScale).dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = "تعویض",
                            tint = Color.White,
                            modifier = Modifier.size((18f * hudScale).dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "تعویض",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            TouchControlButton(
                pressed = jumpPressed,
                accentColor = PikoOrange,
                isCircle = true,
                sizeDp = jumpBtnSize,
                testTag = "btn_jump",
                onPressChange = { isDown ->
                    val justPressed = isDown && !jumpPressed
                    if (justPressed && hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    jumpPressed = isDown
                    if (justPressed) {
                        onInputChanged(moveDir, true, true)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "پرش",
                    tint = if (jumpPressed) Color.White else PikoOrange,
                    modifier = Modifier.size((jumpBtnSize * 0.58f).dp)
                )
            }
        }
    }
}

@Composable
private fun TouchControlButton(
    pressed: Boolean,
    accentColor: Color,
    testTag: String,
    isCircle: Boolean = false,
    sizeDp: Float,
    onPressChange: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    val shape = if (isCircle) CircleShape else RoundedCornerShape(16.dp)
    val bgColor = if (pressed) accentColor else Color.White.copy(alpha = 0.88f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .testTag(testTag)
            .size(sizeDp.dp)
            .clip(shape)
            .background(bgColor)
            .border(2.dp, PikoInk, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        val anyDown = event.changes.any { it.pressed }
                        onPressChange(anyDown)
                        event.changes.forEach { it.consume() }
                        if (!anyDown) break
                    }
                }
            }
    ) {
        content()
    }
}
