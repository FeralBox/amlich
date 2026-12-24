package com.example

import com.example.data.FamilyMember
import com.example.data.FamilyProfile
import com.example.data.PrayerRepository
import com.example.lunar.SolarDate
import com.example.lunar.VietnameseLunarCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerAutoFillTest {

    @Test
    fun testRenderPrayerIncludesHomeownerMembersAgesAndAddress() {
        val profile = FamilyProfile(
            homeownerName = "Nguyễn Văn An",
            homeownerBirthYear = "1990",
            address = "12 Nguyễn Huệ, Quận 1, TP.HCM",
            members = listOf(
                FamilyMember("1", "Trần Thị Bình", "Vợ", 1992),
                FamilyMember("2", "Nguyễn Minh Khôi", "Con", 2018),
            ),
        )
        val dayInfo = VietnameseLunarCalendar.getDayInfo(SolarDate(23, 12, 2026))
        // Lunar year 2026 (Bính Ngọ): 1990 -> 37 tuổi âm (Canh Ngọ), 1992 -> 35 tuổi âm, 2018 -> 9 tuổi âm
        assertEquals(37, profile.homeownerLunarAge(2026))
        assertEquals("Canh Ngọ", profile.homeownerCanChi())

        val template = PrayerRepository.prayers.first()
        val rendered = PrayerRepository.renderPrayer(template, profile, dayInfo)

        assertTrue(rendered.contains("Nguyễn Văn An"))
        assertTrue(rendered.contains("37 tuổi âm"))
        assertTrue(rendered.contains("Trần Thị Bình"))
        assertTrue(rendered.contains("35 tuổi âm"))
        assertTrue(rendered.contains("Nguyễn Minh Khôi"))
        assertTrue(rendered.contains("9 tuổi âm"))
        assertTrue(rendered.contains("12 Nguyễn Huệ, Quận 1, TP.HCM"))
        assertTrue(rendered.contains(dayInfo.canChiYear))
    }

    @Test
    fun testAllExpandedPrayersRenderWithoutUnresolvedPlaceholders() {
        assertTrue("Expected at least 20 prayers", PrayerRepository.prayers.size >= 20)
        val profile = FamilyProfile(
            homeownerName = "Lê Hoàng Nam",
            homeownerBirthYear = "1988",
            address = "50 Phố Huế, Hai Bà Trưng, Hà Nội",
            members = listOf(FamilyMember("m1", "Phạm Thu Hà", "Vợ", 1990)),
        )
        val dayInfo = VietnameseLunarCalendar.getDayInfo(SolarDate(24, 12, 2026))
        PrayerRepository.prayers.forEach { template ->
            val rendered = PrayerRepository.renderPrayer(template, profile, dayInfo)
            assertTrue("Missing homeowner in ${template.id}", rendered.contains("Lê Hoàng Nam"))
            assertTrue("Unresolved placeholder in ${template.id}", !rendered.contains("{{") && !rendered.contains("}}"))
        }
    }

    @Test
    fun testCustomEventsMergeIntoHolidayRepository() {
        val customEvents = listOf(
            com.example.lunar.CustomEvent(
                id = "bd_1",
                name = "Sinh nhật Mẹ",
                day = 26,
                month = 12,
                isLunar = false,
                note = "Chuẩn bị bánh kem",
            ),
            com.example.lunar.CustomEvent(
                id = "gio_1",
                name = "Giỗ Ông Nội",
                day = 20,
                month = 11,
                isLunar = true,
                note = "Về quê sớm",
            ),
        )
        val from = SolarDate(24, 12, 2026)
        val upcoming = com.example.lunar.HolidayRepository.getUpcomingHolidays(
            from = from,
            limit = 15,
            customEvents = customEvents,
        )
        val solarHit = upcoming.firstOrNull { it.holiday.customEventId == "bd_1" }
        assertEquals(2, solarHit?.daysRemaining)
        assertEquals(true, solarHit?.holiday?.isCustom)

        val lunarHit = upcoming.firstOrNull { it.holiday.customEventId == "gio_1" }
        assertTrue("Expected lunar custom event in upcoming list", lunarHit != null)
        assertEquals(20, lunarHit?.lunarDate?.day)
        assertEquals(11, lunarHit?.lunarDate?.month)

        val exactDayHolidays = com.example.lunar.HolidayRepository.getHolidaysFor(
            solar = SolarDate(26, 12, 2026),
            lunar = VietnameseLunarCalendar.convertSolar2Lunar(SolarDate(26, 12, 2026)),
            customEvents = customEvents,
        )
        assertTrue(exactDayHolidays.any { it.name == "Sinh nhật Mẹ" && it.isCustom })
    }
}
