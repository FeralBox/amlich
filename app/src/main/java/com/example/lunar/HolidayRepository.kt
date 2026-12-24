package com.example.lunar

/**
 * Curated Vietnamese traditional lunar and solar holidays, merged seamlessly
 * with user-defined custom recurring events (birthdays, anniversaries, etc.).
 */
object HolidayRepository {

    private val lunarHolidays = listOf(
        HolidayInfo("Tết Nguyên Đán", isLunar = true, isMajor = true, day = 1, month = 1),
        HolidayInfo("Mùng 2 Tết", isLunar = true, isMajor = true, day = 2, month = 1),
        HolidayInfo("Mùng 3 Tết", isLunar = true, isMajor = true, day = 3, month = 1),
        HolidayInfo("Tết Nguyên Tiêu", isLunar = true, isMajor = true, day = 15, month = 1),
        HolidayInfo("Tết Hàn Thực", isLunar = true, isMajor = false, day = 3, month = 3),
        HolidayInfo("Giỗ Tổ Hùng Vương", isLunar = true, isMajor = true, day = 10, month = 3),
        HolidayInfo("Lễ Phật Đản", isLunar = true, isMajor = false, day = 15, month = 4),
        HolidayInfo("Tết Đoan Ngọ", isLunar = true, isMajor = false, day = 5, month = 5),
        HolidayInfo("Lễ Thất Tịch", isLunar = true, isMajor = false, day = 7, month = 7),
        HolidayInfo("Lễ Vu Lan", isLunar = true, isMajor = true, day = 15, month = 7),
        HolidayInfo("Tết Trung Thu", isLunar = true, isMajor = true, day = 15, month = 8),
        HolidayInfo("Tết Trùng Cửu", isLunar = true, isMajor = false, day = 9, month = 9),
        HolidayInfo("Tết Hạ Nguyên", isLunar = true, isMajor = false, day = 15, month = 10),
        HolidayInfo("Ông Công Ông Táo", isLunar = true, isMajor = true, day = 23, month = 12),
    )

    private val solarHolidays = listOf(
        HolidayInfo("Tết Dương lịch", isLunar = false, isMajor = true, day = 1, month = 1),
        HolidayInfo("Lễ Tình nhân", isLunar = false, isMajor = false, day = 14, month = 2),
        HolidayInfo("Quốc tế Phụ nữ", isLunar = false, isMajor = false, day = 8, month = 3),
        HolidayInfo("Giải phóng miền Nam", isLunar = false, isMajor = true, day = 30, month = 4),
        HolidayInfo("Quốc tế Lao động", isLunar = false, isMajor = true, day = 1, month = 5),
        HolidayInfo("Quốc tế Thiếu nhi", isLunar = false, isMajor = false, day = 1, month = 6),
        HolidayInfo("Quốc khánh Việt Nam", isLunar = false, isMajor = true, day = 2, month = 9),
        HolidayInfo("Phụ nữ Việt Nam", isLunar = false, isMajor = false, day = 20, month = 10),
        HolidayInfo("Nhà giáo Việt Nam", isLunar = false, isMajor = false, day = 20, month = 11),
        HolidayInfo("Lễ Giáng sinh", isLunar = false, isMajor = false, day = 25, month = 12),
    )

    @Volatile
    private var runtimeCustomEvents: List<CustomEvent> = emptyList()

    fun setCustomEventsCache(events: List<CustomEvent>) {
        runtimeCustomEvents = events
    }

    fun getHolidaysFor(
        solar: SolarDate,
        lunar: LunarDate,
        customEvents: List<CustomEvent> = runtimeCustomEvents,
    ): List<HolidayInfo> {
        val result = mutableListOf<HolidayInfo>()
        if (!lunar.isLeapMonth) {
            lunarHolidays.filterTo(result) { it.day == lunar.day && it.month == lunar.month }
            if (lunar.month == 12) {
                val monthLen = VietnameseLunarCalendar.getLunarMonthLength(12, lunar.year, false)
                if (lunar.day == monthLen) {
                    result.add(
                        HolidayInfo(
                            name = "Giao thừa",
                            isLunar = true,
                            isMajor = true,
                            day = monthLen,
                            month = 12,
                        )
                    )
                }
            }
        }
        solarHolidays.filterTo(result) { it.day == solar.day && it.month == solar.month }

        // Merge user custom events
        customEvents.forEach { ev ->
            val matches = if (ev.isLunar) {
                !lunar.isLeapMonth && lunar.day == ev.day && lunar.month == ev.month
            } else {
                solar.day == ev.day && solar.month == ev.month
            }
            if (matches) {
                result.add(
                    HolidayInfo(
                        name = ev.name,
                        isLunar = ev.isLunar,
                        isMajor = true,
                        day = ev.day,
                        month = ev.month,
                        isCustom = true,
                        customEventId = ev.id,
                        note = ev.note,
                    )
                )
            }
        }
        return result
    }

    fun getUpcomingHolidays(
        from: SolarDate = VietnameseLunarCalendar.today(),
        limit: Int = 15,
        customEvents: List<CustomEvent> = runtimeCustomEvents,
    ): List<UpcomingHoliday> {
        val candidates = mutableListOf<UpcomingHoliday>()

        val allSolar = solarHolidays + customEvents.filter { !it.isLunar }.map {
            HolidayInfo(
                name = it.name,
                isLunar = false,
                isMajor = true,
                day = it.day,
                month = it.month,
                isCustom = true,
                customEventId = it.id,
                note = it.note,
            )
        }

        val allLunar = lunarHolidays + customEvents.filter { it.isLunar }.map {
            HolidayInfo(
                name = it.name,
                isLunar = true,
                isMajor = true,
                day = it.day,
                month = it.month,
                isCustom = true,
                customEventId = it.id,
                note = it.note,
            )
        }

        // Solar holidays for current and next year
        for (yearOffset in 0..1) {
            val y = from.year + yearOffset
            for (h in allSolar) {
                val maxDay = VietnameseLunarCalendar.daysInSolarMonth(h.month, y)
                if (h.day > maxDay) continue
                val date = SolarDate(h.day, h.month, y)
                val diff = from.daysUntil(date)
                if (diff in 0..366) {
                    val lunar = VietnameseLunarCalendar.convertSolar2Lunar(date)
                    candidates.add(UpcomingHoliday(h, date, lunar, diff))
                }
            }
        }

        // Lunar holidays for overlapping lunar years
        val currentLunar = VietnameseLunarCalendar.convertSolar2Lunar(from)
        for (yearOffset in -1..2) {
            val ly = currentLunar.year + yearOffset
            for (h in allLunar) {
                val solar = VietnameseLunarCalendar.convertLunar2Solar(h.day, h.month, ly, false)
                    ?: continue
                val diff = from.daysUntil(solar)
                if (diff in 0..366) {
                    candidates.add(
                        UpcomingHoliday(
                            holiday = h,
                            solarDate = solar,
                            lunarDate = LunarDate(h.day, h.month, ly, false),
                            daysRemaining = diff,
                        )
                    )
                }
            }
            // Giao thừa
            val len12 = VietnameseLunarCalendar.getLunarMonthLength(12, ly, false)
            val eveSolar = VietnameseLunarCalendar.convertLunar2Solar(len12, 12, ly, false)
            if (eveSolar != null) {
                val diff = from.daysUntil(eveSolar)
                if (diff in 0..366) {
                    candidates.add(
                        UpcomingHoliday(
                            holiday = HolidayInfo("Giao thừa", true, true, len12, 12),
                            solarDate = eveSolar,
                            lunarDate = LunarDate(len12, 12, ly, false),
                            daysRemaining = diff,
                        )
                    )
                }
            }
        }

        return candidates
            .distinctBy { "${it.solarDate.formatShort()}_${it.holiday.name}_${it.holiday.customEventId ?: ""}" }
            .sortedWith(
                compareBy(
                    { it.daysRemaining },
                    { if (it.holiday.isCustom) 0 else if (it.holiday.isMajor) 1 else 2 },
                )
            )
            .take(limit)
    }
}
