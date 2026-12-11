package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LevelCatalog
import com.example.engine.GamePhysicsEngine
import com.example.model.GameWorldState
import com.example.model.HazardType
import com.example.model.PlatformType
import com.example.model.PlayerProfile
import com.example.model.SeasonTheme
import com.example.ui.components.LandscapeGameControls
import com.example.ui.components.drawPicoCat
import com.example.ui.components.drawPlayerNameBadge
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.PikoBlue
import com.example.ui.theme.PikoCoral
import com.example.ui.theme.PikoInk
import com.example.ui.theme.PikoMint
import com.example.ui.theme.PikoOrange
import com.example.ui.theme.PikoYellow
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun GameScreen(
    levelId: String,
    isMultiplayer: Boolean,
    isHost: Boolean,
    localPlayerId: String,
    controlledSoloPlayerId: String,
    profile: PlayerProfile,
    worldState: GameWorldState,
    lastAwardedCoins: Int,
    onInputChanged: (Int, Boolean, Boolean) -> Unit,
    onSwitchSoloCat: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onExit: () -> Unit
) {
    BackHandler(onBack = onExit)

    val level = remember(levelId) { LevelCatalog.levelById(levelId) }
    val season = remember(level.seasonId) { LevelCatalog.seasonById(level.seasonId) }
    val measurer = rememberTextMeasurer()
    val darkLayerPaint = remember { Paint() }
    var cameraX by remember(levelId) { mutableFloatStateOf(0f) }

    val focusId = if (isMultiplayer) localPlayerId else controlledSoloPlayerId
    val focusPlayer = worldState.players.find { it.id == focusId } ?: worldState.players.firstOrNull()
    val enteredCount = worldState.players.count { it.inDoor }
    val totalCount = worldState.players.size.coerceAtLeast(1)
    val hudAlpha = profile.hudOpacity.coerceIn(0.15f, 1.0f)

    // Pico Park "All for one": control rotates among alive players on a fixed clock
    val allForOneActiveId = if (level.allForOne) {
        val eligible = worldState.players.filter { it.alive && !it.inDoor }
        if (eligible.isEmpty()) {
            null
        } else {
            eligible[((worldState.elapsedMs / level.allForOneSwitchMs.coerceAtLeast(500L)).toInt()) % eligible.size].id
        }
    } else {
        null
    }
    val allForOneActiveName = worldState.players.find { it.id == allForOneActiveId }?.name ?: ""

    Box(modifier = Modifier.fillMaxSize()) {
        // Main 2D Game Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scale = size.height / level.worldHeight
            val viewWorldWidth = size.width / scale
            val maxCamX = (level.worldWidth - viewWorldWidth).coerceAtLeast(0f)
            val targetCamX = if (focusPlayer != null) {
                (focusPlayer.x + focusPlayer.width * 0.5f - viewWorldWidth * 0.45f).coerceIn(0f, maxCamX)
            } else 0f
            cameraX += (targetCamX - cameraX) * 0.14f

            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(season.bgTopHex), Color(season.bgBottomHex))
                ),
                size = size
            )

            withTransform({
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
                translate(left = -cameraX, top = 0f)
            }) {
                drawSeasonBackdrop(season.theme, level.worldWidth, worldState.elapsedMs)

                // Wind zones
                for (w in level.windZones) {
                    drawRect(
                        color = Color(0xFF00BBF9).copy(alpha = 0.10f),
                        topLeft = Offset(w.x, w.y),
                        size = Size(w.width, w.height)
                    )
                    val anim = (worldState.elapsedMs % 1000L) / 1000f
                    for (lineIdx in 0..3) {
                        val lx = w.x + ((lineIdx * 0.27f + anim) % 1f) * w.width
                        val ly = w.y + ((lineIdx * 0.23f + (1f - anim)) % 1f) * w.height
                        val endX = lx + (w.forceX / 450f) * 28f
                        val endY = ly + (w.forceY / 1500f) * 28f
                        drawLine(
                            color = Color(0xFF0096C7).copy(alpha = 0.45f),
                            start = Offset(lx, ly),
                            end = Offset(endX, endY),
                            strokeWidth = 3f
                        )
                    }
                }

                // Portals
                val pulse = (sin(worldState.elapsedMs / 180.0).toFloat() + 1f) * 0.5f
                for (portal in level.portals) {
                    val pCol = Color(portal.colorHex)
                    listOf(portal.ax to portal.ay, portal.bx to portal.by).forEach { (px, py) ->
                        drawCircle(pCol.copy(alpha = 0.22f), radius = portal.radius + pulse * 6f, center = Offset(px, py))
                        drawCircle(pCol, radius = portal.radius, center = Offset(px, py), style = Stroke(width = 4.5f))
                        drawCircle(Color.White, radius = portal.radius * 0.45f, center = Offset(px, py))
                    }
                }

                // Gravity Pads
                for (gp in level.gravityPads) {
                    drawRoundRect(
                        color = Color(0xFF8338EC),
                        topLeft = Offset(gp.x, gp.y),
                        size = Size(gp.width, gp.height),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = PikoInk,
                        topLeft = Offset(gp.x, gp.y),
                        size = Size(gp.width, gp.height),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 2.5f)
                    )
                    val arrowUp = gp.targetInverted == true
                    val cx = gp.x + gp.width * 0.5f
                    val cy = gp.y + gp.height * 0.5f
                    val dir = if (arrowUp) -6f else 6f
                    drawLine(Color.White, Offset(cx, cy - dir), Offset(cx, cy + dir), strokeWidth = 3f)
                    drawLine(Color.White, Offset(cx - 6f, cy), Offset(cx, cy + dir), strokeWidth = 3f)
                    drawLine(Color.White, Offset(cx + 6f, cy), Offset(cx, cy + dir), strokeWidth = 3f)
                }

                // Scale Pads (Shrink / Normal / Giant)
                for (sp in level.scalePads) {
                    val padColor = when {
                        sp.targetScale < 0.8f -> Color(0xFF00BBF9)
                        sp.targetScale > 1.2f -> Color(0xFF9B5DE5)
                        else -> Color(0xFF2EC4B6)
                    }
                    drawRoundRect(padColor, Offset(sp.x, sp.y), Size(sp.width, sp.height), CornerRadius(6f, 6f))
                    drawRoundRect(PikoInk, Offset(sp.x, sp.y), Size(sp.width, sp.height), CornerRadius(6f, 6f), style = Stroke(2.2f))
                    val cx = sp.x + sp.width * 0.5f
                    val cy = sp.y + sp.height * 0.5f
                    val symbol = when {
                        sp.targetScale < 0.8f -> "><"
                        sp.targetScale > 1.2f -> "<>"
                        else -> "1x"
                    }
                    val txt = measurer.measure(
                        symbol,
                        TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    )
                    drawText(txt, topLeft = Offset(cx - txt.size.width * 0.5f, cy - txt.size.height * 0.5f))
                }

                // Ball Goals (Baskets / Sockets)
                val goalMap = worldState.ballGoals.associateBy { it.id }
                for (bgDef in level.ballGoals) {
                    val scored = goalMap[bgDef.id]?.scored == true
                    val gCol = if (scored) Color(0xFF2EC4B6) else Color(bgDef.colorHex)
                    drawRoundRect(
                        color = gCol.copy(alpha = if (scored) 0.45f else 0.16f),
                        topLeft = Offset(bgDef.x, bgDef.y),
                        size = Size(bgDef.width, bgDef.height),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = gCol,
                        topLeft = Offset(bgDef.x, bgDef.y),
                        size = Size(bgDef.width, bgDef.height),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(
                            width = 3.5f,
                            pathEffect = if (scored) null else PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                        )
                    )
                    val gcx = bgDef.x + bgDef.width * 0.5f
                    val gcy = bgDef.y + bgDef.height * 0.5f
                    drawCircle(
                        color = gCol.copy(alpha = 0.55f),
                        radius = 16f,
                        center = Offset(gcx, gcy),
                        style = Stroke(width = 2.5f)
                    )
                }

                // Platforms (including FLIP_A & FLIP_B!)
                val platRuntimeMap = worldState.platforms.associateBy { it.id }
                for (pDef in level.platforms) {
                    val rt = platRuntimeMap[pDef.id] ?: continue
                    if (!rt.intact) {
                        drawRoundRect(
                            color = Color.Gray.copy(alpha = 0.25f),
                            topLeft = Offset(rt.x, rt.y),
                            size = Size(pDef.width, pDef.height),
                            cornerRadius = CornerRadius(8f, 8f),
                            style = Stroke(width = 2f)
                        )
                        continue
                    }

                    // Handle Jump-Flip ghost state
                    if (pDef.type == PlatformType.FLIP_A || pDef.type == PlatformType.FLIP_B) {
                        val active = (pDef.type == PlatformType.FLIP_A && worldState.flipState) ||
                            (pDef.type == PlatformType.FLIP_B && !worldState.flipState)
                        val flipCol = if (pDef.type == PlatformType.FLIP_A) Color(0xFFFF595E) else Color(0xFF3A86FF)
                        val flipShade = if (pDef.type == PlatformType.FLIP_A) Color(0xFFC83237) else Color(0xFF1D5FD1)
                        if (active) {
                            drawRoundRect(flipCol, Offset(rt.x, rt.y), Size(pDef.width, pDef.height), CornerRadius(7f, 7f))
                            drawRoundRect(flipShade, Offset(rt.x, rt.y + pDef.height - 8f), Size(pDef.width, 8f), CornerRadius(5f, 5f))
                            drawRoundRect(PikoInk, Offset(rt.x, rt.y), Size(pDef.width, pDef.height), CornerRadius(7f, 7f), style = Stroke(2.6f))
                        } else {
                            drawRoundRect(
                                color = flipCol.copy(alpha = 0.14f),
                                topLeft = Offset(rt.x, rt.y),
                                size = Size(pDef.width, pDef.height),
                                cornerRadius = CornerRadius(7f, 7f)
                            )
                            drawRoundRect(
                                color = flipCol.copy(alpha = 0.65f),
                                topLeft = Offset(rt.x, rt.y),
                                size = Size(pDef.width, pDef.height),
                                cornerRadius = CornerRadius(7f, 7f),
                                style = Stroke(width = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f)))
                            )
                        }
                        continue
                    }

                    val fill = when (pDef.type) {
                        PlatformType.ICE -> Color(0xFF90E0EF)
                        PlatformType.CRUMBLING -> Color(0xFFBC6C25)
                        PlatformType.MOVING -> Color(0xFF4361EE)
                        PlatformType.BOUNCE -> Color(0xFF2EC4B6)
                        PlatformType.CONVEYOR -> Color(0xFF455A64)
                        else -> Color(season.blockColorHex)
                    }
                    val shade = when (pDef.type) {
                        PlatformType.ICE -> Color(0xFF48CAE4)
                        PlatformType.CRUMBLING -> Color(0xFF7F4F24)
                        PlatformType.MOVING -> Color(0xFF3A0CA3)
                        PlatformType.BOUNCE -> Color(0xFF1A968A)
                        PlatformType.CONVEYOR -> Color(0xFF263238)
                        else -> Color(season.blockShadeHex)
                    }
                    val shake = if (pDef.type == PlatformType.CRUMBLING && rt.crumbleTimerMs > 0L) {
                        sin(worldState.elapsedMs / 20.0).toFloat() * 3.5f
                    } else 0f

                    drawRoundRect(
                        color = fill,
                        topLeft = Offset(rt.x + shake, rt.y),
                        size = Size(pDef.width, pDef.height),
                        cornerRadius = CornerRadius(7f, 7f)
                    )
                    drawRoundRect(
                        color = shade,
                        topLeft = Offset(rt.x + shake, rt.y + pDef.height - 9f),
                        size = Size(pDef.width, 9f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    drawRoundRect(
                        color = PikoInk,
                        topLeft = Offset(rt.x + shake, rt.y),
                        size = Size(pDef.width, pDef.height),
                        cornerRadius = CornerRadius(7f, 7f),
                        style = Stroke(width = 2.6f)
                    )
                    if (pDef.type == PlatformType.ICE) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.7f),
                            start = Offset(rt.x + 12f, rt.y + 6f),
                            end = Offset(rt.x + pDef.width - 12f, rt.y + 6f),
                            strokeWidth = 3f
                        )
                    }
                    if (pDef.type == PlatformType.CONVEYOR) {
                        // Animated chevrons flowing along the belt direction
                        val chevCol = Color(0xFF90A4AE)
                        val dir = if (pDef.beltSpeed >= 0f) 1f else -1f
                        val animOffset = ((worldState.elapsedMs / 14L) % 26L).toFloat()
                        val chevY = rt.y + pDef.height * 0.5f
                        var chX = rt.x - animOffset
                        while (chX < rt.x + pDef.width + 12f) {
                            if (chX > rt.x - 12f) {
                                val tipX = chX + 10f * dir
                                drawLine(chevCol, Offset(chX, chevY - 6f), Offset(tipX, chevY), strokeWidth = 3f)
                                drawLine(chevCol, Offset(chX, chevY + 6f), Offset(tipX, chevY), strokeWidth = 3f)
                            }
                            chX += 26f
                        }
                    }
                }

                // Counter Blocks
                val counterMap = worldState.counterBlocks.associateBy { it.id }
                for (cbDef in level.counterBlocks) {
                    val rem = counterMap[cbDef.id]?.remainingCount ?: 0
                    if (rem <= 0) continue
                    val cbCol = Color(cbDef.colorHex)
                    drawRoundRect(cbCol, Offset(cbDef.x, cbDef.y), Size(cbDef.width, cbDef.height), CornerRadius(8f, 8f))
                    drawRoundRect(PikoInk, Offset(cbDef.x, cbDef.y), Size(cbDef.width, cbDef.height), CornerRadius(8f, 8f), style = Stroke(3f))
                    val cTxt = measurer.measure(
                        "$rem",
                        TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = PikoInk)
                    )
                    drawText(
                        cTxt,
                        topLeft = Offset(
                            cbDef.x + (cbDef.width - cTxt.size.width) * 0.5f,
                            cbDef.y + (cbDef.height - cTxt.size.height) * 0.5f
                        )
                    )
                }

                // Gates & Bridges
                val gateMap = worldState.gates.associateBy { it.id }
                for (gDef in level.gates) {
                    val gRt = gateMap[gDef.id] ?: continue
                    val isSolid = if (gDef.isBridge) gRt.open else !gRt.open
                    val gCol = Color(gDef.colorHex)
                    if (isSolid) {
                        drawRoundRect(gCol, Offset(gDef.x, gDef.y), Size(gDef.width, gDef.height), CornerRadius(6f, 6f))
                        drawRoundRect(PikoInk, Offset(gDef.x, gDef.y), Size(gDef.width, gDef.height), CornerRadius(6f, 6f), style = Stroke(2.5f))
                    } else {
                        drawRoundRect(gCol.copy(alpha = 0.16f), Offset(gDef.x, gDef.y), Size(gDef.width, gDef.height), CornerRadius(6f, 6f), style = Stroke(2f))
                    }
                }

                // Buttons
                val btnMap = worldState.buttons.associateBy { it.id }
                for (bDef in level.buttons) {
                    val bRt = btnMap[bDef.id]
                    val pressed = bRt?.pressed == true
                    val bCol = Color(bDef.colorHex)
                    val btnH = if (pressed) 6f else 12f
                    val btnY = bDef.y + (12f - btnH)
                    drawRoundRect(bCol, Offset(bDef.x, btnY), Size(bDef.width, btnH), CornerRadius(4f, 4f))
                    drawRoundRect(PikoInk, Offset(bDef.x, btnY), Size(bDef.width, btnH), CornerRadius(4f, 4f), style = Stroke(2f))
                    if (bDef.requiredPlayers > 1 && bRt != null) {
                        val txt = measurer.measure(
                            "${bRt.standingCount}/${bRt.requiredCount}",
                            TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PikoInk)
                        )
                        drawText(txt, topLeft = Offset(bDef.x + bDef.width * 0.5f - txt.size.width * 0.5f, bDef.y - 22f))
                    }
                }

                // Hazards (Spikes & Lasers)
                for (hDef in level.hazards) {
                    val active = worldState.hazardActive[hDef.id] ?: true
                    when (hDef.type) {
                        HazardType.SPIKE -> {
                            val teeth = (hDef.width / 20f).toInt().coerceAtLeast(1)
                            val tw = hDef.width / teeth
                            for (t in 0 until teeth) {
                                val sx = hDef.x + t * tw
                                val spikePath = Path().apply {
                                    moveTo(sx, hDef.y + hDef.height)
                                    lineTo(sx + tw * 0.5f, hDef.y)
                                    lineTo(sx + tw, hDef.y + hDef.height)
                                    close()
                                }
                                drawPath(spikePath, Color(0xFF495057))
                                drawPath(spikePath, PikoInk, style = Stroke(2f))
                            }
                        }
                        HazardType.LASER_V, HazardType.LASER_H -> {
                            if (active) {
                                drawRect(Color(0xFFFF0033).copy(alpha = 0.35f), Offset(hDef.x - 4f, hDef.y - 4f), Size(hDef.width + 8f, hDef.height + 8f))
                                drawRect(Color(0xFFFF2A55), Offset(hDef.x, hDef.y), Size(hDef.width, hDef.height))
                                drawRect(Color.White, Offset(hDef.x + hDef.width * 0.3f, hDef.y + hDef.height * 0.3f), Size(hDef.width * 0.4f, hDef.height * 0.4f))
                            } else {
                                drawLine(
                                    color = Color(0xFFFF2A55).copy(alpha = 0.28f),
                                    start = Offset(hDef.x + hDef.width * 0.5f, hDef.y),
                                    end = Offset(hDef.x + hDef.width * 0.5f, hDef.y + hDef.height),
                                    strokeWidth = 2f
                                )
                            }
                        }
                    }
                }

                // Push Boxes
                for (box in worldState.boxes) {
                    drawRoundRect(
                        color = Color(0xFFE9C46A),
                        topLeft = Offset(box.x, box.y),
                        size = Size(box.width, box.height),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = PikoInk,
                        topLeft = Offset(box.x, box.y),
                        size = Size(box.width, box.height),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = Stroke(width = 3f)
                    )
                    val req = box.requiredPlayers.coerceAtMost(worldState.players.size.coerceAtLeast(1))
                    val numLayout = measurer.measure(
                        "$req",
                        TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = PikoInk)
                    )
                    drawText(
                        numLayout,
                        topLeft = Offset(
                            box.x + (box.width - numLayout.size.width) * 0.5f,
                            box.y + (box.height - numLayout.size.height) * 0.5f
                        )
                    )
                }

                // Rolling Physics Balls
                val ballDefMap = level.balls.associateBy { it.id }
                for (ball in worldState.balls) {
                    val bCol = Color(ballDefMap[ball.id]?.colorHex ?: 0xFFFF595EL)
                    drawCircle(bCol, radius = ball.radius, center = Offset(ball.x, ball.y))
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = ball.radius * 0.42f,
                        center = Offset(ball.x - ball.radius * 0.25f, ball.y - ball.radius * 0.25f)
                    )
                    drawCircle(PikoInk, radius = ball.radius, center = Offset(ball.x, ball.y), style = Stroke(3f))
                }

                // Exit Door
                val doorOpen = worldState.key.doorUnlocked
                drawRoundRect(
                    color = if (doorOpen) Color(0xFF1B1E22) else Color(0xFF8D99AE),
                    topLeft = Offset(level.doorX, level.doorY),
                    size = Size(GamePhysicsEngine.DOOR_WIDTH, GamePhysicsEngine.DOOR_HEIGHT),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = PikoInk,
                    topLeft = Offset(level.doorX, level.doorY),
                    size = Size(GamePhysicsEngine.DOOR_WIDTH, GamePhysicsEngine.DOOR_HEIGHT),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 3.5f)
                )
                if (doorOpen) {
                    drawRoundRect(
                        color = Color(0xFFFFE066).copy(alpha = 0.25f),
                        topLeft = Offset(level.doorX + 8f, level.doorY + 8f),
                        size = Size(GamePhysicsEngine.DOOR_WIDTH - 16f, GamePhysicsEngine.DOOR_HEIGHT - 12f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                } else {
                    drawCircle(PikoInk, radius = 6f, center = Offset(level.doorX + GamePhysicsEngine.DOOR_WIDTH * 0.5f, level.doorY + 38f))
                    drawRect(PikoInk, Offset(level.doorX + GamePhysicsEngine.DOOR_WIDTH * 0.5f - 3f, level.doorY + 42f), Size(6f, 12f))
                }
                val doorTxt = measurer.measure(
                    "$enteredCount/$totalCount",
                    TextStyle(fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PikoInk)
                )
                drawText(
                    doorTxt,
                    topLeft = Offset(
                        level.doorX + (GamePhysicsEngine.DOOR_WIDTH - doorTxt.size.width) * 0.5f,
                        level.doorY - 24f
                    )
                )

                // Golden Key
                if (!worldState.key.doorUnlocked) {
                    val bob = if (worldState.key.collected) 0f else sin(worldState.elapsedMs / 180.0).toFloat() * 5f
                    drawGoldenKey(worldState.key.x, worldState.key.y + bob)
                }

                // Tether Rope linking consecutive active players
                val maxTether = level.tetherMaxDist
                if (maxTether != null) {
                    val activeRopePlayers = worldState.players.filter { it.alive && !it.inDoor }
                    for (k in 0 until activeRopePlayers.size - 1) {
                        val a = activeRopePlayers[k]
                        val b = activeRopePlayers[k + 1]
                        val p1 = Offset(a.x + a.width * 0.5f, a.y + a.height * 0.55f)
                        val p2 = Offset(b.x + b.width * 0.5f, b.y + b.height * 0.55f)
                        val dist = sqrt((p2.x - p1.x) * (p2.x - p1.x) + (p2.y - p1.y) * (p2.y - p1.y))
                        val strained = dist > maxTether * 0.85f
                        val ropeColor = if (strained) Color(0xFFFF3B30) else Color(0xFFDDA15E)
                        val sag = ((maxTether - dist).coerceAtLeast(0f) * 0.16f).coerceAtMost(24f)
                        val mid = Offset((p1.x + p2.x) * 0.5f, (p1.y + p2.y) * 0.5f + sag)
                        val ropePath = Path().apply {
                            moveTo(p1.x, p1.y)
                            quadraticTo(mid.x, mid.y, p2.x, p2.y)
                        }
                        drawPath(ropePath, PikoInk, style = Stroke(width = 7f, cap = StrokeCap.Round))
                        drawPath(ropePath, ropeColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
                    }
                }

                // Players
                for (p in worldState.players) {
                    if (p.inDoor) continue
                    if (!p.alive) {
                        drawCircle(Color.White.copy(alpha = 0.7f), radius = 24f, center = Offset(p.x + p.width * 0.5f, p.y + p.height * 0.5f))
                        continue
                    }

                    if (!isMultiplayer && worldState.players.size > 1 && p.id == controlledSoloPlayerId) {
                        val ax = p.x + p.width * 0.5f
                        val ay = if (p.gravityInverted) p.y + p.height + 16f else p.y - 8f
                        drawCircle(PikoBlue, radius = 4.5f, center = Offset(ax, ay))
                    }

                    // All-for-one: bright turn marker (crown arrow) over the active player
                    if (p.id == allForOneActiveId) {
                        val mx = p.x + p.width * 0.5f
                        val my = if (p.gravityInverted) p.y + p.height + 22f else p.y - 24f
                        val crownPath = Path().apply {
                            moveTo(mx - 15f, my + if (p.gravityInverted) -8f else 8f)
                            lineTo(mx - 15f, my)
                            lineTo(mx - 7.5f, my + if (p.gravityInverted) 8f else -8f)
                            lineTo(mx, my)
                            lineTo(mx + 7.5f, my + if (p.gravityInverted) 8f else -8f)
                            lineTo(mx + 15f, my)
                            lineTo(mx + 15f, my + if (p.gravityInverted) -8f else 8f)
                            close()
                        }
                        drawPath(crownPath, PikoYellow)
                        drawPath(crownPath, PikoInk, style = Stroke(width = 2.2f))
                    }

                    drawPicoCat(
                        x = p.x,
                        y = p.y,
                        width = p.width,
                        height = p.height,
                        characterId = p.characterId,
                        colorId = p.colorId,
                        accessoryId = p.accessoryId,
                        facingRight = p.facingRight,
                        walkPhase = p.walkPhase,
                        squashY = p.squashY,
                        gravityInverted = p.gravityInverted
                    )

                    if (profile.showNamesAbovePlayers) {
                        val nameY = if (p.gravityInverted) p.y + p.height + 34f else p.y - 4f
                        drawPlayerNameBadge(
                            textMeasurer = measurer,
                            name = p.name,
                            centerX = p.x + p.width * 0.5f,
                            headTopY = nameY
                        )
                    }
                }

                // Dark Mode / Lights-Out Mask with Spotlights
                val darkDef = level.darkMode
                if (darkDef != null && !worldState.lightsOn) {
                    drawIntoCanvas { canvas ->
                        val bounds = Rect(cameraX, 0f, cameraX + viewWorldWidth, level.worldHeight)
                        canvas.saveLayer(bounds, darkLayerPaint)
                        val maskAlpha = if (worldState.lightWarning) {
                            val flick = ((worldState.elapsedMs / 90L) % 2L == 0L)
                            if (flick) 0.45f else 0.80f
                        } else if (darkDef.nonLethalFlash) {
                            // Pico Park 2 "memory flash": total blackout, no spotlights!
                            0.97f
                        } else if (darkDef.alwaysDark) {
                            0.93f
                        } else {
                            0.89f
                        }
                        drawRect(
                            color = Color(0xFF0A0D18).copy(alpha = maskAlpha),
                            topLeft = Offset(cameraX, 0f),
                            size = Size(viewWorldWidth, level.worldHeight)
                        )
                        // Punch soft spotlight holes around players, key, door, & hazards
                        // (memory-flash stages stay pitch black on purpose!)
                        if (!darkDef.nonLethalFlash) {
                            for (p in worldState.players) {
                                if (!p.alive || p.inDoor) continue
                                val pc = Offset(p.x + p.width * 0.5f, p.y + p.height * 0.5f)
                                drawSpotlightHole(pc, 130f)
                            }
                            if (!worldState.key.doorUnlocked) {
                                drawSpotlightHole(Offset(worldState.key.x + 16f, worldState.key.y + 16f), 78f)
                            }
                            drawSpotlightHole(
                                Offset(level.doorX + GamePhysicsEngine.DOOR_WIDTH * 0.5f, level.doorY + GamePhysicsEngine.DOOR_HEIGHT * 0.5f),
                                95f
                            )
                            for (sp in level.scalePads) {
                                drawSpotlightHole(Offset(sp.x + sp.width * 0.5f, sp.y + sp.height * 0.5f), 58f)
                            }
                            for (h in level.hazards) {
                                if (worldState.hazardActive[h.id] == true && h.type != HazardType.SPIKE) {
                                    drawSpotlightHole(Offset(h.x + h.width * 0.5f, h.y + h.height * 0.5f), 70f)
                                }
                            }
                        }
                        canvas.restore()
                    }
                } else if (darkDef?.watcherCycle == true && worldState.lightsOn) {
                    // Subtle floodlight glare when Watcher Eye is ON!
                    // Memory-flash stages get a bright white "memorize!" flash instead
                    val glareColor = if (darkDef.nonLethalFlash) {
                        Color.White.copy(alpha = 0.30f)
                    } else {
                        Color(0xFFFFD166).copy(alpha = 0.14f)
                    }
                    drawRect(
                        color = glareColor,
                        topLeft = Offset(cameraX, 0f),
                        size = Size(viewWorldWidth, level.worldHeight)
                    )
                }
            }
        }

        // Ultra-compact, low-opacity HUD tucked cleanly into extreme top corners
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            // Top-Left Corner: Tiny Back + Compact Stage & Key/Door Pill
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .alpha(hudAlpha),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.border(1.5.dp, PikoInk, RoundedCornerShape(10.dp))
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("btn_exit_game")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "خروج",
                            tint = PikoInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.border(1.5.dp, PikoInk, RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${season.number}-${level.stageNumber}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PikoInk
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Filled.Key,
                            contentDescription = "کلید",
                            tint = if (worldState.key.collected || worldState.key.doorUnlocked) PikoOrange else Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$enteredCount/$totalCount",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (worldState.key.doorUnlocked) PikoMint else PikoInk
                        )
                    }
                }
            }

            // Compact Top-Center Watcher Lamp Indicator (ONLY on Watcher Light stages!)
            if (level.darkMode?.watcherCycle == true) {
                val memoryFlash = level.darkMode.nonLethalFlash
                val (badgeColor, icon, label) = when {
                    worldState.lightWarning -> Triple(PikoOrange, Icons.Filled.Warning, "آماده باش...")
                    worldState.lightsOn ->
                        if (memoryFlash) Triple(PikoBlue, Icons.Filled.Visibility, "نگاه کن! حفظ کن")
                        else Triple(PikoCoral, Icons.Filled.Visibility, "روشن! ایست!")
                    else ->
                        if (memoryFlash) Triple(Color(0xFF1D3557), Icons.Filled.NightlightRound, "تاریک! با حافظه برو")
                        else Triple(Color(0xFF1D3557), Icons.Filled.NightlightRound, "تاریک: حرکت!")
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeColor.copy(alpha = 0.90f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .border(1.5.dp, Color.White, RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(14.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Top-Center All-for-One Turn Badge (Pico Park "World 5" rotating control)
            if (allForOneActiveId != null && !worldState.stageCleared) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PikoYellow.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .border(1.5.dp, PikoInk, RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = "نوبت", tint = PikoInk, modifier = Modifier.size(14.dp))
                        Text(
                            text = "نوبت: $allForOneActiveName",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PikoInk
                        )
                    }
                }
            }

            // Top-Center Countdown Timer (Pico Park "World 3" time-limit stages)
            if (level.timeLimitMs > 0L && !worldState.stageCleared) {
                val remainingMs = (level.timeLimitMs - worldState.elapsedMs).coerceAtLeast(0L)
                val secs = (remainingMs + 999L) / 1000L
                val urgent = remainingMs <= 10_000L
                val pulseDim = urgent && (worldState.elapsedMs / 400L) % 2L == 0L
                Surface(
                    shape = RoundedCornerShape(50),
                    color = (if (urgent) PikoCoral else Color(0xFF1D3557)).copy(alpha = if (pulseDim) 0.60f else 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = if (level.darkMode?.watcherCycle == true || allForOneActiveId != null) 38.dp else 0.dp)
                        .border(1.5.dp, Color.White, RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = "زمان",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "زمان: $secs",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Top-Right Corner: Tiny Restart Icon
            if (!isMultiplayer || isHost) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .alpha(hudAlpha)
                        .border(1.5.dp, PikoInk, RoundedCornerShape(10.dp))
                ) {
                    IconButton(
                        onClick = onRestart,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("btn_restart_level")
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "شروع مجدد",
                            tint = PikoInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Touch Controls Overlay (respecting user's HUD opacity & size settings)
        if (!worldState.stageCleared) {
            LandscapeGameControls(
                showSwitchCat = !isMultiplayer && worldState.players.size > 1,
                hapticsEnabled = profile.hapticsEnabled,
                hudOpacity = profile.hudOpacity,
                hudScale = profile.hudScale,
                onInputChanged = onInputChanged,
                onSwitchCat = onSwitchSoloCat,
                modifier = Modifier.windowInsetsPadding(WindowInsets.displayCutout)
            )
        }

        // Stage Cleared Victory Overlay
        if (worldState.stageCleared) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    modifier = Modifier
                        .width(440.dp)
                        .border(3.dp, PikoInk, RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "پیروزی",
                            tint = PikoOrange,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "مرحله تکمیل شد! آفرین!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PikoInk
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(12.dp), color = PikoYellow.copy(alpha = 0.3f)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = PikoOrange, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("+$lastAwardedCoins سکه", style = MaterialTheme.typography.labelLarge, color = PikoInk)
                                }
                            }
                            Text(
                                text = "زمان: ${(worldState.elapsedMs / 1000f).toInt()} ثانیه",
                                style = MaterialTheme.typography.bodyLarge,
                                color = PikoInk
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onExit,
                                modifier = Modifier.weight(1f).testTag("btn_clear_exit")
                            ) {
                                Text("بازگشت")
                            }
                            if (!isMultiplayer || isHost) {
                                val hasNext = LevelCatalog.nextLevel(levelId) != null
                                Button(
                                    onClick = onNextLevel,
                                    colors = ButtonDefaults.buttonColors(containerColor = PikoMint),
                                    modifier = Modifier.weight(1.3f).testTag("btn_next_level")
                                ) {
                                    Text(if (hasNext) "مرحله بعد" else "پایان فصل‌ها!", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSpotlightHole(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black, Color.Black.copy(alpha = 0.72f), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center,
        blendMode = BlendMode.DstOut
    )
}

private fun DrawScope.drawSeasonBackdrop(theme: SeasonTheme, worldWidth: Float, elapsedMs: Long) {
    val drift = (elapsedMs / 45f) % 300f
    when (theme) {
        SeasonTheme.CLASSIC_MEADOW -> {
            val cloudCol = Color.White.copy(alpha = 0.65f)
            var cx = 120f
            while (cx < worldWidth) {
                drawCircle(cloudCol, radius = 34f, center = Offset(cx, 120f))
                drawCircle(cloudCol, radius = 26f, center = Offset(cx + 28f, 126f))
                drawCircle(cloudCol, radius = 24f, center = Offset(cx - 26f, 128f))
                cx += 420f
            }
        }
        SeasonTheme.FROST_WIND -> {
            val snowCol = Color.White.copy(alpha = 0.7f)
            var sx = 80f
            while (sx < worldWidth) {
                val sy = ((sx * 1.7f + drift) % 540f) + 40f
                drawCircle(snowCol, radius = 5f, center = Offset(sx, sy))
                sx += 130f
            }
        }
        SeasonTheme.LASER_FACTORY -> {
            val gridCol = Color(0xFFE63946).copy(alpha = 0.08f)
            var gx = 0f
            while (gx < worldWidth) {
                drawLine(gridCol, Offset(gx, 0f), Offset(gx, 720f), strokeWidth = 2f)
                gx += 160f
            }
        }
        SeasonTheme.GRAVITY_PORTALS -> {
            val starCol = Color(0xFF8338EC).copy(alpha = 0.22f)
            var sx = 90f
            while (sx < worldWidth) {
                drawCircle(starCol, radius = 6f, center = Offset(sx, 110f + (sx % 210f)))
                sx += 170f
            }
        }
        SeasonTheme.DARK_TETHER -> {
            val accentCol = Color(0xFF2EC4B6).copy(alpha = 0.14f)
            var gx = 100f
            while (gx < worldWidth) {
                drawCircle(accentCol, radius = 14f, center = Offset(gx, 140f + (gx % 180f)), style = Stroke(3f))
                gx += 220f
            }
        }
    }
}

private fun DrawScope.drawGoldenKey(x: Float, y: Float) {
    val gold = Color(0xFFFFD166)
    val rim = Color(0xFFE07A00)
    drawCircle(gold, radius = 11f, center = Offset(x + 11f, y + 14f))
    drawCircle(PikoInk, radius = 11f, center = Offset(x + 11f, y + 14f), style = Stroke(2.5f))
    drawCircle(Color.White, radius = 4f, center = Offset(x + 11f, y + 14f))
    drawRect(gold, Offset(x + 20f, y + 11f), Size(18f, 6f))
    drawRect(gold, Offset(x + 30f, y + 17f), Size(4f, 7f))
    drawRect(gold, Offset(x + 35f, y + 17f), Size(4f, 5f))
    drawLine(rim, Offset(x + 20f, y + 14f), Offset(x + 37f, y + 14f), strokeWidth = 1.5f)
}
