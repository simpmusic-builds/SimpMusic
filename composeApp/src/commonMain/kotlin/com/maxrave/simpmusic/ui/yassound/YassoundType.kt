/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 *
 * Inter (SIL Open Font License 1.1, see INTER-LICENSE.txt beside the font files) is the face the
 * approved design is set in: SF Pro cannot be shipped in an Android app, and Inter is the closest
 * free face to it.
 */

package com.maxrave.simpmusic.ui.yassound

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.inter_bold
import simpmusic.composeapp.generated.resources.inter_medium
import simpmusic.composeapp.generated.resources.inter_regular
import simpmusic.composeapp.generated.resources.inter_semibold

/** Inter, the four weights the design uses. */
@Composable
fun yassoundFontFamily(): FontFamily =
    FontFamily(
        Font(Res.font.inter_regular, FontWeight.Normal, FontStyle.Normal),
        Font(Res.font.inter_medium, FontWeight.Medium, FontStyle.Normal),
        Font(Res.font.inter_semibold, FontWeight.SemiBold, FontStyle.Normal),
        Font(Res.font.inter_bold, FontWeight.Bold, FontStyle.Normal),
    )
