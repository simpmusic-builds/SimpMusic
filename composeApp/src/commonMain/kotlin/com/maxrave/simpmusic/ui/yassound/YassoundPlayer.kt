/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 */

package com.maxrave.simpmusic.ui.yassound

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.KeyboardArrowLeft
import com.maxrave.simpmusic.ui.icon.Download
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.Share
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentActions
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentState
import com.maxrave.simpmusic.viewModel.UIEvent

/**
 * The Yassound player: the sleeve as one large rounded card with the play control sitting on it,
 * the title and artist under it, three action pills, and the queue below.
 */
@Composable
fun NowPlayingContentYassound(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val screen = state.screenData
    val playing = state.controllerState.isPlaying
    val total = state.timelineState.total
    val current = state.timelineState.current

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(YassoundPalette.Ground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIconButton(SimpIcons.KeyboardArrowLeft) { actions.onDismiss() }
            Spacer(Modifier.weight(1f))
            RoundIconButton(SimpIcons.Share) { actions.onShowMoreSheet() }
            Spacer(Modifier.width(8.dp))
            RoundIconButton(SimpIcons.MoreVert) { actions.onShowMoreSheet() }
        }

        Spacer(Modifier.height(16.dp))
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(YassoundPalette.CardHigh),
        ) {
            AsyncImage(
                model = screen.thumbnailURL,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .size(66.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(YassoundPalette.Orange)
                        .clickable { actions.onUIEvent(UIEvent.PlayPause) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (playing) SimpIcons.Pause else SimpIcons.PlayArrow,
                    contentDescription = if (playing) "إيقاف مؤقت" else "تشغيل",
                    tint = Color(0xFF16110A),
                    modifier = Modifier.size(30.dp),
                )
            }
            Column(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0x66000000))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Slider(
                    value = state.sliderValue,
                    onValueChange = { actions.onSliderChange(it) },
                    onValueChangeFinished = { actions.onSliderChangeFinished() },
                    valueRange = 0f..100f,
                    colors =
                        SliderDefaults.colors(
                            thumbColor = YassoundPalette.Orange,
                            activeTrackColor = YassoundPalette.Orange,
                            inactiveTrackColor = Color(0x66FFFFFF),
                        ),
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = formatTime(current),
                        color = YassoundPalette.TextPrimary,
                        fontSize = 12.sp,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = formatTime(total),
                        color = YassoundPalette.TextPrimary,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = screen.nowPlayingTitle.ifEmpty { "لا شيء يعمل الآن" },
            color = YassoundPalette.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = listOfNotNull(screen.artistName.takeIf { it.isNotBlank() }, state.audioQualityLabel).joinToString(" · "),
            color = YassoundPalette.TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
        )

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionPill("حفظ", SimpIcons.FavoriteBorder) { actions.onShowAddToPlaylist() }
            ActionPill("مشاركة", SimpIcons.Share) { actions.onShowMoreSheet() }
            ActionPill("تنزيل", SimpIcons.Download) { actions.onShowInfo() }
        }

        if (state.artworkQueue.isNotEmpty()) {
            Spacer(Modifier.height(22.dp))
            Text(
                text = "التالي",
                color = YassoundPalette.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            state.artworkQueue
                .drop(state.currentOrderIndex + 1)
                .take(8)
                .forEach { track ->
                    QueueRow(track) { actions.onQueueItemMore(track) }
                }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun RoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .size(42.dp)
                .background(YassoundPalette.Chip, CircleShape)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = YassoundPalette.TextPrimary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .background(YassoundPalette.Card, RoundedCornerShape(18.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = YassoundPalette.TextPrimary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = YassoundPalette.TextPrimary, fontSize = 13.sp)
    }
}

@Composable
private fun QueueRow(
    track: Track,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(width = 84.dp, height = 56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(YassoundPalette.CardHigh),
        ) {
            AsyncImage(
                model = track.thumbnails?.lastOrNull()?.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = YassoundPalette.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = track.views ?: track.duration.orEmpty(),
                color = YassoundPalette.TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun formatTime(millis: Long): String {
    if (millis <= 0L) return "0:00"
    val totalSeconds = (millis / 1000L).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${if (seconds < 10) "0$seconds" else seconds.toString()}"
}
