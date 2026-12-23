package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.compose.LocalTahaPalette
import com.v2ray.ang.ui.mobile.main.MainAction
import kotlinx.coroutines.launch

private val KNOB_SIZE = 58.dp
private val BAR_MAX_WIDTH = 480.dp
private const val TEXT_MAX_SP = 14f
private const val TEXT_MIN_SP = 10f
private const val TEXT_LINE_HEIGHT_FACTOR = 1.3f

/**
 * TahaNG connect dock.
 *
 * A floating obsidian capsule: pulsing link indicator + status readout on the left, a gradient
 * connect core on the right that breathes an orbit ring while the tunnel is live. The core always
 * sits on the physical right edge. Tapping the capsule tests the current server.
 */
@Composable
fun MainBottomBar(
    displayText: String,
    isRunning: Boolean,
    isDarkTheme: Boolean,
    onAction: (MainAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val palette = LocalTahaPalette.current
    val rotationAnim = remember { Animatable(0f) }
    val textLayoutDirection = LocalLayoutDirection.current

    val pulse = androidx.compose.animation.core.rememberInfiniteTransition(label = "dock-pulse")
        .animateFloat(
            initialValue = 0.35f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot-alpha"
        )
    val orbit = androidx.compose.animation.core.rememberInfiniteTransition(label = "dock-orbit")
        .animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbit-angle"
        )

    LaunchedEffect(isRunning) {
        if (!isRunning) {
            rotationAnim.snapTo(0f)
        }
    }

    val twoLinesHeight = with(LocalDensity.current) {
        (TEXT_MAX_SP * TEXT_LINE_HEIGHT_FACTOR * 2).sp.toDp()
    }
    val trackHeight = maxOf(KNOB_SIZE + 20.dp, twoLinesHeight + 30.dp)
    val knobInset = (trackHeight - KNOB_SIZE) / 2
    val capsuleShape = RoundedCornerShape(percent = 50)
    val borderBrush = if (isRunning) {
        Brush.horizontalGradient(
            listOf(palette.auroraMint.copy(alpha = 0.75f), palette.auroraViolet.copy(alpha = 0.45f))
        )
    } else {
        Brush.horizontalGradient(
            listOf(Color(0xFF29344B), Color(0xFF1B2438))
        )
    }

    Box(
        modifier = modifier
            .widthIn(max = BAR_MAX_WIDTH)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 14.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
            ) {
                // Capsule shell
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .shadow(elevation = 16.dp, shape = capsuleShape, ambientColor = palette.auroraMint, spotColor = palette.auroraViolet)
                        .clip(capsuleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(palette.dockSurface, palette.dockTrack)
                            )
                        )
                        .border(width = 1.dp, brush = borderBrush, shape = capsuleShape)
                        .clickable(onClick = { onAction(MainAction.TestCurrentServer) })
                )

                // Live sheen when running
                if (isRunning) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(capsuleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        palette.auroraMint.copy(alpha = 0.10f),
                                        Color.Transparent,
                                        palette.auroraViolet.copy(alpha = 0.08f)
                                    )
                                )
                            )
                    )
                }

                CompositionLocalProvider(LocalLayoutDirection provides textLayoutDirection) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth()
                            .absolutePadding(left = 20.dp, right = KNOB_SIZE + knobInset + 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(modifier = Modifier.size(8.dp)) {
                                    drawCircle(
                                        color = if (isRunning) palette.auroraMint.copy(alpha = pulse.value)
                                        else Color(0xFF5E6C86),
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isRunning) "TAHA · LINK LIVE" else "TAHA · STANDBY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.6.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isRunning) palette.auroraMint else Color(0xFF8896B0),
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.height(1.dp))
                            var fontSizeSp by remember(displayText) { mutableFloatStateOf(TEXT_MAX_SP) }
                            Text(
                                text = displayText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * TEXT_LINE_HEIGHT_FACTOR).sp,
                                    lineHeightStyle = LineHeightStyle(
                                        alignment = LineHeightStyle.Alignment.Center,
                                        trim = LineHeightStyle.Trim.None
                                    )
                                ),
                                color = Color(0xFFEAF0FA),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                onTextLayout = { layout ->
                                    if (layout.hasVisualOverflow && fontSizeSp > TEXT_MIN_SP) {
                                        fontSizeSp = (fontSizeSp - 1f).coerceAtLeast(TEXT_MIN_SP)
                                    }
                                },
                                modifier = Modifier.semantics { contentDescription = displayText }
                            )
                        }
                    }
                }

                // Connect core on the physical right edge
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = (knobInset - 6.dp).coerceAtLeast(0.dp))
                        .size(KNOB_SIZE + 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isRunning) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 2.dp.toPx()
                            val inset = stroke / 2f
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        palette.auroraMint,
                                        Color(0xFF54C8FF),
                                        palette.auroraViolet,
                                        palette.auroraMint
                                    ),
                                    center = Offset(size.width / 2f, size.height / 2f)
                                ),
                                startAngle = orbit.value,
                                sweepAngle = 230f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(KNOB_SIZE)
                            .shadow(10.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    if (isRunning) listOf(palette.auroraMint, Color(0xFF54C8FF))
                                    else listOf(palette.auroraViolet, palette.auroraMint)
                                )
                            )
                            .clickable {
                                if (!isRunning) {
                                    scope.launch {
                                        rotationAnim.animateTo(
                                            targetValue = 720f,
                                            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
                                        )
                                    }
                                }
                                onAction(MainAction.ToggleService)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = if (isRunning) painterResource(R.drawable.ic_stop_24dp)
                            else painterResource(R.drawable.ic_play_24dp),
                            contentDescription = stringResource(
                                if (isRunning) R.string.acc_stop else R.string.acc_start
                            ),
                            tint = if (isRunning) Color(0xFF03160F) else Color.White,
                            modifier = Modifier
                                .size(26.dp)
                                .graphicsLayer { rotationZ = rotationAnim.value }
                        )
                    }
                }
            }
        }
    }
}
