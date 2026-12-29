/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 */

package com.maxrave.simpmusic.ui.yassound

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** The Yassound palette: near-black ground, one orange, everything else a quiet grey. */
object YassoundPalette {
    val Orange = Color(0xFFFF7A1A)
    val OrangeSoft = Color(0x33FF7A1A)
    val OnOrange = Color(0xFF17110A)

    val Ground = Color(0xFF08080A)
    /** Glass: a translucent card that lets the ground through, the way the design's bars read. */
    val Glass = Color(0xE6141418)
    val GlassHigh = Color(0x1FFFFFFF)
    val Chip = Color(0xFF1B1B21)
    val Cover = Color(0xFF1D1D24)
    val Stroke = Color(0x1FFFFFFF)
    val Track = Color(0xFF3A3A42)

    val TextPrimary = Color(0xFFF2F2F2)
    val TextSecondary = Color(0xFF9A9A9A)
    val TextTertiary = Color(0xFF6E6E78)
}

/** One radius family, as the design set it: bars, cards, covers, pills. */
object YassoundShape {
    val BarRadius = 16.dp
    val CardRadius = 18.dp
    val ArtworkRadius = 18.dp
    val CoverRadius = 10.dp
}

/** The specimen's sizes, at phone density (design pixels / 2). */
object YassoundType {
    val PageTitle = 27
    val SectionTitle = 18
    val RowTitle = 13
    val Meta = 11f
    val TabLabel = 10f
}

/**
 * The page: a warm orange glow from the top-left corner falling away before it reaches the text,
 * and a weaker one in the bottom-right. Both sit above the ground and below everything else.
 */
@Composable
fun YassoundPage(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(YassoundPalette.Ground)
                .drawBehind {
                    drawRect(
                        brush =
                            Brush.radialGradient(
                                colorStops =
                                    arrayOf(
                                        0f to YassoundPalette.Orange.copy(alpha = 0.22f),
                                        0.55f to YassoundPalette.Orange.copy(alpha = 0.07f),
                                        1f to Color.Transparent,
                                    ),
                                center = Offset(0f, -size.width * 0.10f),
                                radius = size.width * 0.95f,
                            ),
                    )
                    drawRect(
                        brush =
                            Brush.radialGradient(
                                colorStops =
                                    arrayOf(
                                        0f to YassoundPalette.Orange.copy(alpha = 0.16f),
                                        0.6f to YassoundPalette.Orange.copy(alpha = 0.04f),
                                        1f to Color.Transparent,
                                    ),
                                center = Offset(size.width, size.height),
                                radius = size.width * 0.8f,
                            ),
                    )
                },
        content = content,
    )
}
