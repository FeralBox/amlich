package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.FamilyProfile
import com.example.data.PrayerTemplate
import com.example.data.ThemeMode
import com.example.lunar.CustomEvent
import com.example.lunar.HolidayRepository
import com.example.lunar.LunarDate
import com.example.lunar.LunarDayInfo
import com.example.lunar.SolarDate
import com.example.lunar.UpcomingHoliday
import com.example.lunar.VietnameseLunarCalendar
import com.example.weather.WeatherCity
import com.example.weather.WeatherData
import com.example.weather.WeatherService
import com.example.widget.LunarWidgetUpdater
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    TODAY,
    MONTH,
    WEATHER,
    CONVERT,
    PRAYERS,
}

data class ConverterState(
    val solarToLunar: Boolean = true,
    val inputDay: Int = 1,
    val inputMonth: Int = 1,
    val inputYear: Int = 2026,
    val inputIsLeap: Boolean = false,
) {
    val resultSolarInfo: LunarDayInfo?
        get() = if (solarToLunar) {
            val maxDay = VietnameseLunarCalendar.daysInSolarMonth(inputMonth, inputYear)
            val safeDay = inputDay.coerceIn(1, maxDay)
            VietnameseLunarCalendar.getDayInfo(SolarDate(safeDay, inputMonth, inputYear), hourOfDay = 8)
        } else {
            val solar = VietnameseLunarCalendar.convertLunar2Solar(
                lunarDay = inputDay,
                lunarMonth = inputMonth,
                lunarYear = inputYear,
                lunarLeap = inputIsLeap,
            )
            solar?.let { VietnameseLunarCalendar.getDayInfo(it, hourOfDay = 8) }
        }

    val leapMonthInSelectedYear: Int?
        get() = if (!solarToLunar) VietnameseLunarCalendar.getLeapMonthOfYear(inputYear) else null
}

data class CalendarUiState(
    val currentTab: AppTab = AppTab.TODAY,
    val today: SolarDate = VietnameseLunarCalendar.today(),
    val selectedDate: SolarDate = VietnameseLunarCalendar.today(),
    val selectedDayInfo: LunarDayInfo = VietnameseLunarCalendar.getDayInfo(VietnameseLunarCalendar.today()),
    val displayedMonth: Int = VietnameseLunarCalendar.today().month,
    val displayedYear: Int = VietnameseLunarCalendar.today().year,
    val monthDays: List<LunarDayInfo> = VietnameseLunarCalendar.getMonthDays(
        VietnameseLunarCalendar.today().year,
        VietnameseLunarCalendar.today().month,
    ),
    val upcomingHolidays: List<UpcomingHoliday> = HolidayRepository.getUpcomingHolidays(
        VietnameseLunarCalendar.today(),
        limit = 15,
    ),
    val customEvents: List<CustomEvent> = emptyList(),
    val showAddEventSheet: Boolean = false,
    val converter: ConverterState = ConverterState(
        inputDay = VietnameseLunarCalendar.today().day,
        inputMonth = VietnameseLunarCalendar.today().month,
        inputYear = VietnameseLunarCalendar.today().year,
    ),
    val familyProfile: FamilyProfile = FamilyProfile(),
    val activePrayer: PrayerTemplate? = null,
    val showFamilyEditor: Boolean = false,
    val selectedCity: WeatherCity = WeatherCity.DEFAULT,
    val weather: WeatherData? = null,
    val weatherLoading: Boolean = false,
    val weatherError: String? = null,
    val showCityPicker: Boolean = false,
    val citySearchQuery: String = "",
    val citySearchResults: List<WeatherCity> = emptyList(),
    val widgetOpacity: Int = 75,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val weekStartMonday: Boolean = true,
    val showSettingsSheet: Boolean = false,
) {
    val todayInfo: LunarDayInfo
        get() = VietnameseLunarCalendar.getDayInfo(today)

    val isSelectedToday: Boolean
        get() = selectedDate == today
}

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private var citySearchJob: Job? = null

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        refreshWeather()
    }

    private fun createInitialState(): CalendarUiState {
        val today = VietnameseLunarCalendar.today()
        val savedEvents = prefs.getCustomEvents()
        HolidayRepository.setCustomEventsCache(savedEvents)
        return CalendarUiState(
            today = today,
            selectedDate = today,
            selectedDayInfo = VietnameseLunarCalendar.getDayInfo(today),
            displayedMonth = today.month,
            displayedYear = today.year,
            monthDays = VietnameseLunarCalendar.getMonthDays(today.year, today.month),
            upcomingHolidays = HolidayRepository.getUpcomingHolidays(today, limit = 15, customEvents = savedEvents),
            customEvents = savedEvents,
            converter = ConverterState(
                solarToLunar = true,
                inputDay = today.day,
                inputMonth = today.month,
                inputYear = today.year,
                inputIsLeap = false,
            ),
            familyProfile = prefs.getFamilyProfile(),
            selectedCity = prefs.getWeatherCity(),
            weather = prefs.getCachedWeather(),
            widgetOpacity = prefs.getWidgetOpacity(),
            themeMode = prefs.getThemeMode(),
            weekStartMonday = prefs.isWeekStartMonday(),
        )
    }

    fun refreshTodayIfChanged() {
        val realToday = VietnameseLunarCalendar.today()
        _uiState.update { state ->
            HolidayRepository.setCustomEventsCache(state.customEvents)
            if (realToday != state.today) {
                val followToday = state.selectedDate == state.today
                val nextSelected = if (followToday) realToday else state.selectedDate
                state.copy(
                    today = realToday,
                    selectedDate = nextSelected,
                    selectedDayInfo = VietnameseLunarCalendar.getDayInfo(nextSelected),
                    upcomingHolidays = HolidayRepository.getUpcomingHolidays(realToday, limit = 15, customEvents = state.customEvents),
                )
            } else {
                state.copy(selectedDayInfo = VietnameseLunarCalendar.getDayInfo(state.selectedDate))
            }
        }
    }

    fun refreshWeather() {
        val city = _uiState.value.selectedCity
        viewModelScope.launch {
            _uiState.update { it.copy(weatherLoading = true, weatherError = null) }
            val result = WeatherService.fetchForecast(city)
            result.onSuccess { data ->
                prefs.setCachedWeather(data)
                _uiState.update {
                    it.copy(
                        weather = data,
                        weatherLoading = false,
                        weatherError = null,
                    )
                }
                LunarWidgetUpdater.updateAllWidgets(getApplication())
            }.onFailure {
                _uiState.update {
                    it.copy(
                        weatherLoading = false,
                        weatherError = "Không thể tải thời tiết. Vui lòng kiểm tra kết nối mạng.",
                    )
                }
            }
        }
    }

    fun selectWeatherCity(city: WeatherCity) {
        prefs.setWeatherCity(city)
        _uiState.update {
            it.copy(
                selectedCity = city,
                showCityPicker = false,
                citySearchQuery = "",
                citySearchResults = emptyList(),
            )
        }
        refreshWeather()
    }

    fun useDeviceLocation() {
        val city = WeatherService.readLastKnownCity(getApplication())
        if (city != null) {
            selectWeatherCity(city)
        } else {
            _uiState.update {
                it.copy(weatherError = "Chưa lấy được tọa độ thiết bị. Hãy chọn tỉnh/thành thủ công.")
            }
        }
    }

    fun openCityPicker() {
        _uiState.update { it.copy(showCityPicker = true) }
    }

    fun closeCityPicker() {
        _uiState.update { it.copy(showCityPicker = false, citySearchQuery = "", citySearchResults = emptyList()) }
    }

    fun onCitySearchChange(query: String) {
        _uiState.update { it.copy(citySearchQuery = query) }
        citySearchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.update { it.copy(citySearchResults = emptyList()) }
            return
        }
        citySearchJob = viewModelScope.launch {
            delay(300)
            val results = WeatherService.searchCities(query)
            _uiState.update { it.copy(citySearchResults = results) }
        }
    }

    fun setWidgetOpacity(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        prefs.setWidgetOpacity(clamped)
        _uiState.update { it.copy(widgetOpacity = clamped) }
        LunarWidgetUpdater.updateAllWidgets(getApplication())
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectDate(date: SolarDate, switchToTodayTab: Boolean = false) {
        _uiState.update { state ->
            val monthChanged = date.month != state.displayedMonth || date.year != state.displayedYear
            state.copy(
                selectedDate = date,
                selectedDayInfo = VietnameseLunarCalendar.getDayInfo(date),
                displayedMonth = date.month,
                displayedYear = date.year,
                monthDays = if (monthChanged) {
                    VietnameseLunarCalendar.getMonthDays(date.year, date.month)
                } else {
                    state.monthDays
                },
                currentTab = if (switchToTodayTab) AppTab.TODAY else state.currentTab,
            )
        }
    }

    fun stepDay(delta: Int) {
        val target = _uiState.value.selectedDate.plusDays(delta)
        if (target.year in 1900..2100) {
            selectDate(target)
        }
    }

    fun goToToday() {
        val today = VietnameseLunarCalendar.today()
        _uiState.update { state ->
            val monthChanged = today.month != state.displayedMonth || today.year != state.displayedYear
            state.copy(
                today = today,
                selectedDate = today,
                selectedDayInfo = VietnameseLunarCalendar.getDayInfo(today),
                displayedMonth = today.month,
                displayedYear = today.year,
                monthDays = if (monthChanged) {
                    VietnameseLunarCalendar.getMonthDays(today.year, today.month)
                } else {
                    state.monthDays
                },
            )
        }
    }

    fun stepMonth(delta: Int) {
        _uiState.update { state ->
            var nextMonth = state.displayedMonth + delta
            var nextYear = state.displayedYear
            while (nextMonth > 12) {
                nextMonth -= 12
                nextYear += 1
            }
            while (nextMonth < 1) {
                nextMonth += 12
                nextYear -= 1
            }
            if (nextYear !in 1900..2100) return@update state
            state.copy(
                displayedMonth = nextMonth,
                displayedYear = nextYear,
                monthDays = VietnameseLunarCalendar.getMonthDays(nextYear, nextMonth),
            )
        }
    }

    fun setConverterMode(solarToLunar: Boolean) {
        _uiState.update { state ->
            if (state.converter.solarToLunar == solarToLunar) return@update state
            val nextConverter = if (solarToLunar) {
                val base = state.selectedDate
                ConverterState(
                    solarToLunar = true,
                    inputDay = base.day,
                    inputMonth = base.month,
                    inputYear = base.year,
                    inputIsLeap = false,
                )
            } else {
                val lunar: LunarDate = state.selectedDayInfo.lunar
                ConverterState(
                    solarToLunar = false,
                    inputDay = lunar.day,
                    inputMonth = lunar.month,
                    inputYear = lunar.year,
                    inputIsLeap = lunar.isLeapMonth,
                )
            }
            state.copy(converter = nextConverter)
        }
    }

    fun updateConverterDay(delta: Int) {
        _uiState.update { state ->
            val c = state.converter
            val maxDay = if (c.solarToLunar) {
                VietnameseLunarCalendar.daysInSolarMonth(c.inputMonth, c.inputYear)
            } else {
                30
            }
            val next = ((c.inputDay - 1 + delta) % maxDay + maxDay) % maxDay + 1
            state.copy(converter = c.copy(inputDay = next))
        }
    }

    fun updateConverterMonth(delta: Int) {
        _uiState.update { state ->
            val c = state.converter
            val nextMonth = ((c.inputMonth - 1 + delta) % 12 + 12) % 12 + 1
            val maxDay = if (c.solarToLunar) {
                VietnameseLunarCalendar.daysInSolarMonth(nextMonth, c.inputYear)
            } else {
                30
            }
            state.copy(
                converter = c.copy(
                    inputMonth = nextMonth,
                    inputDay = c.inputDay.coerceIn(1, maxDay),
                    inputIsLeap = if (c.solarToLunar) false else {
                        VietnameseLunarCalendar.getLeapMonthOfYear(c.inputYear) == nextMonth && c.inputIsLeap
                    },
                )
            )
        }
    }

    fun updateConverterYear(delta: Int) {
        _uiState.update { state ->
            val c = state.converter
            val nextYear = (c.inputYear + delta).coerceIn(1900, 2100)
            val maxDay = if (c.solarToLunar) {
                VietnameseLunarCalendar.daysInSolarMonth(c.inputMonth, nextYear)
            } else {
                30
            }
            val hasLeap = !c.solarToLunar && VietnameseLunarCalendar.getLeapMonthOfYear(nextYear) == c.inputMonth
            state.copy(
                converter = c.copy(
                    inputYear = nextYear,
                    inputDay = c.inputDay.coerceIn(1, maxDay),
                    inputIsLeap = hasLeap && c.inputIsLeap,
                )
            )
        }
    }

    fun toggleConverterLeap(isLeap: Boolean) {
        _uiState.update { state ->
            state.copy(converter = state.converter.copy(inputIsLeap = isLeap))
        }
    }

    fun openPrayer(prayer: PrayerTemplate) {
        _uiState.update { it.copy(activePrayer = prayer) }
    }

    fun closePrayer() {
        _uiState.update { it.copy(activePrayer = null) }
    }

    fun openFamilyEditor() {
        _uiState.update { it.copy(showFamilyEditor = true) }
    }

    fun closeFamilyEditor() {
        _uiState.update { it.copy(showFamilyEditor = false) }
    }

    fun autoSaveFamilyProfile(profile: FamilyProfile) {
        prefs.setFamilyProfile(profile)
        _uiState.update { it.copy(familyProfile = profile) }
    }

    fun saveFamilyProfile(profile: FamilyProfile) {
        prefs.setFamilyProfile(profile)
        _uiState.update {
            it.copy(
                familyProfile = profile,
                showFamilyEditor = false,
            )
        }
    }

    fun clearFamilyProfile() {
        prefs.clearFamilyProfile()
        _uiState.update {
            it.copy(
                familyProfile = FamilyProfile(),
                showFamilyEditor = false,
            )
        }
    }

    fun openAddEventSheet() {
        _uiState.update { it.copy(showAddEventSheet = true) }
    }

    fun closeAddEventSheet() {
        _uiState.update { it.copy(showAddEventSheet = false) }
    }

    fun addCustomEvent(name: String, day: Int, month: Int, isLunar: Boolean, note: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        val newEvent = CustomEvent(
            id = "ev_${System.currentTimeMillis()}",
            name = trimmedName,
            day = day.coerceIn(1, if (isLunar) 30 else 31),
            month = month.coerceIn(1, 12),
            isLunar = isLunar,
            note = note.trim(),
        )
        applyCustomEventsUpdate(_uiState.value.customEvents + newEvent, closeSheet = true)
    }

    fun deleteCustomEvent(id: String) {
        val updated = _uiState.value.customEvents.filterNot { it.id == id }
        applyCustomEventsUpdate(updated, closeSheet = false)
    }

    private fun applyCustomEventsUpdate(events: List<CustomEvent>, closeSheet: Boolean) {
        HolidayRepository.setCustomEventsCache(events)
        prefs.setCustomEvents(events)
        _uiState.update { state ->
            state.copy(
                customEvents = events,
                showAddEventSheet = if (closeSheet) false else state.showAddEventSheet,
                upcomingHolidays = HolidayRepository.getUpcomingHolidays(state.today, limit = 15, customEvents = events),
                monthDays = VietnameseLunarCalendar.getMonthDays(state.displayedYear, state.displayedMonth),
                selectedDayInfo = VietnameseLunarCalendar.getDayInfo(state.selectedDate),
            )
        }
        LunarWidgetUpdater.updateAllWidgets(getApplication())
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.setThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setWeekStartMonday(monday: Boolean) {
        prefs.setWeekStartMonday(monday)
        _uiState.update { it.copy(weekStartMonday = monday) }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettingsSheet = true) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettingsSheet = false) }
    }
}
