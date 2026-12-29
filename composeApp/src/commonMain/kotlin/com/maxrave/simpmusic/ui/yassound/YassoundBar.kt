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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import com.maxrave.simpmusic.ui.icon.Home
import com.maxrave.simpmusic.ui.icon.LibraryMusic
import com.maxrave.simpmusic.ui.icon.Movie
import com.maxrave.simpmusic.ui.icon.ReceiptLong
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.home.FunDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.HomeDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.ReligionDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination

private data class BarTab(
    val label: String,
    val icon: ImageVector,
    val route: Any,
)

/**
 * The four-tab Yassound bar: one floating capsule, the selected tab under a soft orange pill.
 * It replaces SimpMusic's folding bar on phones, and keeps the same destinations the rest of the
 * app already navigates to.
 */
@Composable
fun YassoundBottomBar(navController: NavController) {
    val tabs =
        listOf(
            BarTab("الرئيسية", SimpIcons.Home, HomeDestination),
            BarTab("الدين", SimpIcons.ReceiptLong, ReligionDestination),
            BarTab("الترفيه", SimpIcons.Movie, FunDestination),
            BarTab("مكتبتي", SimpIcons.LibraryMusic, LibraryDestination),
        )
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .padding(horizontal = 14.dp)
                .padding(top = 4.dp, bottom = 10.dp)
                .background(YassoundPalette.CardHigh, RoundedCornerShape(YassoundShape.BarRadius))
                .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { tab ->
            val selected =
                currentRoute?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .background(
                            if (selected) YassoundPalette.OrangeDim else Color.Transparent,
                            RoundedCornerShape(24.dp),
                        ).clickable {
                            if (!selected) {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }.padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = null,
                    tint = if (selected) YassoundPalette.Orange else YassoundPalette.TextSecondary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tab.label,
                    color = if (selected) YassoundPalette.Orange else YassoundPalette.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

/** The page the two new tabs open until their sections are built. */
@Composable
fun YassoundComingSoonScreen(
    title: String,
    body: String,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(YassoundPalette.Ground)
                .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            color = YassoundPalette.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = body,
            color = YassoundPalette.TextSecondary,
            fontSize = 14.sp,
        )
    }
}
