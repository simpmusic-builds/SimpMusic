/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 */

package com.maxrave.simpmusic.ui.yassound

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.ui.icon.Add
import com.maxrave.simpmusic.ui.icon.Close
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.Movie
import com.maxrave.simpmusic.ui.icon.MusicNote
import com.maxrave.simpmusic.ui.icon.Pause
import com.maxrave.simpmusic.ui.icon.PlayArrow
import com.maxrave.simpmusic.ui.icon.RssFeed
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import com.maxrave.simpmusic.ui.navigation.destination.home.HomeDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination
import com.maxrave.domain.data.model.browse.album.Track

/** The four tabs, in the order the design fixes them. */
private data class YassoundTab(
    val label: String,
    val icon: ImageVector,
    val route: Any,
)

private val yassoundTabs =
    listOf(
        YassoundTab("Music", SimpIcons.MusicNote, HomeDestination),
        YassoundTab("Podcasts", SimpIcons.RssFeed, PodcastsDestination),
        YassoundTab("YouTube", SimpIcons.Movie, YouTubeDestination),
        YassoundTab("Library", SimpIcons.LibraryMusic, LibraryDestination),
    )

/**
 * The header every page wears: the wordmark, then search, settings and add as glass buttons.
 * Tapping search grows a field across the whole bar; submitting it opens the app's search page.
 */
@Composable
fun YassoundTopBar(
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onAdd: () -> Unit,
    topInset: androidx.compose.ui.unit.Dp = 0.dp,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(expanded) {
        if (expanded) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, top = topInset)
                .height(44.dp)
                .yassoundGlass(YassoundShape.BarRadius)
                .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(
            visible = !expanded,
            enter = fadeIn(tween(160)) + slideInHorizontally(tween(320, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f))) { -it / 2 },
            exit = fadeOut(tween(120)) + shrinkHorizontally(tween(200)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Yass",
                    color = YassoundPalette.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                )
                Text(
                    text = "ound",
                    color = YassoundPalette.Orange,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (expanded) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = SimpIcons.Search,
                    contentDescription = null,
                    tint = YassoundPalette.TextSecondary,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Songs, artists, albums",
                            color = YassoundPalette.TextTertiary,
                            fontSize = 13.sp,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle =
                            androidx.compose.ui.text.TextStyle(
                                color = YassoundPalette.TextPrimary,
                                fontSize = 13.sp,
                            ),
                        cursorBrush = SolidColor(YassoundPalette.Orange),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions =
                            KeyboardActions(
                                onSearch = {
                                    expanded = false
                                    onSearch()
                                },
                            ),
                        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier =
                        Modifier
                            .size(30.dp)
                            .background(YassoundPalette.Chip, CircleShape)
                            .clickable {
                                expanded = false
                                query = ""
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SimpIcons.Close,
                        contentDescription = "Close search",
                        tint = YassoundPalette.TextPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        } else {
            YassoundHeaderButton(SimpIcons.Search, { expanded = true })
            Spacer(Modifier.width(8.dp))
            YassoundHeaderButton(SimpIcons.Settings, onSettings)
            Spacer(Modifier.width(8.dp))
            YassoundHeaderButton(SimpIcons.Add, onAdd, tint = YassoundPalette.Orange)
        }
    }
}

@Composable
private fun YassoundHeaderButton(
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color = YassoundPalette.TextPrimary,
) {
    Box(
        modifier = Modifier.size(48.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(30.dp).background(YassoundPalette.Chip, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        }
    }
}

/**
 * The mini player: its own pill above the tab bar, with a clear gap, so it never sits on top of the
 * page's last row.
 */
@Composable
fun YassoundMiniPlayer(
    track: Track?,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(56.dp)
                .yassoundGlass(28.dp)
                .clickable(onClick = onClick)
                .padding(start = 8.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(YassoundShape.CoverRadius))
                    .background(YassoundPalette.Cover),
        ) {
            AsyncImage(
                model = track?.thumbnails?.lastOrNull()?.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track?.title.orEmpty(),
                color = YassoundPalette.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track?.artists?.joinToString(", ") { it.name }.orEmpty(),
                color = YassoundPalette.TextSecondary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier.size(48.dp).clickable(onClick = onPlayPause),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isPlaying) SimpIcons.Pause else SimpIcons.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = YassoundPalette.Orange,
                modifier = Modifier.size(26.dp),
            )
        }
        Box(
            modifier = Modifier.size(48.dp).clickable(onClick = onNext),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SimpIcons.SkipNext,
                contentDescription = "Next",
                tint = YassoundPalette.TextPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * The tab bar: one glass bar, the selected tab under a soft orange thumb that slides with a spring
 * and hugs the icon and its label rather than the whole cell.
 */
@Composable
fun YassoundBottomBar(navController: NavController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val selectedIndex =
        yassoundTabs.indexOfFirst { tab ->
            currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
        }.coerceAtLeast(0)

    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(56.dp)
                .yassoundGlass(YassoundShape.BarRadius),
    ) {
        val cellWidth = maxWidth / yassoundTabs.size
        val thumbWidth = cellWidth * 0.78f
        val thumbOffset by animateDpAsState(
            targetValue = cellWidth * selectedIndex + (cellWidth - thumbWidth) / 2,
            animationSpec = spring(dampingRatio = 0.86f, stiffness = 320f),
            label = "yassound-tab-thumb",
        )
        Box(
            modifier =
                Modifier
                    .offset(x = thumbOffset)
                    .width(thumbWidth)
                    .fillMaxHeight()
                    .padding(vertical = 6.dp)
                    .background(YassoundPalette.OrangeSoft, RoundedCornerShape(12.dp)),
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            yassoundTabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                Column(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                if (!selected) {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) YassoundPalette.Orange else YassoundPalette.TextSecondary,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        color = if (selected) YassoundPalette.Orange else YassoundPalette.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}
