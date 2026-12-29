/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 */

package com.maxrave.simpmusic.ui.yassound

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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

private val yassoundFilters = listOf("Songs", "Albums", "Artists", "Playlists")

/**
 * The opening screen: what is actually in the YouTube Music feed, sorted into songs, albums,
 * artists and playlists, with the two most recent covers on top. Nothing here is drawn unless the
 * feed returned it.
 */
@Composable
fun YassoundMusicScreen(
    navController: NavController,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: HomeViewModel = koinViewModel(),
) {
    val home by viewModel.homeItemList.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        if (home.isEmpty()) viewModel.getHomeItemList()
    }

    val sections = remember(home) { home.filter { item -> item.contents.any { it != null } } }
    val all = remember(sections) { sections.flatMap { item -> item.contents.filterNotNull() } }
    val songs = remember(all) { all.filter { it.videoId != null }.distinctBy { it.videoId } }
    val albums = remember(all) { all.filter { it.browseId?.startsWith("MPRE") == true }.distinctBy { it.browseId } }
    val artists = remember(all) { all.filter { it.browseId?.startsWith("UC") == true }.distinctBy { it.browseId } }
    val playlists =
        remember(all) {
            all.filter { it.playlistId != null || it.browseId?.startsWith("VL") == true }
                .distinctBy { it.playlistId ?: it.browseId }
        }
    val recent = remember(sections) { sections.firstOrNull()?.contents?.filterNotNull()?.take(2).orEmpty() }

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
                        start = 20.dp,
                        end = 20.dp,
                        top = 12.dp,
                        bottom = contentPadding.calculateBottomPadding() + 16.dp,
                    ),
            ) {
                item {
                    Text(
                        text = "Music",
                        color = YassoundPalette.TextPrimary,
                        fontSize = YassoundType.PageTitle.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                    )
                    Text(
                        text =
                            "${songs.size} songs · ${artists.size} artists · ${albums.size} albums",
                        color = YassoundPalette.TextSecondary,
                        fontSize = YassoundType.Meta.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Spacer(Modifier.height(18.dp))
                    YassoundFilterRow(
                        filters = yassoundFilters,
                        selected = filter,
                        onSelect = { filter = it },
                    )
                    Spacer(Modifier.height(20.dp))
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
                                    text = "The feed came back empty.",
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
                    when (filter) {
                        0 -> {
                            if (recent.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Recently played",
                                        color = YassoundPalette.TextPrimary,
                                        fontSize = YassoundType.SectionTitle.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.4).sp,
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        recent.forEach { content ->
                                            RecentCover(
                                                content = content,
                                                modifier = Modifier.weight(1f),
                                                onClick = { play(viewModel, content) },
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(22.dp))
                                }
                            }
                            items(songs.take(40)) { content ->
                                SongRow(content = content, onClick = { play(viewModel, content) })
                            }
                        }
                        1 -> {
                            items(albums.chunked(2)) { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    row.forEach { album ->
                                        AlbumTile(
                                            content = album,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                album.browseId?.let { navController.navigate(AlbumDestination(it)) }
                                            },
                                        )
                                    }
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        2 -> {
                            items(artists) { artist ->
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                artist.browseId?.let { navController.navigate(ArtistDestination(it)) }
                                            }
                                            .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(24.dp))
                                                .background(YassoundPalette.Cover),
                                    ) {
                                        AsyncImage(
                                            model = artist.thumbnails.lastOrNull()?.url,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Text(
                                        text = artist.title,
                                        color = YassoundPalette.TextPrimary,
                                        fontSize = YassoundType.RowTitle.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        else -> {
                            items(playlists) { playlist ->
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                playlist.playlistId?.let {
                                                    navController.navigate(PlaylistDestination(it))
                                                }
                                            }
                                            .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(YassoundShape.CoverRadius))
                                                .background(YassoundPalette.Cover),
                                    ) {
                                        AsyncImage(
                                            model = playlist.thumbnails.lastOrNull()?.url,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = playlist.title,
                                            color = YassoundPalette.TextPrimary,
                                            fontSize = YassoundType.RowTitle.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Playlist",
                                            color = YassoundPalette.TextSecondary,
                                            fontSize = 10.5f.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun play(
    viewModel: HomeViewModel,
    content: Content,
) {
    content.playEndpoint?.let { viewModel.playFromEndpoint(it, content.title) }
}

/** The filter row: the selected chip sits under one thumb that slides and settles on a spring. */
@Composable
private fun YassoundFilterRow(
    filters: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val density = LocalDensity.current
    val bounds = remember { mutableStateMapOf<Int, Pair<Dp, Dp>>() }
    val thumbX by animateDpAsState(
        targetValue = bounds[selected]?.first ?: 0.dp,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 320f),
        label = "yassound-chip-x",
    )
    val thumbW by animateDpAsState(
        targetValue = bounds[selected]?.second ?: 0.dp,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 320f),
        label = "yassound-chip-w",
    )
    Box {
        Box(
            modifier =
                Modifier
                    .offset(x = thumbX, y = 6.dp)
                    .width(thumbW)
                    .height(32.dp)
                    .background(YassoundPalette.OrangeSoft, RoundedCornerShape(16.dp)),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filters.forEachIndexed { index, label ->
                val isSelected = index == selected
                Box(
                    modifier =
                        Modifier
                            .onGloballyPositioned { coords ->
                                with(density) {
                                    bounds.put(index, coords.positionInParent().x.toDp() to coords.size.width.toDp())
                                }
                            }.height(38.dp)
                            .padding(top = 6.dp)
                            .background(
                                if (isSelected) androidx.compose.ui.graphics.Color.Transparent else YassoundPalette.Chip,
                                RoundedCornerShape(16.dp),
                            ).clickable { onSelect(index) }
                            .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) YassoundPalette.Orange else YassoundPalette.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentCover(
    content: Content,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(YassoundPalette.Cover),
        ) {
            AsyncImage(
                model = content.thumbnails.lastOrNull()?.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = content.title,
            color = YassoundPalette.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = content.artists?.joinToString(", ") { it.name }.orEmpty(),
            color = YassoundPalette.TextSecondary,
            fontSize = 10.5f.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AlbumTile(
    content: Content,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(YassoundPalette.Cover),
        ) {
            AsyncImage(
                model = content.thumbnails.lastOrNull()?.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = content.title,
            color = YassoundPalette.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = content.artists?.joinToString(", ") { it.name }.orEmpty(),
            color = YassoundPalette.TextSecondary,
            fontSize = 10.5f.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SongRow(
    content: Content,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(YassoundShape.CoverRadius))
                    .background(YassoundPalette.Cover),
        ) {
            AsyncImage(
                model = content.thumbnails.lastOrNull()?.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = content.title,
                color = YassoundPalette.TextPrimary,
                fontSize = YassoundType.RowTitle.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = content.artists?.joinToString(", ") { it.name }.orEmpty(),
                color = YassoundPalette.TextSecondary,
                fontSize = 10.5f.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        content.durationSeconds?.let { seconds ->
            Spacer(Modifier.width(10.dp))
            Text(
                text = yassoundClock(seconds),
                color = YassoundPalette.TextTertiary,
                fontSize = 10.5f.sp,
            )
        }
    }
}
