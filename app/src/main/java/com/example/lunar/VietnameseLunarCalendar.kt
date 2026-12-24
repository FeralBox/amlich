package com.example.lunar

import java.util.Calendar
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Vietnamese Lunar Calendar calculation engine based on Ho Ngoc Duc's
 * astronomical algorithm (UTC+7 Vietnam Standard Time).
 */
object VietnameseLunarCalendar {

    const val VIETNAM_TIME_ZONE = 7.0

    val CAN = arrayOf(
        "Giáp", "Ất", "Bính", "Đinh", "Mậu",
        "Kỷ", "Canh", "Tân", "Nhâm", "Quý"
    )

    val CHI = arrayOf(
        "Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ",
        "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"
    )

    val ZODIAC_ANIMALS = arrayOf(
        "Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn",
        "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Lợn"
    )

    val WEEKDAYS_FULL = arrayOf(
        "Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư",
        "Thứ Năm", "Thứ Sáu", "Thứ Bảy"
    )

    val WEEKDAYS_SHORT = arrayOf(
        "CN", "T2", "T3", "T4", "T5", "T6", "T7"
    )

    val SOLAR_TERMS = arrayOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ",
        "Tiểu mãn", "Mang chủng", "Hạ chí", "Tiểu thử",
        "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông",
        "Tiểu tuyết", "Đại tuyết", "Đông chí", "Tiểu hàn",
        "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập"
    )

    private val HOUR_RANGES = arrayOf(
        "23–01h", "01–03h", "03–05h", "05–07h",
        "07–09h", "09–11h", "11–13h", "13–15h",
        "15–17h", "17–19h", "19–21h", "21–23h"
    )

    // 12 stars of Hoàng Đạo / Hắc Đạo
    private val DAY_STARS = arrayOf(
        "Thanh Long", "Minh Đường", "Thiên Hình", "Chu Tước",
        "Kim Quỹ", "Thiên Đức", "Bạch Hổ", "Ngọc Đường",
        "Thiên Lao", "Huyền Vũ", "Tư Mệnh", "Câu Trận"
    )

    private val HOANG_DAO_STAR_INDICES = setOf(0, 1, 4, 5, 7, 10)

    // Starting Chi index for Thanh Long (index 0) by lunar month (1..12)
    private val MONTH_START_CHI = intArrayOf(
        0, 0, 2, 4, 6, 8, 10, 0, 2, 4, 6, 8, 10
    )

    private val AUSPICIOUS_HOUR_INDICES = arrayOf(
        intArrayOf(0, 1, 3, 6, 8, 9),    // Tý, Ngọ
        intArrayOf(2, 3, 5, 8, 10, 11),  // Sửu, Mùi
        intArrayOf(0, 1, 4, 5, 7, 10),   // Dần, Thân
        intArrayOf(0, 2, 3, 6, 7, 9),    // Mão, Dậu
        intArrayOf(2, 4, 5, 8, 9, 11),   // Thìn, Tuất
        intArrayOf(1, 4, 6, 7, 10, 11)   // Tỵ, Hợi
    )

    private val DAILY_QUOTES = arrayOf(
        "Bình yên bắt đầu từ những điều giản dị nhất.",
        "Chậm lại một nhịp để thấy ngày hôm nay thật đẹp.",
        "Tâm tĩnh lặng, vạn sự tự an nhiên.",
        "Mỗi ngày mới là một trang giấy trắng đáng trân trọng.",
        "Sống trọn vẹn ở hiện tại là món quà quý giá nhất.",
        "Ánh trăng khuyết rồi lại tròn, lòng người rồi sẽ nhẹ.",
        "Gieo một nụ cười, gặt cả ngày an vui.",
        "Đủ đầy không nằm ở nhiều, mà nằm ở biết đủ.",
        "Hôm nay là ngày tốt nhất để bắt đầu điều bạn thích.",
        "Giữ lòng trong sáng như trăng rằm tháng Tám.",
        "Vạn dặm bình an khởi nguồn từ một bước chân vững.",
        "Chút nắng sớm, chén trà ấm, ngày trôi thật nhẹ.",
        "Kiên nhẫn với chính mình như trăng kiên nhẫn qua từng mùa.",
        "Đơn giản là đỉnh cao của sự tinh tế.",
        "Hãy dành cho hôm nay sự dịu dàng bạn vẫn hằng mong."
    )

    fun today(): SolarDate {
        val cal = Calendar.getInstance()
        return SolarDate(
            day = cal.get(Calendar.DAY_OF_MONTH),
            month = cal.get(Calendar.MONTH) + 1,
            year = cal.get(Calendar.YEAR),
        )
    }

    fun currentHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    /**
     * Compute Julian Day Number from Gregorian date (dd/mm/yy).
     */
    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    /**
     * Convert Julian Day Number back to Gregorian date.
     */
    fun jdToDate(jd: Int): SolarDate {
        val a: Int
        val b: Int
        val c: Int
        if (jd > 2299160) {
            a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + m / 10
        return SolarDate(day, month, year)
    }

    /**
     * Returns 0 for Sunday (Chủ Nhật), 1 for Monday (Thứ Hai), ..., 6 for Saturday (Thứ Bảy).
     */
    fun dayOfWeekFromJd(jd: Int): Int = ((jd + 1) % 7 + 7) % 7

    fun daysInSolarMonth(month: Int, year: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
            else -> 30
        }
    }

    /**
     * Compute the time of the k-th new moon after the new moon of 1/1/1900 13:52 UCT.
     * Returns Julian day number at given time zone.
     */
    fun getNewMoonDay(k: Int, timeZone: Double = VIETNAM_TIME_ZONE): Int {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)

        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3

        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 = c1 - 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 = c1 + 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 = c1 - 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 = c1 - 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 = c1 + 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))

        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        val jdNew = jd1 + c1 - deltaT
        return floor(jdNew + 0.5 + timeZone / 24.0).toInt()
    }

    /**
     * Returns raw sun longitude in degrees [0, 360) for given Julian Day (UT-adjusted).
     */
    private fun getSunLongitudeDegrees(jdn: Double, timeZone: Double = VIETNAM_TIME_ZONE): Double {
        val t = (jdn - 2451545.5 - timeZone / 24.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = l0 + dl
        l -= 360.0 * floor(l / 360.0)
        return l
    }

    /**
     * Returns major solar longitude sector 0..11 (each 30 degrees).
     */
    fun getSunLongitude(dayNumber: Int, timeZone: Double = VIETNAM_TIME_ZONE): Int {
        return floor(getSunLongitudeDegrees(dayNumber.toDouble(), timeZone) / 30.0).toInt()
    }

    /**
     * Returns the solar term index 0..23 and whether it starts on this Julian day.
     */
    fun getSolarTerm(jd: Int, timeZone: Double = VIETNAM_TIME_ZONE): Pair<String, Boolean> {
        val todayLon = getSunLongitudeDegrees(jd + 0.5, timeZone)
        val prevLon = getSunLongitudeDegrees(jd - 0.5, timeZone)
        val todayIdx = (floor(todayLon / 15.0).toInt() % 24 + 24) % 24
        val prevIdx = (floor(prevLon / 15.0).toInt() % 24 + 24) % 24
        return SOLAR_TERMS[todayIdx] to (todayIdx != prevIdx)
    }

    /**
     * Find the day that starts the lunar month 11 of the given solar year.
     */
    fun getLunarMonth11(yy: Int, timeZone: Double = VIETNAM_TIME_ZONE): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitude(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    /**
     * Find the index of the leap month after the month starting on the day a11.
     */
    fun getLeapMonthOffset(a11: Int, timeZone: Double = VIETNAM_TIME_ZONE): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last = 0
        var i = 1
        var arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }

    /**
     * Convert solar date (dd/mm/yy) to Vietnamese lunar date.
     */
    fun convertSolar2Lunar(
        dd: Int,
        mm: Int,
        yy: Int,
        timeZone: Double = VIETNAM_TIME_ZONE,
    ): LunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1, timeZone)
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, timeZone)
        }
        var a11 = getLunarMonth11(yy, timeZone)
        var b11 = a11
        val lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1, timeZone)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1, timeZone)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) {
            lunarMonth -= 12
        }
        var finalYear = lunarYear
        if (lunarMonth >= 11 && diff < 4) {
            finalYear -= 1
        }
        return LunarDate(lunarDay, lunarMonth, finalYear, lunarLeap)
    }

    fun convertSolar2Lunar(solar: SolarDate): LunarDate =
        convertSolar2Lunar(solar.day, solar.month, solar.year)

    /**
     * Convert Vietnamese lunar date to solar date. Returns null if the date does not exist.
     */
    fun convertLunar2Solar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        lunarLeap: Boolean,
        timeZone: Double = VIETNAM_TIME_ZONE,
    ): SolarDate? {
        if (lunarDay < 1 || lunarDay > 30 || lunarMonth < 1 || lunarMonth > 12) return null
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, timeZone)
            b11 = getLunarMonth11(lunarYear, timeZone)
        } else {
            a11 = getLunarMonth11(lunarYear, timeZone)
            b11 = getLunarMonth11(lunarYear + 1, timeZone)
        }
        var off = lunarMonth - 11
        if (off < 0) {
            off += 12
        }
        if (b11 - a11 > 365) {
            val leapOff = getLeapMonthOffset(a11, timeZone)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) {
                leapMonth += 12
            }
            if (lunarLeap && lunarMonth != leapMonth) {
                return null
            } else if (lunarLeap || off >= leapOff) {
                off += 1
            }
        } else if (lunarLeap) {
            return null
        }
        val k = floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        val monthStart = getNewMoonDay(k + off, timeZone)
        val solar = jdToDate(monthStart + lunarDay - 1)
        // Verify round-trip so day 30 in a 29-day month is rejected cleanly.
        val check = convertSolar2Lunar(solar.day, solar.month, solar.year, timeZone)
        return if (
            check.day == lunarDay &&
            check.month == lunarMonth &&
            check.year == lunarYear &&
            check.isLeapMonth == lunarLeap
        ) {
            solar
        } else {
            null
        }
    }

    /**
     * Returns the leap month number (1..12) of a lunar year, or null if none.
     */
    fun getLeapMonthOfYear(lunarYear: Int, timeZone: Double = VIETNAM_TIME_ZONE): Int? {
        for (m in 1..12) {
            if (convertLunar2Solar(1, m, lunarYear, true, timeZone) != null) {
                return m
            }
        }
        return null
    }

    /**
     * Returns length (29 or 30) of the specified lunar month.
     */
    fun getLunarMonthLength(
        lunarMonth: Int,
        lunarYear: Int,
        isLeap: Boolean,
    ): Int {
        return if (convertLunar2Solar(30, lunarMonth, lunarYear, isLeap) != null) 30 else 29
    }

    fun getCanChiYear(lunarYear: Int): String {
        val canIdx = ((lunarYear + 6) % 10 + 10) % 10
        val chiIdx = ((lunarYear + 8) % 12 + 12) % 12
        return "${CAN[canIdx]} ${CHI[chiIdx]}"
    }

    fun getZodiacAnimal(lunarYear: Int): String {
        val chiIdx = ((lunarYear + 8) % 12 + 12) % 12
        return ZODIAC_ANIMALS[chiIdx]
    }

    fun getCanChiMonth(lunarMonth: Int, lunarYear: Int): String {
        val canIdx = ((lunarYear * 12 + lunarMonth + 3) % 10 + 10) % 10
        val chiIdx = ((lunarMonth + 1) % 12 + 12) % 12
        return "${CAN[canIdx]} ${CHI[chiIdx]}"
    }

    fun getCanChiDay(jd: Int): String {
        val canIdx = ((jd + 9) % 10 + 10) % 10
        val chiIdx = ((jd + 1) % 12 + 12) % 12
        return "${CAN[canIdx]} ${CHI[chiIdx]}"
    }

    fun getDayChiIndex(jd: Int): Int = ((jd + 1) % 12 + 12) % 12

    fun getCanChiHour(jd: Int, hourOfDay: Int): String {
        val dayCanIdx = ((jd + 9) % 10 + 10) % 10
        val chiIdx = ((hourOfDay + 1) / 2) % 12
        val startCan = (dayCanIdx % 5) * 2
        val hourCanIdx = (startCan + chiIdx) % 10
        return "${CAN[hourCanIdx]} ${CHI[chiIdx]}"
    }

    fun getAuspiciousHours(jd: Int): List<AuspiciousHour> {
        val dayChi = getDayChiIndex(jd) % 6
        return AUSPICIOUS_HOUR_INDICES[dayChi].map { idx ->
            AuspiciousHour(CHI[idx], HOUR_RANGES[idx])
        }
    }

    fun getDayQuality(lunarMonth: Int, jd: Int): Pair<DayQuality, String> {
        val dayChi = getDayChiIndex(jd)
        val startChi = MONTH_START_CHI[lunarMonth.coerceIn(1, 12)]
        val starIdx = ((dayChi - startChi) % 12 + 12) % 12
        val starName = DAY_STARS[starIdx]
        val quality = if (starIdx in HOANG_DAO_STAR_INDICES) {
            DayQuality.HOANG_DAO
        } else {
            DayQuality.HAC_DAO
        }
        return quality to starName
    }

    fun getMoonPhaseName(lunarDay: Int, monthLength: Int): String {
        return when {
            lunarDay == 1 -> "Trăng non"
            lunarDay in 2..6 -> "Trăng lưỡi liềm đầu tháng"
            lunarDay in 7..9 -> "Trăng thượng huyền"
            lunarDay in 10..13 -> "Trăng khuyết dần tròn"
            lunarDay in 14..16 -> if (lunarDay == 15) "Trăng tròn (Rằm)" else "Trăng tròn"
            lunarDay in 17..21 -> "Trăng khuyết cuối tháng"
            lunarDay in 22..24 -> "Trăng hạ huyền"
            lunarDay in 25..(monthLength - 1) -> "Trăng lưỡi liềm tàn"
            else -> "Trăng tối"
        }
    }

    fun getDayInfo(solar: SolarDate, hourOfDay: Int = currentHour()): LunarDayInfo {
        val jd = solar.toJd()
        val lunar = convertSolar2Lunar(solar)
        val dow = dayOfWeekFromJd(jd)
        val (solarTerm, isTermToday) = getSolarTerm(jd)
        val (quality, starName) = getDayQuality(lunar.month, jd)
        val monthLen = getLunarMonthLength(lunar.month, lunar.year, lunar.isLeapMonth)
        val phaseFraction = ((lunar.day - 1).toFloat() / monthLen.toFloat()).coerceIn(0f, 1f)
        val quote = DAILY_QUOTES[((jd % DAILY_QUOTES.size) + DAILY_QUOTES.size) % DAILY_QUOTES.size]
        val holidays = HolidayRepository.getHolidaysFor(solar, lunar)

        return LunarDayInfo(
            solar = solar,
            lunar = lunar,
            julianDay = jd,
            dayOfWeekIndex = dow,
            weekdayName = WEEKDAYS_FULL[dow],
            weekdayShort = WEEKDAYS_SHORT[dow],
            canChiYear = getCanChiYear(lunar.year),
            canChiMonth = getCanChiMonth(lunar.month, lunar.year),
            canChiDay = getCanChiDay(jd),
            canChiHour = getCanChiHour(jd, hourOfDay),
            zodiacAnimal = getZodiacAnimal(lunar.year),
            solarTerm = solarTerm,
            solarTermIsToday = isTermToday,
            dayQuality = quality,
            dayStarName = starName,
            auspiciousHours = getAuspiciousHours(jd),
            holidays = holidays,
            moonPhaseFraction = phaseFraction,
            moonPhaseName = getMoonPhaseName(lunar.day, monthLen),
            quote = quote,
            lunarMonthLength = monthLen,
        )
    }

    fun getMonthDays(year: Int, month: Int): List<LunarDayInfo> {
        val count = daysInSolarMonth(month, year)
        return (1..count).map { day -> getDayInfo(SolarDate(day, month, year), hourOfDay = 8) }
    }
}
