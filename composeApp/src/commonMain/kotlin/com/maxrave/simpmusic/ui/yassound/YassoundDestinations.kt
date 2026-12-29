/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 */

package com.maxrave.simpmusic.ui.yassound

import kotlinx.serialization.Serializable

/** The two tabs Yassound adds beside the app's Music and Library pages. */
@Serializable
data object PodcastsDestination

@Serializable
data object YouTubeDestination

/** "12:34" for a length in milliseconds. */
fun yassoundClock(milliseconds: Long): String {
    if (milliseconds <= 0L) return "0:00"
    val totalSeconds = milliseconds / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "$hours:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}

/** "3:52" for a track length given in seconds. */
fun yassoundClock(seconds: Int): String = yassoundClock(seconds.toLong() * 1000L)
