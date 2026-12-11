package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.model.CosmeticCatalog
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.sin

fun DrawScope.drawPicoCat(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    characterId: String = "cat",
    colorId: String,
    accessoryId: String,
    facingRight: Boolean = true,
    walkPhase: Float = 0f,
    squashY: Float = 1f,
    gravityInverted: Boolean = false,
    isBlinking: Boolean = false,
    alpha: Float = 1f
) {
    val palette = CosmeticCatalog.colorById(colorId)
    val bodyColor = palette.primaryColor.copy(alpha = alpha)
    val shadeColor = palette.shadeColor.copy(alpha = alpha)
    val outlineColor = Color(0xFF232528).copy(alpha = alpha)

    val cx = x + width * 0.5f
    val bottomY = y + height
    val scaledH = height * squashY
    val scaledW = width * (2f - squashY).coerceIn(0.84f, 1.18f)
    val topY = if (gravityInverted) y else bottomY - scaledH
    val leftX = cx - scaledW * 0.5f

    withTransform({
        if (gravityInverted) {
            scale(scaleX = 1f, scaleY = -1f, pivot = Offset(cx, y + height * 0.5f))
        }
    }) {
        // Tiny wings behind body if equipped
        if (accessoryId == "tiny_wings") {
            val wingColor = Color(0xFFFFFFFF).copy(alpha = 0.95f * alpha)
            val flap = sin(walkPhase * 2f) * 3f
            val leftWing = Path().apply {
                moveTo(leftX + 2f, topY + scaledH * 0.45f)
                lineTo(leftX - 13f, topY + scaledH * 0.25f + flap)
                lineTo(leftX - 9f, topY + scaledH * 0.62f + flap)
                close()
            }
            val rightWing = Path().apply {
                moveTo(leftX + scaledW - 2f, topY + scaledH * 0.45f)
                lineTo(leftX + scaledW + 13f, topY + scaledH * 0.25f + flap)
                lineTo(leftX + scaledW + 9f, topY + scaledH * 0.62f + flap)
                close()
            }
            drawPath(leftWing, wingColor)
            drawPath(leftWing, outlineColor, style = Stroke(width = 2f))
            drawPath(rightWing, wingColor)
            drawPath(rightWing, outlineColor, style = Stroke(width = 2f))
        }

        // Character-specific tail
        val tailDir = if (facingRight) -1f else 1f
        val tailStartX = if (facingRight) leftX + 2f else leftX + scaledW - 2f
        when (characterId) {
            "cat", "fox", "wolf" -> {
                val tailLen = if (characterId == "fox") 17f else 13f
                val tailPath = Path().apply {
                    moveTo(tailStartX, topY + scaledH * 0.72f)
                    quadraticTo(
                        tailStartX + tailDir * tailLen,
                        topY + scaledH * 0.55f,
                        tailStartX + tailDir * (tailLen - 2f),
                        topY + scaledH * 0.34f
                    )
                }
                drawPath(tailPath, color = shadeColor, style = Stroke(width = if (characterId == "fox") 7f else 5f))
                if (characterId == "fox") {
                    drawCircle(Color.White.copy(alpha = alpha), radius = 3.5f, center = Offset(tailStartX + tailDir * (tailLen - 2f), topY + scaledH * 0.34f))
                }
            }
            "bunny" -> {
                drawCircle(Color.White.copy(alpha = alpha), radius = 5.5f, center = Offset(tailStartX + tailDir * 5f, topY + scaledH * 0.76f))
                drawCircle(outlineColor, radius = 5.5f, center = Offset(tailStartX + tailDir * 5f, topY + scaledH * 0.76f), style = Stroke(2f))
            }
        }

        val earH = scaledH * 0.24f
        val bodyTop = topY + earH * 0.65f
        val bodyH = scaledH - earH * 0.65f - 5f

        // Character-specific Ears / Top Silhouette
        when (characterId) {
            "cat", "fox", "bat" -> {
                val earPeak = if (characterId == "fox") topY - 4f else topY
                val earW = scaledW * 0.28f
                val leftEar = Path().apply {
                    moveTo(leftX + 3f, bodyTop + 6f)
                    lineTo(leftX + 4f, earPeak)
                    lineTo(leftX + 3f + earW, bodyTop + 2f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(leftX + scaledW - 3f, bodyTop + 6f)
                    lineTo(leftX + scaledW - 4f, earPeak)
                    lineTo(leftX + scaledW - 3f - earW, bodyTop + 2f)
                    close()
                }
                val earFill = if (characterId == "bat") Color(0xFF232528).copy(alpha = alpha) else bodyColor
                drawPath(leftEar, earFill)
                drawPath(leftEar, outlineColor, style = Stroke(width = 2.4f))
                drawPath(rightEar, earFill)
                drawPath(rightEar, outlineColor, style = Stroke(width = 2.4f))
                if (characterId == "fox") {
                    drawCircle(Color.White.copy(alpha = alpha), radius = 2.4f, center = Offset(leftX + 5f, earPeak + 4f))
                    drawCircle(Color.White.copy(alpha = alpha), radius = 2.4f, center = Offset(leftX + scaledW - 5f, earPeak + 4f))
                }
            }
            "wolf" -> {
                val earW = scaledW * 0.30f
                val leftEar = Path().apply {
                    moveTo(leftX + 2f, bodyTop + 6f)
                    lineTo(leftX + 2f, topY - 5f)
                    lineTo(leftX + 4f + earW, bodyTop + 2f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(leftX + scaledW - 2f, bodyTop + 6f)
                    lineTo(leftX + scaledW - 2f, topY - 5f)
                    lineTo(leftX + scaledW - 4f - earW, bodyTop + 2f)
                    close()
                }
                drawPath(leftEar, shadeColor)
                drawPath(leftEar, outlineColor, style = Stroke(width = 2.4f))
                drawPath(rightEar, shadeColor)
                drawPath(rightEar, outlineColor, style = Stroke(width = 2.4f))
            }
            "koala" -> {
                val earR = scaledW * 0.23f
                drawCircle(bodyColor, radius = earR, center = Offset(leftX + 3f, bodyTop + 4f))
                drawCircle(outlineColor, radius = earR, center = Offset(leftX + 3f, bodyTop + 4f), style = Stroke(2.2f))
                drawCircle(Color(0xFFE9ECEF).copy(alpha = alpha), radius = earR * 0.55f, center = Offset(leftX + 3f, bodyTop + 4f))
                drawCircle(bodyColor, radius = earR, center = Offset(leftX + scaledW - 3f, bodyTop + 4f))
                drawCircle(outlineColor, radius = earR, center = Offset(leftX + scaledW - 3f, bodyTop + 4f), style = Stroke(2.2f))
                drawCircle(Color(0xFFE9ECEF).copy(alpha = alpha), radius = earR * 0.55f, center = Offset(leftX + scaledW - 3f, bodyTop + 4f))
            }
            "panda" -> {
                val earR = scaledW * 0.20f
                val dark = Color(0xFF232528).copy(alpha = alpha)
                drawCircle(dark, radius = earR, center = Offset(leftX + 6f, bodyTop + 1f))
                drawCircle(dark, radius = earR, center = Offset(leftX + scaledW - 6f, bodyTop + 1f))
            }
            "bunny" -> {
                drawRoundRect(bodyColor, Offset(cx - scaledW * 0.30f, topY - 12f), Size(scaledW * 0.22f, 20f), CornerRadius(6f, 6f))
                drawRoundRect(outlineColor, Offset(cx - scaledW * 0.30f, topY - 12f), Size(scaledW * 0.22f, 20f), CornerRadius(6f, 6f), style = Stroke(2f))
                drawRoundRect(Color(0xFFFFB3C6).copy(alpha = alpha), Offset(cx - scaledW * 0.24f, topY - 8f), Size(scaledW * 0.10f, 12f), CornerRadius(4f, 4f))

                drawRoundRect(bodyColor, Offset(cx + scaledW * 0.08f, topY - 12f), Size(scaledW * 0.22f, 20f), CornerRadius(6f, 6f))
                drawRoundRect(outlineColor, Offset(cx + scaledW * 0.08f, topY - 12f), Size(scaledW * 0.22f, 20f), CornerRadius(6f, 6f), style = Stroke(2f))
                drawRoundRect(Color(0xFFFFB3C6).copy(alpha = alpha), Offset(cx + scaledW * 0.14f, topY - 8f), Size(scaledW * 0.10f, 12f), CornerRadius(4f, 4f))
            }
            "cyber" -> {
                drawLine(outlineColor, Offset(cx, bodyTop), Offset(cx, topY - 8f), strokeWidth = 3f)
                drawCircle(Color(0xFF00F5D4).copy(alpha = alpha), radius = 4f, center = Offset(cx, topY - 9f))
            }
        }

        // Walking paws
        val legBounce = sin(walkPhase.toDouble()).toFloat() * 4.5f
        val pawW = scaledW * 0.22f
        val pawY = bodyTop + bodyH - 2f
        drawRoundRect(
            color = shadeColor,
            topLeft = Offset(leftX + scaledW * 0.16f, pawY + legBounce.coerceAtMost(0f)),
            size = Size(pawW, 8f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = shadeColor,
            topLeft = Offset(leftX + scaledW * 0.62f, pawY + (-legBounce).coerceAtMost(0f)),
            size = Size(pawW, 8f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Main Blocky Body
        val actualBodyColor = when (characterId) {
            "panda" -> Color(0xFFF8F9FA).copy(alpha = alpha)
            else -> bodyColor
        }
        drawRoundRect(
            color = actualBodyColor,
            topLeft = Offset(leftX, bodyTop),
            size = Size(scaledW, bodyH),
            cornerRadius = CornerRadius(9f, 9f)
        )
        drawRoundRect(
            color = shadeColor,
            topLeft = Offset(leftX + 2f, bodyTop + bodyH - 8f),
            size = Size(scaledW - 4f, 7f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(leftX, bodyTop),
            size = Size(scaledW, bodyH),
            cornerRadius = CornerRadius(9f, 9f),
            style = Stroke(width = 2.6f)
        )

        // Face & Character-Specific Details
        val lookOffset = if (facingRight) 3.5f else -3.5f
        val eyeY = bodyTop + bodyH * 0.40f
        val leftEyeX = cx - scaledW * 0.18f + lookOffset
        val rightEyeX = cx + scaledW * 0.18f + lookOffset
        val eyeColor = if (colorId == "obsidian" && characterId != "panda") Color(0xFFFFD166) else outlineColor

        when (characterId) {
            "ghost" -> {
                // Simon Ghost: dark hood + iconic white skull jaw mask + tactical headset
                drawRoundRect(
                    color = Color(0xFF1F2421).copy(alpha = alpha),
                    topLeft = Offset(leftX + 2f, bodyTop + 2f),
                    size = Size(scaledW - 4f, bodyH * 0.45f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Skull balaclava lower face
                val skull = Path().apply {
                    moveTo(leftX + 4f, bodyTop + bodyH * 0.42f)
                    lineTo(leftX + scaledW - 4f, bodyTop + bodyH * 0.42f)
                    lineTo(leftX + scaledW - 7f, bodyTop + bodyH - 5f)
                    lineTo(leftX + 7f, bodyTop + bodyH - 5f)
                    close()
                }
                drawPath(skull, Color(0xFFF1F3F5).copy(alpha = alpha))
                // Skull nose & teeth lines
                val nx = cx + lookOffset
                drawCircle(Color(0xFF212529).copy(alpha = alpha), radius = 2.4f, center = Offset(nx, bodyTop + bodyH * 0.56f))
                for (tx in -1..1) {
                    drawLine(
                        Color(0xFF212529).copy(alpha = alpha),
                        Offset(nx + tx * 4.5f, bodyTop + bodyH * 0.68f),
                        Offset(nx + tx * 4.5f, bodyTop + bodyH * 0.80f),
                        strokeWidth = 1.6f
                    )
                }
                // Tactical eyes
                drawCircle(Color(0xFFFFFFFF).copy(alpha = alpha), radius = 3.6f, center = Offset(leftEyeX, eyeY - 2f))
                drawCircle(Color(0xFFFFFFFF).copy(alpha = alpha), radius = 3.6f, center = Offset(rightEyeX, eyeY - 2f))
                drawCircle(Color(0xFF1B1E22), radius = 1.6f, center = Offset(leftEyeX + lookOffset * 0.2f, eyeY - 2f))
                drawCircle(Color(0xFF1B1E22), radius = 1.6f, center = Offset(rightEyeX + lookOffset * 0.2f, eyeY - 2f))
            }
            "bat" -> {
                // Dark cowl top + exposed jaw + glowing white hero eyes
                drawRoundRect(
                    color = Color(0xFF232528).copy(alpha = alpha),
                    topLeft = Offset(leftX + 2f, bodyTop + 2f),
                    size = Size(scaledW - 4f, bodyH * 0.56f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFFFFDCB8).copy(alpha = alpha),
                    topLeft = Offset(leftX + 7f, bodyTop + bodyH * 0.56f),
                    size = Size(scaledW - 14f, bodyH * 0.28f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawLine(Color.White.copy(alpha = alpha), Offset(leftEyeX - 4f, eyeY - 2f), Offset(leftEyeX + 3f, eyeY + 1f), strokeWidth = 3f)
                drawLine(Color.White.copy(alpha = alpha), Offset(rightEyeX + 4f, eyeY - 2f), Offset(rightEyeX - 3f, eyeY + 1f), strokeWidth = 3f)
            }
            "spider" -> {
                // Hero web pattern + bold white angled eyes
                drawLine(outlineColor, Offset(cx, bodyTop + 2f), Offset(cx, bodyTop + bodyH - 4f), strokeWidth = 1.2f)
                drawLine(outlineColor, Offset(leftX + 3f, bodyTop + bodyH * 0.3f), Offset(leftX + scaledW - 3f, bodyTop + bodyH * 0.3f), strokeWidth = 1.2f)
                val lEye = Path().apply {
                    moveTo(leftEyeX - 5f, eyeY - 4f)
                    lineTo(leftEyeX + 5f, eyeY + 2f)
                    lineTo(leftEyeX - 3f, eyeY + 5f)
                    close()
                }
                val rEye = Path().apply {
                    moveTo(rightEyeX + 5f, eyeY - 4f)
                    lineTo(rightEyeX - 5f, eyeY + 2f)
                    lineTo(rightEyeX + 3f, eyeY + 5f)
                    close()
                }
                drawPath(lEye, Color.White.copy(alpha = alpha))
                drawPath(lEye, outlineColor, style = Stroke(1.8f))
                drawPath(rEye, Color.White.copy(alpha = alpha))
                drawPath(rEye, outlineColor, style = Stroke(1.8f))
            }
            "plumber" -> {
                // Cap + emblem + mustache
                drawRoundRect(bodyColor, Offset(leftX - 2f, bodyTop - 6f), Size(scaledW + 4f, 13f), CornerRadius(6f, 6f))
                drawRoundRect(outlineColor, Offset(leftX - 2f, bodyTop - 6f), Size(scaledW + 4f, 13f), CornerRadius(6f, 6f), style = Stroke(2f))
                drawCircle(Color.White.copy(alpha = alpha), radius = 4.2f, center = Offset(cx + lookOffset * 0.5f, bodyTop))
                drawCircle(eyeColor, radius = 3.2f, center = Offset(leftEyeX, eyeY + 2f))
                drawCircle(eyeColor, radius = 3.2f, center = Offset(rightEyeX, eyeY + 2f))
                // Mustache
                val mY = bodyTop + bodyH * 0.62f
                drawRoundRect(Color(0xFF3E2723).copy(alpha = alpha), Offset(cx - 10f + lookOffset, mY), Size(20f, 5.5f), CornerRadius(3f, 3f))
            }
            "cyber" -> {
                // Glowing neon visor bar
                drawRoundRect(Color(0xFF1B1E22).copy(alpha = alpha), Offset(leftX + 5f, eyeY - 5f), Size(scaledW - 10f, 11f), CornerRadius(4f, 4f))
                drawRoundRect(Color(0xFF00F5D4).copy(alpha = alpha), Offset(leftX + 8f + lookOffset * 0.4f, eyeY - 2f), Size(scaledW - 16f, 5f), CornerRadius(2f, 2f))
            }
            "spartan" -> {
                // Armored helmet + gold visor
                drawRoundRect(shadeColor, Offset(leftX + 2f, bodyTop + 2f), Size(scaledW - 4f, bodyH * 0.22f), CornerRadius(4f, 4f))
                val visor = Path().apply {
                    moveTo(leftX + 6f, eyeY - 5f)
                    lineTo(leftX + scaledW - 6f, eyeY - 5f)
                    lineTo(leftX + scaledW - 9f, eyeY + 6f)
                    lineTo(leftX + 9f, eyeY + 6f)
                    close()
                }
                drawPath(visor, Color(0xFFFFB703).copy(alpha = alpha))
                drawPath(visor, outlineColor, style = Stroke(1.8f))
            }
            "panda" -> {
                val patchCol = Color(0xFF232528).copy(alpha = alpha)
                drawOval(patchCol, Offset(leftEyeX - 6f, eyeY - 6f), Size(12f, 14f))
                drawOval(patchCol, Offset(rightEyeX - 6f, eyeY - 6f), Size(12f, 14f))
                drawCircle(Color.White.copy(alpha = alpha), radius = 2.5f, center = Offset(leftEyeX, eyeY))
                drawCircle(Color.White.copy(alpha = alpha), radius = 2.5f, center = Offset(rightEyeX, eyeY))
                drawCircle(patchCol, radius = 2.4f, center = Offset(cx + lookOffset, bodyTop + bodyH * 0.58f))
            }
            "koala" -> {
                drawCircle(eyeColor, radius = 3.2f, center = Offset(leftEyeX, eyeY))
                drawCircle(eyeColor, radius = 3.2f, center = Offset(rightEyeX, eyeY))
                // Big oval koala nose
                drawOval(Color(0xFF2B2D42).copy(alpha = alpha), Offset(cx - 4.5f + lookOffset, bodyTop + bodyH * 0.45f), Size(9f, 12f))
            }
            "wolf" -> {
                // Snout patch + fierce brows
                drawRoundRect(Color(0xFFE9ECEF).copy(alpha = 0.85f * alpha), Offset(cx - 9f + lookOffset, bodyTop + bodyH * 0.48f), Size(18f, 12f), CornerRadius(5f, 5f))
                drawCircle(eyeColor, radius = 3.4f, center = Offset(leftEyeX, eyeY))
                drawCircle(eyeColor, radius = 3.4f, center = Offset(rightEyeX, eyeY))
                drawLine(eyeColor, Offset(leftEyeX - 4f, eyeY - 5f), Offset(leftEyeX + 3f, eyeY - 3f), strokeWidth = 2f)
                drawLine(eyeColor, Offset(rightEyeX + 4f, eyeY - 5f), Offset(rightEyeX - 3f, eyeY - 3f), strokeWidth = 2f)
                drawCircle(outlineColor, radius = 2.5f, center = Offset(cx + lookOffset, bodyTop + bodyH * 0.52f))
            }
            else -> {
                // Classic Cat & Fox face
                if (isBlinking) {
                    drawLine(eyeColor, Offset(leftEyeX - 3f, eyeY), Offset(leftEyeX + 3f, eyeY), strokeWidth = 2.5f)
                    drawLine(eyeColor, Offset(rightEyeX - 3f, eyeY), Offset(rightEyeX + 3f, eyeY), strokeWidth = 2.5f)
                } else {
                    drawCircle(eyeColor, radius = 3.6f, center = Offset(leftEyeX, eyeY))
                    drawCircle(eyeColor, radius = 3.6f, center = Offset(rightEyeX, eyeY))
                    if (colorId != "obsidian") {
                        drawCircle(Color.White.copy(alpha = alpha), radius = 1.2f, center = Offset(leftEyeX - 1f, eyeY - 1f))
                        drawCircle(Color.White.copy(alpha = alpha), radius = 1.2f, center = Offset(rightEyeX - 1f, eyeY - 1f))
                    }
                }
                val mouthY = bodyTop + bodyH * 0.58f
                val noseX = cx + lookOffset
                drawCircle(Color(0xFFFF6B8B).copy(alpha = alpha), radius = 2.1f, center = Offset(noseX, mouthY - 2f))
                drawLine(eyeColor, Offset(noseX - 4f, mouthY + 2f), Offset(noseX, mouthY), strokeWidth = 1.8f)
                drawLine(eyeColor, Offset(noseX, mouthY), Offset(noseX + 4f, mouthY + 2f), strokeWidth = 1.8f)
            }
        }

        // Accessories layered on top
        drawCatAccessory(
            accessoryId = accessoryId,
            leftX = leftX,
            topY = topY,
            bodyTop = bodyTop,
            scaledW = scaledW,
            bodyH = bodyH,
            cx = cx,
            eyeY = eyeY,
            lookOffset = lookOffset,
            outlineColor = outlineColor,
            alpha = alpha
        )
    }
}

private fun DrawScope.drawCatAccessory(
    accessoryId: String,
    leftX: Float,
    topY: Float,
    bodyTop: Float,
    scaledW: Float,
    bodyH: Float,
    cx: Float,
    eyeY: Float,
    lookOffset: Float,
    outlineColor: Color,
    alpha: Float
) {
    when (accessoryId) {
        "crown" -> {
            val crownW = scaledW * 0.46f
            val crownL = cx - crownW * 0.5f
            val crownB = bodyTop + 2f
            val crownPath = Path().apply {
                moveTo(crownL, crownB)
                lineTo(crownL - 2f, crownB - 13f)
                lineTo(crownL + crownW * 0.25f, crownB - 6f)
                lineTo(cx, crownB - 15f)
                lineTo(crownL + crownW * 0.75f, crownB - 6f)
                lineTo(crownL + crownW + 2f, crownB - 13f)
                lineTo(crownL + crownW, crownB)
                close()
            }
            drawPath(crownPath, Color(0xFFFFD166).copy(alpha = alpha))
            drawPath(crownPath, outlineColor, style = Stroke(width = 2f))
            drawCircle(Color(0xFF3A86FF).copy(alpha = alpha), radius = 2.2f, center = Offset(cx, crownB - 5f))
        }
        "wizard_hat" -> {
            val brimY = bodyTop + 2f
            val hatPath = Path().apply {
                moveTo(cx - scaledW * 0.45f, brimY)
                lineTo(cx + scaledW * 0.45f, brimY)
                lineTo(cx + 4f, brimY - 22f)
                close()
            }
            drawPath(hatPath, Color(0xFF5D1BB8).copy(alpha = alpha))
            drawPath(hatPath, outlineColor, style = Stroke(width = 2f))
            drawLine(Color(0xFFFFD166).copy(alpha = alpha), Offset(cx - scaledW * 0.35f, brimY - 2f), Offset(cx + scaledW * 0.35f, brimY - 2f), strokeWidth = 3f)
        }
        "top_hat" -> {
            val brimY = bodyTop + 2f
            drawLine(outlineColor, Offset(cx - scaledW * 0.42f, brimY), Offset(cx + scaledW * 0.42f, brimY), strokeWidth = 4f)
            drawRect(Color(0xFF2B2D42).copy(alpha = alpha), topLeft = Offset(cx - scaledW * 0.27f, brimY - 17f), size = Size(scaledW * 0.54f, 16f))
            drawRect(Color(0xFFFF595E).copy(alpha = alpha), topLeft = Offset(cx - scaledW * 0.27f, brimY - 5f), size = Size(scaledW * 0.54f, 4f))
        }
        "sunglasses" -> {
            val glY = eyeY - 4.5f
            val leftLensX = cx - scaledW * 0.29f + lookOffset
            val rightLensX = cx + scaledW * 0.05f + lookOffset
            drawRoundRect(Color(0xFF1B1E22).copy(alpha = alpha), Offset(leftLensX, glY), Size(scaledW * 0.24f, 9f), CornerRadius(2f, 2f))
            drawRoundRect(Color(0xFF1B1E22).copy(alpha = alpha), Offset(rightLensX, glY), Size(scaledW * 0.24f, 9f), CornerRadius(2f, 2f))
            drawLine(Color(0xFF1B1E22).copy(alpha = alpha), Offset(leftLensX + scaledW * 0.24f, glY + 3f), Offset(rightLensX, glY + 3f), strokeWidth = 2.5f)
        }
        "headphones" -> {
            drawArc(
                color = Color(0xFF2EC4B6).copy(alpha = alpha),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(leftX - 2f, topY - 2f),
                size = Size(scaledW + 4f, scaledW * 0.85f),
                style = Stroke(width = 4f)
            )
            drawRoundRect(Color(0xFFFF595E).copy(alpha = alpha), Offset(leftX - 5f, eyeY - 6f), Size(7f, 14f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFFFF595E).copy(alpha = alpha), Offset(leftX + scaledW - 2f, eyeY - 6f), Size(7f, 14f), CornerRadius(3f, 3f))
        }
        "halo" -> {
            drawOval(
                color = Color(0xFFFFE066).copy(alpha = alpha),
                topLeft = Offset(cx - scaledW * 0.28f, topY - 12f),
                size = Size(scaledW * 0.56f, 8f),
                style = Stroke(width = 3f)
            )
        }
        "devil_horns" -> {
            val hornColor = Color(0xFFD90429).copy(alpha = alpha)
            val lHorn = Path().apply {
                moveTo(cx - scaledW * 0.22f, bodyTop + 2f)
                lineTo(cx - scaledW * 0.34f, topY - 10f)
                lineTo(cx - scaledW * 0.08f, bodyTop + 2f)
                close()
            }
            val rHorn = Path().apply {
                moveTo(cx + scaledW * 0.22f, bodyTop + 2f)
                lineTo(cx + scaledW * 0.34f, topY - 10f)
                lineTo(cx + scaledW * 0.08f, bodyTop + 2f)
                close()
            }
            drawPath(lHorn, hornColor)
            drawPath(rHorn, hornColor)
        }
        "bowtie" -> {
            val bowY = bodyTop + bodyH - 8f
            val bowColor = Color(0xFFFF3B5C).copy(alpha = alpha)
            val bow = Path().apply {
                moveTo(cx, bowY)
                lineTo(cx - 9f, bowY - 5f)
                lineTo(cx - 9f, bowY + 5f)
                close()
                moveTo(cx, bowY)
                lineTo(cx + 9f, bowY - 5f)
                lineTo(cx + 9f, bowY + 5f)
                close()
            }
            drawPath(bow, bowColor)
            drawCircle(Color(0xFFFFD166).copy(alpha = alpha), radius = 2.5f, center = Offset(cx, bowY))
        }
        "ninja_band" -> {
            val bandY = bodyTop + 4f
            drawRect(Color(0xFFD90429).copy(alpha = alpha), Offset(leftX, bandY), Size(scaledW, 7f))
            drawCircle(Color(0xFFADB5BD).copy(alpha = alpha), radius = 3f, center = Offset(cx + lookOffset, bandY + 3.5f))
        }
        "pirate_bandana" -> {
            val bY = bodyTop
            drawRoundRect(Color(0xFF2B2D42).copy(alpha = alpha), Offset(leftX, bY), Size(scaledW, 10f), CornerRadius(4f, 4f))
            drawCircle(Color.White.copy(alpha = alpha), radius = 2.6f, center = Offset(cx, bY + 5f))
        }
    }
}

fun DrawScope.drawPlayerNameBadge(
    textMeasurer: TextMeasurer,
    name: String,
    centerX: Float,
    headTopY: Float
) {
    val clean = name.take(14)
    val style = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        color = Color.White
    )
    val layout = textMeasurer.measure(clean, style = style)
    val padX = 7f
    val padY = 2.5f
    val boxW = layout.size.width + padX * 2f
    val boxH = layout.size.height + padY * 2f
    val left = centerX - boxW * 0.5f
    val top = headTopY - boxH - 12f
    drawRoundRect(
        color = Color(0xCC232528),
        topLeft = Offset(left, top),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(boxH * 0.5f, boxH * 0.5f)
    )
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(left + padX, top + padY)
    )
}

@Composable
fun CatPreviewCanvas(
    characterId: String = "cat",
    colorId: String,
    accessoryId: String,
    playerName: String = "",
    showNameTag: Boolean = false,
    modifier: Modifier = Modifier
) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier = modifier) {
        val catW = size.minDimension * 0.54f
        val catH = catW * 1.04f
        val x = (size.width - catW) * 0.5f
        val y = (size.height - catH) * 0.62f
        drawPicoCat(
            x = x,
            y = y,
            width = catW,
            height = catH,
            characterId = characterId,
            colorId = colorId,
            accessoryId = accessoryId,
            facingRight = true
        )
        if (showNameTag && playerName.isNotBlank()) {
            drawPlayerNameBadge(
                textMeasurer = measurer,
                name = playerName,
                centerX = size.width * 0.5f,
                headTopY = y
            )
        }
    }
}
