/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 */

package com.maxrave.simpmusic.ui.yassound

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** The Yassound palette: near-black ground, one orange accent, everything else a quiet grey. */
object YassoundPalette {
    val Orange = Color(0xFFFF7A1A)
    val OrangeDim = Color(0x33FF7A1A)
    val OrangeGlow = Color(0x1AFF7A1A)

    val Ground = Color(0xFF0A0A0B)
    val Card = Color(0xFF15151A)
    val CardHigh = Color(0xFF1C1C22)
    val Chip = Color(0xFF232329)
    val Stroke = Color(0x1FFFFFFF)
    val Track = Color(0xFF2C2C33)

    val TextPrimary = Color(0xFFF6F6F8)
    val TextSecondary = Color(0xFF9A9AA4)
    val TextTertiary = Color(0xFF6E6E78)
}

/** Radii the design repeats. */
object YassoundShape {
    val CardRadius = 24.dp
    val TileRadius = 22.dp
    val BarRadius = 30.dp
    val ButtonSize = 42.dp
}
