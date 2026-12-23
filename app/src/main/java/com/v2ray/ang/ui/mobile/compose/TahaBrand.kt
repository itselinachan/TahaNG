package com.v2ray.ang.ui.mobile.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * TahaNG brand mark: a split orbit ring, a rounded "T" and a single gold spark.
 * Drawn with Canvas so it stays crisp at every density.
 */
@Composable
fun TahaGlyph(
    size: Dp = 26.dp,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    val palette = LocalTahaPalette.current
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val stroke = w * 0.075f
        val cx = w / 2f
        val cy = this.size.height / 2f
        val orbit = w * 0.43f
        val arcBrush = Brush.sweepGradient(
            listOf(palette.auroraMint, Color(0xFF54C8FF), palette.auroraViolet, palette.auroraMint),
            center = Offset(cx, cy)
        )
        drawArc(
            brush = arcBrush,
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(cx - orbit, cy - orbit),
            size = Size(orbit * 2f, orbit * 2f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawArc(
            brush = arcBrush,
            startAngle = 25f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(cx - orbit, cy - orbit),
            size = Size(orbit * 2f, orbit * 2f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // T glyph
        val barW = w * 0.46f
        val barH = w * 0.12f
        val stemW = w * 0.13f
        val stemH = w * 0.36f
        val top = cy - w * 0.21f
        val glyphBrush = Brush.verticalGradient(
            colors = listOf(tint, palette.auroraMint),
            startY = top,
            endY = top + stemH + barH
        )
        drawRoundRect(
            brush = glyphBrush,
            topLeft = Offset(cx - barW / 2f, top),
            size = Size(barW, barH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barH / 2f)
        )
        drawRoundRect(
            brush = glyphBrush,
            topLeft = Offset(cx - stemW / 2f, top + barH * 0.35f),
            size = Size(stemW, stemH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(stemW / 2f)
        )
        // spark
        val spark = w * 0.085f
        drawCircle(
            color = palette.auroraGold,
            radius = spark,
            center = Offset(cx + w * 0.33f, cy - w * 0.34f)
        )
    }
}

@Composable
fun TahaWordmark(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    val palette = LocalTahaPalette.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TahaGlyph(size = size + 6.dp)
        Text(
            text = "TahaNG",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp,
                brush = Brush.horizontalGradient(
                    listOf(MaterialTheme.colorScheme.onSurface, palette.auroraMint)
                )
            )
        )
    }
}
