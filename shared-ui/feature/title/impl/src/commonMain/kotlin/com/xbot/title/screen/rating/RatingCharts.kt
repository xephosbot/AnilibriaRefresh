package com.xbot.title.screen.rating

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.unit.dp

@Composable
internal fun RatingHistogram(
    votesByScore: Map<Int, Int>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    val reveal = rememberReveal()
    val maxVotes = votesByScore.values.maxOrNull()?.takeIf { it > 0 } ?: 1

    Column(
        modifier = modifier.then(reveal.modifier),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for (score in MAX_SCORE downTo 1) {
            val share = (votesByScore[score] ?: 0).toFloat() / maxVotes
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    modifier = Modifier.width(18.dp),
                    text = score.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .drawBehind {
                            drawBar(
                                fraction = share * reveal.progress,
                                color = barColor,
                                trackColor = trackColor
                            )
                        }
                )
            }
        }
    }
}

@Composable
internal fun StackedBar(segments: List<BarSegment>, modifier: Modifier = Modifier) {
    val reveal = rememberReveal()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .then(reveal.modifier)
    ) {
        drawStackedBar(segments = segments, gap = 2.dp.toPx(), progress = reveal.progress)
    }
}

private fun DrawScope.drawBar(fraction: Float, color: Color, trackColor: Color) {
    val radius = CornerRadius(size.height / 2)
    drawRoundRect(color = trackColor, cornerRadius = radius)
    if (fraction > 0f) {
        val width = (size.width * fraction).coerceIn(size.height, size.width)
        drawRoundRect(color = color, size = size.copy(width = width), cornerRadius = radius)
    }
}

private fun DrawScope.drawStackedBar(segments: List<BarSegment>, gap: Float, progress: Float) {
    val visible = segments.filter { it.value > 0 }
    if (visible.isEmpty()) return

    val total = visible.sumOf { it.value }.toFloat()
    val minWidth = size.height
    val flexibleWidth =
        (size.width - gap * (visible.size - 1) - minWidth * visible.size).coerceAtLeast(0f)
    val radius = CornerRadius(size.height / 2)

    clipRect(right = size.width * progress.coerceIn(0f, 1f)) {
        var x = 0f
        visible.forEach { segment ->
            val width = minWidth + flexibleWidth * segment.value / total
            drawRoundRect(
                color = segment.color,
                topLeft = Offset(x, 0f),
                size = Size(width, size.height),
                cornerRadius = radius
            )
            x += width + gap
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun rememberReveal(): Reveal {
    val revealed = rememberSaveable { mutableStateOf(false) }
    val progress = animateFloatAsState(
        targetValue = if (revealed.value) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()
    )
    return remember(revealed, progress) { Reveal(revealed, progress) }
}

@Stable
private class Reveal(revealed: MutableState<Boolean>, private val progressState: State<Float>) {
    val progress: Float
        get() = progressState.value

    val modifier: Modifier = Modifier.onVisibilityChanged { visible ->
        if (visible) revealed.value = true
    }
}

private const val MAX_SCORE = 10
