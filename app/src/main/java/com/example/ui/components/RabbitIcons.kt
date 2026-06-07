package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RabbitIcon(
    level: Int,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 100.dp
) {
    // Beautiful warm theme colors
    val rabbitColor = Color(0xFFFBFBFB)
    val innerEarColor = Color(0xFFFFB7B2)
    val strokeColor = Color(0xFF3E2723) // Dark warm brown stroke
    val shadowColor = Color(0x1F000000)
    val cheekColor = Color(0xFFFFCDD2)
    val eyeColor = Color(0xFF424242)
    val noseColor = Color(0xFFE91E63)
    val crownGold = Color(0xFFFFC107)
    val crownGoldDark = Color(0xFFFFA000)
    val gemRed = Color(0xFFD32F2F)

    Canvas(
        modifier = modifier
            .size(sizeDp)
            .padding(4.dp)
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Draw shadow
        drawOval(
            color = shadowColor,
            topLeft = Offset(cx - w * 0.35f, h * 0.82f),
            size = Size(w * 0.7f, h * 0.12f)
        )

        // 1. Drawing the Body (lower section of canvas)
        val bodyWidth = w * 0.52f
        val bodyHeight = h * 0.44f
        val bodyLeft = cx - bodyWidth / 2f
        val bodyTop = cy - h * 0.05f

        // Draw body
        drawOval(
            color = rabbitColor,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight)
        )
        // Body outline
        drawOval(
            color = strokeColor,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyWidth, bodyHeight),
            style = Stroke(width = w * 0.03f)
        )

        // 2. Head
        val headWidth = w * 0.46f
        val headHeight = h * 0.36f
        val headLeft = cx - headWidth / 2f
        val headTop = cy - h * 0.32f

        // 3. Ears (drawn behind the head)
        // Left Ear
        val earW = w * 0.11f
        val earH = h * 0.36f
        val earLeftX = cx - w * 0.14f
        val earLeftY = headTop - h * 0.22f

        // Path for rotated left ear
        val pathLeftEar = Path().apply {
            moveTo(earLeftX, earLeftY + earH * 0.5f)
            cubicTo(
                earLeftX - earW, earLeftY,
                earLeftX + earW * 0.5f, earLeftY - earH * 0.1f,
                earLeftX + earW, earLeftY + earH * 0.5f
            )
            lineTo(earLeftX + earW * 0.8f, headTop + headHeight * 0.3f)
            lineTo(earLeftX - earW * 0.2f, headTop + headHeight * 0.3f)
            close()
        }
        drawPath(path = pathLeftEar, color = rabbitColor)
        drawPath(path = pathLeftEar, color = strokeColor, style = Stroke(width = w * 0.03f))

        // Inner Left Ear (pink)
        val innerPathLeftEar = Path().apply {
            moveTo(earLeftX + earW * 0.2f, earLeftY + earH * 0.5f)
            cubicTo(
                earLeftX - earW * 0.3f, earLeftY + earH * 0.15f,
                earLeftX + earW * 0.5f, earLeftY + earH * 0.1f,
                earLeftX + earW * 0.7f, earLeftY + earH * 0.5f
            )
            lineTo(earLeftX + earW * 0.6f, headTop + headHeight * 0.2f)
            lineTo(earLeftX + earW * 0.3f, headTop + headHeight * 0.2f)
            close()
        }
        drawPath(path = innerPathLeftEar, color = innerEarColor)

        // Right Ear
        val earRightX = cx + w * 0.03f
        val earRightY = headTop - h * 0.22f

        val pathRightEar = Path().apply {
            moveTo(earRightX, earRightY + earH * 0.5f)
            cubicTo(
                earRightX, earRightY - earH * 0.1f,
                earRightX + earW * 2f, earLeftY,
                earRightX + earW, earRightY + earH * 0.5f
            )
            lineTo(earRightX + earW * 1.2f, headTop + headHeight * 0.3f)
            lineTo(earRightX + earW * 0.2f, headTop + headHeight * 0.3f)
            close()
        }
        drawPath(path = pathRightEar, color = rabbitColor)
        drawPath(path = pathRightEar, color = strokeColor, style = Stroke(width = w * 0.03f))

        // Inner Right Ear (pink)
        val innerPathRightEar = Path().apply {
            moveTo(earRightX + earW * 0.3f, earRightY + earH * 0.5f)
            cubicTo(
                earRightX + earW * 0.3f, earRightY + earH * 0.1f,
                earRightX + earW * 1.3f, earRightY + earH * 0.15f,
                earRightX + earW * 0.8f, earRightY + earH * 0.5f
            )
            lineTo(earRightX + earW * 0.7f, headTop + headHeight * 0.2f)
            lineTo(earRightX + earW * 0.4f, headTop + headHeight * 0.2f)
            close()
        }
        drawPath(path = innerPathRightEar, color = innerEarColor)

        // Draw Head Oval
        drawOval(
            color = rabbitColor,
            topLeft = Offset(headLeft, headTop),
            size = Size(headWidth, headHeight)
        )
        drawOval(
            color = strokeColor,
            topLeft = Offset(headLeft, headTop),
            size = Size(headWidth, headHeight),
            style = Stroke(width = w * 0.03f)
        )

        // Face - Cheeks (Pink blush)
        drawCircle(
            color = cheekColor,
            radius = headWidth * 0.14f,
            center = Offset(headLeft + headWidth * 0.2f, headTop + headHeight * 0.65f)
        )
        drawCircle(
            color = cheekColor,
            radius = headWidth * 0.14f,
            center = Offset(headLeft + headWidth * 0.8f, headTop + headHeight * 0.65f)
        )

        // Face - Eyes
        val eyeRadius = w * 0.022f
        drawCircle(
            color = eyeColor,
            radius = eyeRadius,
            center = Offset(headLeft + headWidth * 0.32f, headTop + headHeight * 0.5f)
        )
        drawCircle(
            color = eyeColor,
            radius = eyeRadius,
            center = Offset(headLeft + headWidth * 0.68f, headTop + headHeight * 0.5f)
        )

        // Face - Nose (Cute little pink triangle)
        val noseCenterY = headTop + headHeight * 0.58f
        val nosePath = Path().apply {
            moveTo(cx, noseCenterY - w * 0.015f)
            lineTo(cx - w * 0.02f, noseCenterY + w * 0.005f)
            lineTo(cx + w * 0.02f, noseCenterY + w * 0.005f)
            close()
        }
        drawPath(path = nosePath, color = noseColor)

        // Face - Mouth (Whiskers and curves)
        // Left mouth curve
        val mouthY = noseCenterY + w * 0.012f
        val mouthPath = Path().apply {
            moveTo(cx, mouthY)
            quadraticTo(
                cx - w * 0.04f, mouthY + h * 0.03f,
                cx - w * 0.06f, mouthY + h * 0.01f
            )
            moveTo(cx, mouthY)
            quadraticTo(
                cx + w * 0.04f, mouthY + h * 0.03f,
                cx + w * 0.06f, mouthY + h * 0.01f
            )
        }
        drawPath(
            path = mouthPath,
            color = strokeColor,
            style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
        )

        // Whiskers (Bıyık)
        // Left side whiskers
        val whiskerY1 = headTop + headHeight * 0.62f
        drawLine(
            color = strokeColor,
            start = Offset(headLeft + headWidth * 0.12f, whiskerY1),
            end = Offset(headLeft - headWidth * 0.08f, whiskerY1 - h * 0.01f),
            strokeWidth = w * 0.015f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = strokeColor,
            start = Offset(headLeft + headWidth * 0.12f, whiskerY1 + h * 0.03f),
            end = Offset(headLeft - headWidth * 0.08f, whiskerY1 + h * 0.04f),
            strokeWidth = w * 0.015f,
            cap = StrokeCap.Round
        )

        // Right side whiskers
        drawLine(
            color = strokeColor,
            start = Offset(headLeft + headWidth * 0.88f, whiskerY1),
            end = Offset(headLeft + headWidth * 1.08f, whiskerY1 - h * 0.01f),
            strokeWidth = w * 0.015f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = strokeColor,
            start = Offset(headLeft + headWidth * 0.88f, whiskerY1 + h * 0.03f),
            end = Offset(headLeft + headWidth * 1.08f, whiskerY1 + h * 0.04f),
            strokeWidth = w * 0.015f,
            cap = StrokeCap.Round
        )

        // 4. Kuyruk (Tail) - Visible only for level >= 3 (Ultra Tavşan & Ultra Lüks)
        if (level >= 3) {
            val tailRadius = w * 0.11f
            val tailX = bodyLeft + bodyWidth * 0.94f
            val tailY = bodyTop + bodyHeight * 0.68f

            // A cloud of 3 overlapping bubbles for the fluffy tail!
            drawCircle(
                color = strokeColor,
                radius = tailRadius + w * 0.015f,
                center = Offset(tailX, tailY)
            )
            drawCircle(
                color = strokeColor,
                radius = tailRadius * 0.8f + w * 0.015f,
                center = Offset(tailX - tailRadius * 0.5f, tailY - tailRadius * 0.4f)
            )

            drawCircle(
                color = rabbitColor,
                radius = tailRadius,
                center = Offset(tailX, tailY)
            )
            drawCircle(
                color = rabbitColor,
                radius = tailRadius * 0.8f,
                center = Offset(tailX - tailRadius * 0.5f, tailY - tailRadius * 0.4f)
            )

            // Dynamic detail on tail
            drawCircle(
                color = innerEarColor,
                radius = tailRadius * 0.4f,
                center = Offset(tailX - tailRadius * 0.1f, tailY - tailRadius * 0.1f)
            )
        }

        // 5. Crown (Taç) - Visible only for level >= 4 (Ultra Lüks Tavşan)
        if (level >= 4) {
            val crownW = headWidth * 0.65f
            val crownH = h * 0.18f
            val crownL = cx - crownW / 2f
            val crownT = headTop - crownH * 0.65f

            val crownPath = Path().apply {
                moveTo(crownL, crownT + crownH)
                lineTo(crownL, crownT + crownH * 0.2f) // Left point side
                lineTo(crownL + crownW * 0.25f, crownT + crownH * 0.5f) // Down left
                lineTo(crownL + crownW * 0.5f, crownT) // Center high point
                lineTo(crownL + crownW * 0.75f, crownT + crownH * 0.5f) // Down right
                lineTo(crownL + crownW, crownT + crownH * 0.2f) // Right point side
                lineTo(crownL + crownW, crownT + crownH) // Right base
                close()
            }

            // Fill crown with a shining gold gradient
            drawPath(
                path = crownPath,
                brush = Brush.verticalGradient(listOf(crownGold, crownGoldDark))
            )

            // Outline crown
            drawPath(
                path = crownPath,
                color = strokeColor,
                style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
            )

            // Draw crown base band line
            drawLine(
                color = strokeColor,
                start = Offset(crownL, crownT + crownH * 0.8f),
                end = Offset(crownL + crownW, crownT + crownH * 0.8f),
                strokeWidth = w * 0.02f
            )

            // Draw shiny gems on top of the three crown peaks!
            // Left peak
            drawCircle(
                color = gemRed,
                radius = w * 0.022f,
                center = Offset(crownL, crownT + crownH * 0.2f)
            )
            drawCircle(
                color = strokeColor,
                radius = w * 0.022f,
                center = Offset(crownL, crownT + crownH * 0.2f),
                style = Stroke(width = w * 0.01f)
            )

            // Center high peak
            drawCircle(
                color = gemRed,
                radius = w * 0.024f,
                center = Offset(cx, crownT)
            )
            drawCircle(
                color = strokeColor,
                radius = w * 0.024f,
                center = Offset(cx, crownT),
                style = Stroke(width = w * 0.01f)
            )

            // Right peak
            drawCircle(
                color = gemRed,
                radius = w * 0.022f,
                center = Offset(crownL + crownW, crownT + crownH * 0.2f)
            )
            drawCircle(
                color = strokeColor,
                radius = w * 0.022f,
                center = Offset(crownL + crownW, crownT + crownH * 0.2f),
                style = Stroke(width = w * 0.01f)
            )

            // Mini gem in the middle band
            drawCircle(
                color = Color.Cyan,
                radius = w * 0.015f,
                center = Offset(cx, crownT + crownH * 0.9f)
            )
            drawCircle(
                color = strokeColor,
                radius = w * 0.015f,
                center = Offset(cx, crownT + crownH * 0.9f),
                style = Stroke(width = w * 0.008f)
            )
        }
    }
}
