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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.maxrave.domain.data.model.home.Content
import com.maxrave.domain.data.model.home.HomeItem
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.search.SearchDestination
import com.maxrave.simpmusic.viewModel.HomeViewModel
import org.koin.compose.viewmodel.koinViewModel

/** The YouTube tab: the feed's videos, one row each, with their thumbnails and lengths. */
@Composable
fun YassoundYouTubeScreen(
    navController: NavController,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: HomeViewModel = koinViewModel(),
) {
    val home by viewModel.homeItemList.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (home.isEmpty()) viewModel.getHomeItemList()
    }

    val sections = remember(home) { home.filter { item -> item.contents.any { it != null } } }

    YassoundPage {
        Column(Modifier.fillMaxSize()) {
            YassoundTopBar(
                onSearch = { navController.navigate(SearchDestination) },
                onSettings = { navController.navigate(SettingsDestination) },
                onAdd = { navController.navigate(SearchDestination) },
                topInset = contentPadding.calculateTopPadding(),
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 14.dp,
                        bottom = contentPadding.calculateBottomPadding() + 16.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    Text(
                        text = "YouTube",
                        color = YassoundPalette.TextPrimary,
                        fontSize = YassoundType.PageTitle.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                    )
                }
                if (sections.isEmpty()) {
                    item {
                        if (loading) {
                            Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = YassoundPalette.Orange, strokeWidth = 2.dp)
                            }
                        } else {
                            Column {
                                Text(
                                    text = "Nothing came back from YouTube.",
                                    color = YassoundPalette.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Tap to load it again.",
                                    color = YassoundPalette.Orange,
                                    fontSize = 14.sp,
                                    modifier = Modifier.clickable { viewModel.getHomeItemList() },
                                )
                            }
                        }
                    }
                } else {
                    items(sections) { section ->
                        SectionBlock(
                            section = section,
                            navController = navController,
                            onPlayAll = { viewModel.playAll(section) },
                            onPlayContent = { content ->
                                content.playEndpoint?.let { viewModel.playFromEndpoint(it, content.title) }
                            },
                        )
                    }
                }
            }
        }
    }
}

/** The Podcasts tab: only the feed's podcast shelves, and an honest word when there are none. */
@Composable
fun YassoundPodcastScreen(
    navController: NavController,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: HomeViewModel = koinViewModel(),
) {
    val home by viewModel.homeItemList.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (home.isEmpty()) viewModel.getHomeItemList()
    }

    val sections = remember(home) { home.filter { item -> item.contents.any { it != null } && item.isPodcastish() } }

    YassoundPage {
        Column(Modifier.fillMaxSize()) {
            YassoundTopBar(
                onSearch = { navController.navigate(SearchDestination) },
                onSettings = { navController.navigate(SettingsDestination) },
                onAdd = { navController.navigate(SearchDestination) },
                topInset = contentPadding.calculateTopPadding(),
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 14.dp,
                        bottom = contentPadding.calculateBottomPadding() + 16.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    Text(
                        text = "Podcasts",
                        color = YassoundPalette.TextPrimary,
                        fontSize = YassoundType.PageTitle.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                    )
                }
                if (sections.isEmpty()) {
                    item {
                        if (loading) {
                            Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = YassoundPalette.Orange, strokeWidth = 2.dp)
                            }
                        } else {
                            Column {
                                Text(
                                    text = "No podcasts in the feed today.",
                                    color = YassoundPalette.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Search for one",
                                    color = YassoundPalette.Orange,
                                    fontSize = 14.sp,
                                    modifier = Modifier.clickable { navController.navigate(SearchDestination) },
                                )
                            }
                        }
                    }
                } else {
                    items(sections) { section ->
                        SectionBlock(
                            section = section,
                            navController = navController,
                            onPlayAll = { viewModel.playAll(section) },
                            onPlayContent = { content ->
                                content.playEndpoint?.let { viewModel.playFromEndpoint(it, content.title) }
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun HomeItem.isPodcastish(): Boolean =
    title.contains("podcast", ignoreCase = true) ||
        subtitle?.contains("podcast", ignoreCase = true) == true

@Composable
private fun SectionBlock(
    section: HomeItem,
    navController: NavController,
    onPlayAll: () -> Unit,
    onPlayContent: (Content) -> Unit,
) {
    val contents = section.contents.filterNotNull()
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = section.title,
                color = YassoundPalette.TextPrimary,
                fontSize = YassoundType.SectionTitle.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
            )
            Spacer(Modifier.weight(1f))
            if (contents.isNotEmpty()) {
                Text(
                    text = "Play all",
                    color = YassoundPalette.Orange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onPlayAll).padding(6.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            contents.take(8).forEach { content ->
                VideoRow(
                    content = content,
                    onClick = {
                        if (content.videoId != null) onPlayContent(content) else onPlayAll()
                    },
                )
            }
        }
    }
}

@Composable
private fun VideoRow(
    content: Content,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = content.title,
                color = YassoundPalette.TextPrimary,
                fontSize = YassoundType.RowTitle.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = content.artists?.joinToString(", ") { it.name }.orEmpty(),
                color = YassoundPalette.TextSecondary,
                fontSize = 11.5f.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!content.views.isNullOrBlank()) {
                Text(
                    text = content.views.orEmpty(),
                    color = YassoundPalette.TextTertiary,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier =
                Modifier
                    .size(width = 132.dp, height = 78.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(YassoundPalette.Cover),
        ) {
            AsyncImage(
                model = content.thumbnails.lastOrNull()?.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            content.durationSeconds?.let { seconds ->
                Text(
                    text = yassoundClock(seconds),
                    color = YassoundPalette.TextPrimary,
                    fontSize = 10.sp,
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .background(YassoundPalette.Ground.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        }
    }
}
