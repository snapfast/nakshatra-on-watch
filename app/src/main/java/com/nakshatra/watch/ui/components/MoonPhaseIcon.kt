package com.nakshatra.watch.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nakshatra.watch.ui.theme.YellowPrimary
import com.nakshatra.watch.ui.theme.YellowText
import kotlin.math.cos

/**
 * Minimal vector moon-phase disc drawn from real Moon-Sun elongation (0..360°),
 * replacing inconsistent OEM Unicode emojis.
 */
@Composable
fun MoonPhaseIcon(
    elongationDegrees: Double,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    litColor: Color = YellowPrimary,
    shadowColor: Color = Color(0xFF44403C),
    borderColor: Color = YellowText
) {
    val normElong = ((elongationDegrees % 360.0) + 360.0) % 360.0
    val rad = Math.toRadians(normElong)
    val isWaxing = normElong in 0.0..180.0
    val terminatorFactor = cos(rad).toFloat() // 1 = New, 0 = Quarter, -1 = Full

    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f - 0.6f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val discRect = Rect(cx - r, cy - r, cx + r, cy + r)

        val circleClip = Path().apply { addOval(discRect) }

        clipPath(circleClip) {
            // Base dark side
            drawCircle(color = shadowColor, radius = r, center = Offset(cx, cy))

            // Lit hemisphere on waxing (right) or waning (left) side
            val litPath = Path().apply {
                if (isWaxing) {
                    arcTo(discRect, startAngleDegrees = -90f, sweepAngleDegrees = 180f, forceMoveTo = true)
                    val innerRx = r * kotlin.math.abs(terminatorFactor)
                    val innerRect = Rect(cx - innerRx, cy - r, cx + innerRx, cy + r)
                    if (terminatorFactor >= 0f) {
                        // Crescent: carve shadow back from right half
                        arcTo(innerRect, startAngleDegrees = 90f, sweepAngleDegrees = -180f, forceMoveTo = false)
                    } else {
                        // Gibbous: bulge lit part onto left half
                        arcTo(innerRect, startAngleDegrees = 90f, sweepAngleDegrees = 180f, forceMoveTo = false)
                    }
                } else {
                    arcTo(discRect, startAngleDegrees = 90f, sweepAngleDegrees = 180f, forceMoveTo = true)
                    val innerRx = r * kotlin.math.abs(terminatorFactor)
                    val innerRect = Rect(cx - innerRx, cy - r, cx + innerRx, cy + r)
                    if (terminatorFactor >= 0f) {
                        // Crescent: carve shadow back from left half
                        arcTo(innerRect, startAngleDegrees = -90f, sweepAngleDegrees = 180f, forceMoveTo = false)
                    } else {
                        // Gibbous: bulge lit part onto right half
                        arcTo(innerRect, startAngleDegrees = -90f, sweepAngleDegrees = -180f, forceMoveTo = false)
                    }
                }
                close()
            }
            drawPath(path = litPath, color = litColor)
        }

        drawCircle(
            color = borderColor.copy(alpha = 0.55f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx() * 0.8f)
        )
    }
}
