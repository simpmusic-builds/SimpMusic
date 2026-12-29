/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 */

package com.maxrave.simpmusic.ui.yassound

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.maxrave.simpmusic.ui.icon.Add
import com.maxrave.simpmusic.ui.icon.CalendarToday
import com.maxrave.simpmusic.ui.icon.CommentOutline
import com.maxrave.simpmusic.ui.icon.GraphicEq
import com.maxrave.simpmusic.ui.icon.Home
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.Movie
import com.maxrave.simpmusic.ui.icon.ReceiptLong
import com.maxrave.simpmusic.ui.icon.Search
import com.maxrave.simpmusic.ui.icon.Settings
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.TipsAndUpdates
import com.maxrave.simpmusic.ui.navigation.destination.home.ReligionDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.SettingsDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination
import com.maxrave.simpmusic.ui.navigation.destination.search.SearchDestination
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/** Where the prayer card's times come from until the app can read the device's own position. */
data class YassoundPlace(
    val name: String,
    val latitude: Double,
    val longitude: Double,
)

val CairoPlace = YassoundPlace("القاهرة", 30.0444, 31.2357)

private val CardShape = RoundedCornerShape(YassoundShape.CardRadius)
private val TileShape = RoundedCornerShape(YassoundShape.TileRadius)

@Composable
fun YassoundHomeScreen(
    navController: NavController,
    place: YassoundPlace = CairoPlace,
) {
    val zone = remember { TimeZone.currentSystemDefault() }
    var nowMillis by remember { mutableStateOf(Clock.System.now().toEpochMilliseconds()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = Clock.System.now().toEpochMilliseconds()
            delay(15_000L)
        }
    }

    val offsetSeconds = remember(nowMillis) { zone.offsetAt(Clock.System.now()).totalSeconds }
    val localMillis = nowMillis + offsetSeconds * 1000L
    val epochDay = localMillis / 86_400_000L
    val local = Clock.System.now().toLocalDateTime(zone)
    val nowMinutes = local.hour * 60 + local.minute

    val date = remember(epochDay) { YassoundCalendar.date(epochDay) }
    val today = remember(epochDay, place, offsetSeconds) {
        YassoundCalendar.prayerTimes(epochDay, place.latitude, place.longitude, offsetSeconds)
    }
    val yesterday = remember(epochDay, place, offsetSeconds) {
        YassoundCalendar.prayerTimes(epochDay - 1, place.latitude, place.longitude, offsetSeconds)
    }
    val tomorrow = remember(epochDay, place, offsetSeconds) {
        YassoundCalendar.prayerTimes(epochDay + 1, place.latitude, place.longitude, offsetSeconds)
    }

    // The five named prayers only; sunrise is not one of them.
    val named = today.filter { it.key != "sunrise" }
    val nextIndex = named.indexOfFirst { it.minutes > nowMinutes }
    val nextPrayer = if (nextIndex >= 0) named[nextIndex] else named.first()
    val nextAt =
        if (nextIndex >= 0) {
            nextPrayer.minutes
        } else {
            named.first().minutes + 1440
        }
    val previousAt =
        when {
            nextIndex > 0 -> named[nextIndex - 1].minutes
            nextIndex == 0 -> yesterday.first { it.key == "isha" }.minutes - 1440
            else -> named.last().minutes
        }
    val span = (nextAt - previousAt).coerceAtLeast(1)
    val elapsed = (nowMinutes - previousAt).coerceIn(0, span)
    val progress = elapsed.toFloat() / span.toFloat()
    val remaining = (nextAt - nowMinutes).coerceAtLeast(0)
    val tomorrowHint = if (nextIndex < 0) "غداً · " else ""

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(YassoundPalette.Ground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(14.dp))
        YassoundHeader(
            onSearch = { navController.navigate(SearchDestination) },
            onSettings = { navController.navigate(SettingsDestination) },
            onAdd = { navController.navigate(LibraryDestination) },
        )
        Spacer(Modifier.height(14.dp))
        PrayerCard(
            date = date,
            prayers = named,
            activeKey = nextPrayer.key,
            remainingMinutes = remaining,
            progress = progress,
            nextLabel = tomorrowHint + nextPrayer.label,
            nextClock = YassoundCalendar.clock(nextAt),
            place = place.name,
        )
        Spacer(Modifier.height(12.dp))
        RoutineStrip()
        Spacer(Modifier.height(16.dp))
        TileGrid(
            hijri = YassoundCalendar.hijriLabel(date),
            onTile = { key ->
                when (key) {
                    "today" -> navController.navigate(SettingsDestination)
                    "youtube" -> navController.navigate(SearchDestination)
                    "radio" -> navController.navigate(SearchDestination)
                    else -> navController.navigate(ReligionDestination)
                }
            },
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun YassoundHeader(
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onAdd: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(YassoundPalette.Card, RoundedCornerShape(24.dp))
                .border(1.dp, YassoundPalette.Stroke, RoundedCornerShape(24.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Yass",
            color = YassoundPalette.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
        )
        Text(
            text = "ound",
            color = YassoundPalette.Orange,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
        )
        Spacer(Modifier.weight(1f))
        HeaderButton(SimpIcons.Search, onSearch)
        Spacer(Modifier.width(8.dp))
        HeaderButton(SimpIcons.Settings, onSettings)
        Spacer(Modifier.width(8.dp))
        HeaderButton(SimpIcons.Add, onAdd, tint = YassoundPalette.Orange)
    }
}

@Composable
private fun HeaderButton(
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color = YassoundPalette.TextPrimary,
) {
    Box(
        modifier =
            Modifier
                .size(YassoundShape.ButtonSize)
                .background(YassoundPalette.Chip, CircleShape)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun PrayerCard(
    date: YassoundDate,
    prayers: List<YassoundPrayer>,
    activeKey: String,
    remainingMinutes: Int,
    progress: Float,
    nextLabel: String,
    nextClock: String,
    place: String,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(YassoundPalette.Card, CardShape)
                .border(1.dp, YassoundPalette.Stroke, CardShape)
                .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                CountdownRing(progress = progress, diameter = 104.dp, stroke = 7.dp)
                Text(
                    text = YassoundCalendar.countdown(remainingMinutes),
                    color = YassoundPalette.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(
                    text = YassoundCalendar.weekdays[date.weekdayIndex],
                    color = YassoundPalette.TextPrimary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.End,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = YassoundCalendar.hijriLabel(date),
                    color = YassoundPalette.TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.End,
                )
                Text(
                    text = YassoundCalendar.gregorianLabel(date),
                    color = YassoundPalette.TextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.End,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = nextLabel + " · " + nextClock,
                    color = YassoundPalette.Orange,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(modifier = Modifier.fillMaxWidth()) {
                prayers.forEach { prayer ->
                    val active = prayer.key == activeKey
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = prayer.label,
                            color = if (active) YassoundPalette.Orange else YassoundPalette.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = YassoundCalendar.clock(prayer.minutes),
                            color = if (active) YassoundPalette.Orange else YassoundPalette.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "مواقيت $place",
            color = YassoundPalette.TextTertiary,
            fontSize = 11.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CountdownRing(
    progress: Float,
    diameter: androidx.compose.ui.unit.Dp,
    stroke: androidx.compose.ui.unit.Dp,
) {
    Canvas(Modifier.size(diameter)) {
        val width = stroke.toPx()
        val inset = width / 2f
        val arcSize = Size(size.width - width, size.height - width)
        drawArc(
            color = YassoundPalette.Track,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = width, cap = StrokeCap.Round),
        )
        drawArc(
            color = YassoundPalette.Orange,
            startAngle = -90f,
            sweepAngle = (progress.coerceIn(0f, 1f) * 360f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = width, cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun RoutineStrip() {
    val items =
        listOf(
            Triple("مذاكرة", 0f, "study"),
            Triple("شغل", 0f, "work"),
            Triple("ورد", 0f, "wird"),
        )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(YassoundPalette.Card, RoundedCornerShape(20.dp))
                    .border(1.dp, YassoundPalette.Stroke, RoundedCornerShape(20.dp))
                    .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { (label, value, _) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CountdownRing(progress = value, diameter = 38.dp, stroke = 3.dp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = label,
                        color = YassoundPalette.TextPrimary,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

private data class YassoundTile(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
)

@Composable
private fun TileGrid(
    hijri: String,
    onTile: (String) -> Unit,
) {
    val rows =
        listOf(
            listOf(
                YassoundTile("today", "اليوم", hijri, SimpIcons.CalendarToday),
                YassoundTile("radio", "الراديو", "قريباً", SimpIcons.GraphicEq),
            ),
            listOf(
                YassoundTile("mushaf", "المصحف", "قريباً", SimpIcons.ReceiptLong),
                YassoundTile("athkar", "الأذكار", "قريباً", SimpIcons.TipsAndUpdates),
            ),
            listOf(
                YassoundTile("hadith", "الحديث", "قريباً", SimpIcons.CommentOutline),
                YassoundTile("youtube", "يوتيوب", "بحث", SimpIcons.Movie),
            ),
        )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { tile ->
                        Tile(tile = tile, modifier = Modifier.weight(1f), onClick = { onTile(tile.key) })
                    }
                }
            }
        }
    }
}

@Composable
private fun Tile(
    tile: YassoundTile,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            modifier
                .height(148.dp)
                .background(YassoundPalette.Card, TileShape)
                .border(1.dp, YassoundPalette.Stroke, TileShape)
                .clickable(onClick = onClick)
                .padding(14.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = tile.icon,
            contentDescription = null,
            tint = YassoundPalette.Orange,
            modifier = Modifier.size(26.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = tile.title,
            color = YassoundPalette.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = tile.subtitle,
            color = YassoundPalette.TextSecondary,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
