/*
 * Yassound - a personal build on SimpMusic (https://github.com/maxrave-dev/SimpMusic).
 * Based on SimpMusic by maxrave-dev, licensed under GPL v3 with its section 7 terms.
 */

package com.maxrave.simpmusic.ui.yassound

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/** One prayer of the day, [minutes] counted from local midnight. */
data class YassoundPrayer(
    val key: String,
    val label: String,
    val minutes: Int,
)

/** The date the home card shows: Gregorian plus the Hijri day. */
data class YassoundDate(
    val gregorianDay: Int,
    val gregorianMonth: Int,
    val gregorianYear: Int,
    val hijriDay: Int,
    val hijriMonth: Int,
    val hijriYear: Int,
    val weekdayIndex: Int,
)

/**
 * Calendar arithmetic and prayer times, done in plain Kotlin so every platform computes the same
 * numbers. The Hijri conversion is the tabular (Kuwaiti) algorithm: it can differ from the local
 * sighting by a day, which the card's month name alone cannot hide.
 */
object YassoundCalendar {
    private const val DEG = PI / 180.0

    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    val hijriMonths =
        listOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
            "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة",
        )

    val gregorianMonths =
        listOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر",
        )

    val weekdays = listOf("الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")

    fun toArabicDigits(text: String): String =
        buildString {
            for (c in text) append(if (c in '0'..'9') arabicDigits[c - '0'] else c)
        }

    private fun pad(value: Int): String = if (value < 10) "0$value" else value.toString()

    /** "١١:٠٧" from minutes since midnight. */
    fun clock(minutes: Int): String {
        val total = ((minutes % 1440) + 1440) % 1440
        return toArabicDigits(pad(total / 60) + ":" + pad(total % 60))
    }

    /** "٢:١٦" for a countdown of [minutes], hours dropped under an hour. */
    fun countdown(minutes: Int): String {
        val safe = if (minutes < 0) 0 else minutes
        return if (safe < 60) toArabicDigits(pad(safe)) else toArabicDigits((safe / 60).toString() + ":" + pad(safe % 60))
    }

    /** Howard Hinnant's civil_from_days: epoch day to Gregorian year, month, day. */
    fun civil(epochDay: Long): Triple<Int, Int, Int> {
        val z = epochDay + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val y = yoe + era * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = if (mp < 10) mp + 3 else mp - 9
        return Triple((if (m <= 2) y + 1 else y).toInt(), m.toInt(), d.toInt())
    }

    /** Weekday index with Monday at 0, to match [weekdays]. */
    fun weekday(epochDay: Long): Int {
        // 1970-01-01 was a Thursday: Monday-based index 3.
        val shifted = epochDay + 3
        val mod = ((shifted % 7) + 7) % 7
        return mod.toInt()
    }

    /** Tabular Islamic calendar from an epoch day. */
    fun hijri(epochDay: Long): Triple<Int, Int, Int> {
        val jd = epochDay + 2440588L
        val l = jd - 1948440L + 10632L
        val n = (l - 1) / 10631L
        var rem = l - 10631L * n + 354L
        val j =
            ((10985 - rem) / 5316L) * ((50L * rem) / 17719L) +
                (rem / 5670L) * ((43L * rem) / 15238L)
        rem =
            rem -
            ((30L - j) / 15L) * ((17719L * j) / 50L) -
            (j / 16L) * ((15238L * j) / 43L) + 29L
        val month = (24L * rem) / 709L
        val day = rem - (709L * month) / 24L
        val year = 30L * n + j - 30L
        return Triple(year.toInt(), month.toInt(), day.toInt())
    }

    fun date(epochDay: Long): YassoundDate {
        val (gy, gm, gd) = civil(epochDay)
        val (hy, hm, hd) = hijri(epochDay)
        return YassoundDate(gd, gm, gy, hd, hm, hy, weekday(epochDay))
    }

    /** "٢٩ ديسمبر ٢٠٢٦" */
    fun gregorianLabel(date: YassoundDate): String =
        toArabicDigits("${date.gregorianDay} ${gregorianMonths[date.gregorianMonth - 1]} ${date.gregorianYear}")

    /** "٢٠ رجب ١٤٤٨" */
    fun hijriLabel(date: YassoundDate): String =
        toArabicDigits("${date.hijriDay} ${hijriMonths[date.hijriMonth - 1]} ${date.hijriYear}")

    private fun fixAngle(angle: Double): Double {
        var a = angle - 360.0 * floor(angle / 360.0)
        if (a < 0) a += 360.0
        return a
    }

    private fun fixHour(hour: Double): Double {
        var h = hour - 24.0 * floor(hour / 24.0)
        if (h < 0) h += 24.0
        return h
    }

    /**
     * Sun declination and the equation of time, in the usual low-precision form (about a minute of
     * accuracy, which is what a prayer clock needs).
     */
    private fun sunPosition(julianDay: Double): Pair<Double, Double> {
        val d = julianDay - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(g * DEG) + 0.020 * sin(2 * g * DEG))
        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(atan2(cos(e * DEG) * sin(l * DEG), cos(l * DEG)) / DEG / 15.0)
        val declination = asin(sin(e * DEG) * sin(l * DEG)) / DEG
        val equation = q / 15.0 - ra
        return declination to equation
    }

    private fun hourAngle(altitude: Double, latitude: Double, declination: Double): Double {
        val cosH =
            (sin(altitude * DEG) - sin(latitude * DEG) * sin(declination * DEG)) /
                (cos(latitude * DEG) * cos(declination * DEG))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return acos(clamped) / DEG / 15.0
    }

    /**
     * The five prayers for [epochDay] at [latitude]/[longitude], in local minutes.
     * Angles are the Egyptian General Authority of Survey's (19.5 and 17.5), Asr by one shadow.
     */
    fun prayerTimes(
        epochDay: Long,
        latitude: Double,
        longitude: Double,
        timezoneSeconds: Int,
    ): List<YassoundPrayer> {
        val julianDay = epochDay.toDouble() + 2440588.0 - 0.5
        val (declination, equation) = sunPosition(julianDay)
        val tzHours = timezoneSeconds / 3600.0
        val noon = 12.0 + tzHours - longitude / 15.0 - equation

        val fajrAngle = hourAngle(-19.5, latitude, declination)
        val riseAngle = hourAngle(-0.833, latitude, declination)
        val ishaAngle = hourAngle(-17.5, latitude, declination)
        val asrAltitude = atan(1.0 / (1.0 + tan(abs(latitude - declination) * DEG))) / DEG
        val asrAngle = hourAngle(asrAltitude, latitude, declination)

        fun minutes(hours: Double): Int = (hours * 60.0).roundToInt()

        return listOf(
            YassoundPrayer("fajr", "الفجر", minutes(noon - fajrAngle)),
            YassoundPrayer("sunrise", "الشروق", minutes(noon - riseAngle)),
            YassoundPrayer("dhuhr", "الظهر", minutes(noon)),
            YassoundPrayer("asr", "العصر", minutes(noon + asrAngle)),
            YassoundPrayer("maghrib", "المغرب", minutes(noon + riseAngle)),
            YassoundPrayer("isha", "العشاء", minutes(noon + ishaAngle)),
        )
    }
}
