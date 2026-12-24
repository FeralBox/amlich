package com.example

import com.example.lunar.SolarDate
import com.example.lunar.VietnameseLunarCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VietnameseLunarCalendarTest {

    @Test
    fun testTetNguyenDanDates() {
        // 10/02/2024 = 1/1/2024 (Giáp Thìn)
        val tet2024 = VietnameseLunarCalendar.convertSolar2Lunar(10, 2, 2024)
        assertEquals(1, tet2024.day)
        assertEquals(1, tet2024.month)
        assertEquals(2024, tet2024.year)
        assertEquals("Giáp Thìn", VietnameseLunarCalendar.getCanChiYear(tet2024.year))

        // 29/01/2025 = 1/1/2025 (Ất Tỵ)
        val tet2025 = VietnameseLunarCalendar.convertSolar2Lunar(29, 1, 2025)
        assertEquals(1, tet2025.day)
        assertEquals(1, tet2025.month)
        assertEquals(2025, tet2025.year)
        assertEquals("Ất Tỵ", VietnameseLunarCalendar.getCanChiYear(tet2025.year))

        // 17/02/2026 = 1/1/2026 (Bính Ngọ)
        val tet2026 = VietnameseLunarCalendar.convertSolar2Lunar(17, 2, 2026)
        assertEquals(1, tet2026.day)
        assertEquals(1, tet2026.month)
        assertEquals(2026, tet2026.year)
        assertEquals("Bính Ngọ", VietnameseLunarCalendar.getCanChiYear(tet2026.year))
    }

    @Test
    fun testLeapMonth2025() {
        // Year 2025 (Ất Tỵ) has leap 6th lunar month
        assertEquals(6, VietnameseLunarCalendar.getLeapMonthOfYear(2025))
        val solar = VietnameseLunarCalendar.convertLunar2Solar(1, 6, 2025, true)
        assertNotNull(solar)
        val back = VietnameseLunarCalendar.convertSolar2Lunar(solar!!)
        assertTrue(back.isLeapMonth)
        assertEquals(6, back.month)
        assertEquals(1, back.day)

        // Year 2026 has no leap month
        assertNull(VietnameseLunarCalendar.getLeapMonthOfYear(2026))
        assertNull(VietnameseLunarCalendar.convertLunar2Solar(1, 6, 2026, true))
    }

    @Test
    fun testRoundTripConversionAcross2026() {
        var current = SolarDate(1, 1, 2026)
        repeat(365) {
            val lunar = VietnameseLunarCalendar.convertSolar2Lunar(current)
            val back = VietnameseLunarCalendar.convertLunar2Solar(
                lunar.day,
                lunar.month,
                lunar.year,
                lunar.isLeapMonth,
            )
            assertEquals("Round-trip failed for $current -> $lunar", current, back)
            current = current.plusDays(1)
        }
    }

    @Test
    fun testDecember22_2026SolarTermDongChi() {
        // Dec 22, 2026 is around Đông chí (Winter Solstice)
        val info = VietnameseLunarCalendar.getDayInfo(SolarDate(22, 12, 2026))
        assertEquals("Đông chí", info.solarTerm)
        assertEquals(6, info.auspiciousHours.size)
    }
}
