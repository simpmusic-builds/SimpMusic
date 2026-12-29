/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 */

package com.maxrave.simpmusic.ui.yassound

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The floating bar material: a translucent card with a hairline edge and a soft drop shadow, so it
 * sits above the page instead of being painted into it.
 */
@Composable
fun Modifier.yassoundGlass(
    radius: Dp = YassoundShape.BarRadius,
    fill: Color = YassoundPalette.Glass,
): Modifier =
    this
        .shadow(
            elevation = 22.dp,
            shape = RoundedCornerShape(radius),
            clip = false,
            ambientColor = Color.Black,
            spotColor = Color.Black,
        ).clip(RoundedCornerShape(radius))
        .background(fill)
        .border(1.dp, YassoundPalette.Stroke, RoundedCornerShape(radius))
