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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.simpmusic.ui.icon.Favorite
import com.maxrave.simpmusic.ui.icon.FavoriteBorder
import com.maxrave.simpmusic.ui.icon.KeyboardArrowDown
import com.maxrave.simpmusic.ui.icon.MoreVert
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.icon.SkipPrevious
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentActions
import com.maxrave.simpmusic.ui.screen.player.content.NowPlayingContentState
import com.maxrave.simpmusic.viewModel.UIEvent

/**
 * The Yassound player: the sleeve as one large soft-cornered card, the title in a glass card, one
 * lyric line in a slot that never moves, then a thin progress line, a bare orange triangle between
 * two thin arrows, and what plays next.
 */
@Composable
fun NowPlayingContentYassound(
    state: NowPlayingContentState,
    actions: NowPlayingContentActions,
) {
    val screen = state.screenData
    val playing = state.controllerState.isPlaying
    val currentLine =
        screen.lyricsData?.lyrics?.lyrics?.lines
            ?.getOrNull(state.currentLyricLineIndex)
            ?.words
            ?.trim()
            .orEmpty()

    YassoundPage {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundGlassButton(SimpIcons.KeyboardArrowDown, "Close player") { actions.onDismiss() }
                Spacer(Modifier.weight(1f))
                RoundGlassButton(SimpIcons.MoreVert, "More") { actions.onShowMoreSheet() }
            }

            Spacer(Modifier.height(18.dp))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(YassoundShape.ArtworkRadius))
                        .background(YassoundPalette.Cover),
            ) {
                AsyncImage(
                    model = screen.thumbnailURL,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .yassoundGlass(YassoundShape.CardRadius)
                        .padding(start = 18.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = screen.nowPlayingTitle,
                        color = YassoundPalette.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = screen.artistName,
                        color = YassoundPalette.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier =
                        Modifier
                            .size(34.dp)
                            .background(YassoundPalette.OrangeSoft, RoundedCornerShape(10.dp))
                            .clickable { actions.onAddToYouTubeLiked() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (state.likeStatus) SimpIcons.Favorite else SimpIcons.FavoriteBorder,
                        contentDescription = "Like",
                        tint = YassoundPalette.Orange,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            // One fixed slot: the line changes inside it, the layout never moves.
            Box(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                Text(
                    text = currentLine.ifEmpty { "No lyrics for this song" },
                    color =
                        if (currentLine.isEmpty()) {
                            YassoundPalette.TextTertiary
                        } else {
                            YassoundPalette.TextPrimary.copy(alpha = 0.86f)
                        },
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Slider(
                value = state.sliderValue,
                onValueChange = { actions.onSliderChange(it) },
                onValueChangeFinished = { actions.onSliderChangeFinished() },
                valueRange = 0f..100f,
                colors =
                    SliderDefaults.colors().copy(
                        thumbColor = Color.White,
                        activeTrackColor = YassoundPalette.Orange,
                        inactiveTrackColor = YassoundPalette.Track,
                    ),
                modifier = Modifier.fillMaxWidth().height(26.dp),
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = yassoundClock(state.timelineState.current),
                    color = YassoundPalette.TextSecondary,
                    fontSize = 9.5f.sp,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = yassoundClock(state.timelineState.total),
                    color = YassoundPalette.TextSecondary,
                    fontSize = 9.5f.sp,
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(56.dp).clickable { actions.onUIEvent(UIEvent.Previous) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SimpIcons.SkipPrevious,
                        contentDescription = "Previous",
                        tint = YassoundPalette.TextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(28.dp))
                Box(
                    modifier = Modifier.size(64.dp).clickable { actions.onUIEvent(UIEvent.PlayPause) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (playing) SimpIcons.Pause else SimpIcons.PlayArrow,
                        contentDescription = if (playing) "Pause" else "Play",
                        tint = YassoundPalette.Orange,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Spacer(Modifier.width(34.dp))
                Box(
                    modifier = Modifier.size(56.dp).clickable { actions.onUIEvent(UIEvent.Next) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SimpIcons.SkipNext,
                        contentDescription = "Next",
                        tint = YassoundPalette.TextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            val queue = state.artworkQueue
            val upNext =
                if (queue.isEmpty()) {
                    emptyList()
                } else {
                    val start = (state.currentOrderIndex + 1).coerceIn(0, queue.size)
                    (queue.drop(start) + queue.take(start)).take(3)
                }
            if (upNext.isNotEmpty()) {
                Text(
                    text = "Up Next",
                    color = YassoundPalette.TextPrimary,
                    fontSize = YassoundType.SectionTitle.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    upNext.forEach { track ->
                        QueueRow(track = track, onClick = { actions.onQueueItemMore(track) })
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassPill("Lyrics") { actions.onShowFullscreenLyrics() }
                GlassPill("Queue") { actions.onShowQueue() }
                GlassPill("Info") { actions.onShowInfo() }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun RoundGlassButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .size(34.dp)
                .background(YassoundPalette.Chip, CircleShape)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = YassoundPalette.TextPrimary, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun GlassPill(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .height(34.dp)
                .background(YassoundPalette.Chip, RoundedCornerShape(17.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = YassoundPalette.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun QueueRow(
    track: Track,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(YassoundShape.CoverRadius))
                    .background(YassoundPalette.Cover),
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
                fontSize = YassoundType.RowTitle.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artists?.joinToString(", ") { it.name }.orEmpty(),
                color = YassoundPalette.TextSecondary,
                fontSize = 10.5f.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        track.duration?.let { duration ->
            Spacer(Modifier.width(8.dp))
            Text(
                text = duration,
                color = YassoundPalette.TextTertiary,
                fontSize = 10.5f.sp,
            )
        }
    }
}
