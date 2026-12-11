package com.rasijyothi.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Decorative divider inspired by a kolam: a row of dots (pulli) with a small diamond loop
 * between each pair. Original drawing; purely decorative, so it has no semantics.
 */
@Composable
fun KolamDivider(modifier: Modifier = Modifier) {
    val dotColor = MaterialTheme.colorScheme.tertiary
    val loopColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)

    Canvas(modifier = modifier.fillMaxWidth().height(16.dp)) {
        val step = 18.dp.toPx()
        val radius = 2.dp.toPx()
        val loop = 4.dp.toPx()
        val stroke = Stroke(width = 1.2.dp.toPx())
        val cy = size.height / 2f

        var x = step / 2f
        while (x <= size.width - step / 2f) {
            drawCircle(color = dotColor, radius = radius, center = Offset(x, cy))
            val mid = x + step / 2f
            if (mid + loop < size.width) {
                val diamond = Path().apply {
                    moveTo(mid, cy - loop)
                    lineTo(mid + loop, cy)
                    lineTo(mid, cy + loop)
                    lineTo(mid - loop, cy)
                    close()
                }
                drawPath(path = diamond, color = loopColor, style = stroke)
            }
            x += step
        }
    }
}
