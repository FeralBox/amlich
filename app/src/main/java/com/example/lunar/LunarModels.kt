package com.example.lunar

/**
 * Immutable Gregorian (solar) date representation compatible with API 24+
 * without requiring java.time core library desugaring.
 */
data class SolarDate(
    val day: Int,
    val month: Int,
    val year: Int,
) : Comparable<SolarDate> {
    override fun compareTo(other: SolarDate): Int {
        if (year != other.year) return year - other.year
        if (month != other.month) return month - other.month
        return day - other.day
    }

    fun toJd(): Int = VietnameseLunarCalendar.jdFromDate(day, month, year)

    fun plusDays(days: Int): SolarDate = VietnameseLunarCalendar.jdToDate(toJd() + days)

    fun daysUntil(other: SolarDate): Int = other.toJd() - toJd()

    fun dayOfWeekIndex(): Int = VietnameseLunarCalendar.dayOfWeekFromJd(toJd()) // 0=CN, 1=T2..6=T7

    fun formatShort(): String = "%02d/%02d/%04d".format(day, month, year)
}

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean,
) {
    fun monthName(short: Boolean = false): String {
        val base = when (month) {
            1 -> if (short) "Giêng" else "tháng Giêng"
            12 -> if (short) "Chạp" else "tháng Chạp"
            else -> if (short) "$month" else "tháng $month"
        }
        return if (isLeapMonth) "$base nhuận" else base
    }

    fun formatShort(): String {
        val suffix = if (isLeapMonth) " N" else ""
        return "$day/$month$suffix"
    }

    fun formatCellLabel(): String {
        val suffix = if (isLeapMonth) "N" else ""
        return if (day == 1) "1/$month$suffix" else "$day"
    }
}

data class AuspiciousHour(
    val chiName: String,
    val timeRange: String,
)

enum class DayQuality {
    HOANG_DAO,
    HAC_DAO,
    NORMAL,
}

data class HolidayInfo(
    val name: String,
    val isLunar: Boolean,
    val isMajor: Boolean,
    val day: Int,
    val month: Int,
    val isCustom: Boolean = false,
    val customEventId: String? = null,
    val note: String = "",
)

data class UpcomingHoliday(
    val holiday: HolidayInfo,
    val solarDate: SolarDate,
    val lunarDate: LunarDate,
    val daysRemaining: Int,
)

data class LunarDayInfo(
    val solar: SolarDate,
    val lunar: LunarDate,
    val julianDay: Int,
    val dayOfWeekIndex: Int, // 0 = Chủ Nhật, 1 = Thứ Hai ... 6 = Thứ Bảy
    val weekdayName: String,
    val weekdayShort: String,
    val canChiYear: String,
    val canChiMonth: String,
    val canChiDay: String,
    val canChiHour: String,
    val zodiacAnimal: String,
    val solarTerm: String,
    val solarTermIsToday: Boolean,
    val dayQuality: DayQuality,
    val dayStarName: String,
    val auspiciousHours: List<AuspiciousHour>,
    val holidays: List<HolidayInfo>,
    val moonPhaseFraction: Float, // 0f = new moon, 0.5f = full moon, 1f = next new moon
    val moonPhaseName: String,
    val quote: String,
    val lunarMonthLength: Int,
)
