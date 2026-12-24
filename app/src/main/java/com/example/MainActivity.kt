package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemeMode
import com.example.ui.AppTab
import com.example.ui.CalendarViewModel
import com.example.ui.components.HairlineDivider
import com.example.ui.screens.AddCustomEventSheet
import com.example.ui.screens.CityPickerSheet
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.FamilyProfileSheet
import com.example.ui.screens.MonthCalendarScreen
import com.example.ui.screens.PrayerReaderSheet
import com.example.ui.screens.PrayersScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.theme.AmLichTheme
import com.example.ui.theme.AmLichThemeTokens
import com.example.widget.LunarWidgetUpdater

class MainActivity : ComponentActivity() {

    private val viewModel: CalendarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        LunarWidgetUpdater.updateAllWidgets(this)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (state.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SideEffect {
                val barStyle = if (useDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            AmLichTheme(darkTheme = useDarkTheme) {
                BackHandler(
                    enabled = state.currentTab != AppTab.TODAY &&
                        !state.showSettingsSheet &&
                        state.activePrayer == null &&
                        !state.showFamilyEditor &&
                        !state.showCityPicker &&
                        !state.showAddEventSheet,
                ) {
                    viewModel.selectTab(AppTab.TODAY)
                }

                val colors = AmLichThemeTokens.colors
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = colors.background,
                    contentWindowInsets = WindowInsets.statusBars,
                    bottomBar = {
                        IosFlatBottomBar(
                            currentTab = state.currentTab,
                            onSelectTab = viewModel::selectTab,
                        )
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Crossfade(
                            targetState = state.currentTab,
                            label = "tab_crossfade",
                        ) { tab ->
                            when (tab) {
                                AppTab.TODAY -> TodayScreen(
                                    dayInfo = state.selectedDayInfo,
                                    isToday = state.isSelectedToday,
                                    onPrevDay = { viewModel.stepDay(-1) },
                                    onNextDay = { viewModel.stepDay(1) },
                                    onGoToday = viewModel::goToToday,
                                    onOpenSettings = viewModel::openSettings,
                                )

                                AppTab.MONTH -> MonthCalendarScreen(
                                    displayedMonth = state.displayedMonth,
                                    displayedYear = state.displayedYear,
                                    monthDays = state.monthDays,
                                    selectedDate = state.selectedDate,
                                    selectedDayInfo = state.selectedDayInfo,
                                    today = state.today,
                                    weekStartMonday = state.weekStartMonday,
                                    onSelectDate = { viewModel.selectDate(it) },
                                    onPrevMonth = { viewModel.stepMonth(-1) },
                                    onNextMonth = { viewModel.stepMonth(1) },
                                    onGoToday = viewModel::goToToday,
                                    onOpenDayDetail = { viewModel.selectTab(AppTab.TODAY) },
                                    onOpenSettings = viewModel::openSettings,
                                )

                                AppTab.WEATHER -> WeatherScreen(
                                    selectedCity = state.selectedCity,
                                    weather = state.weather,
                                    isLoading = state.weatherLoading,
                                    errorMessage = state.weatherError,
                                    onRefresh = viewModel::refreshWeather,
                                    onUseDeviceLocation = viewModel::useDeviceLocation,
                                    onOpenCityPicker = viewModel::openCityPicker,
                                    onOpenSettings = viewModel::openSettings,
                                )

                                AppTab.CONVERT -> ConverterScreen(
                                    converter = state.converter,
                                    upcomingHolidays = state.upcomingHolidays,
                                    onToggleMode = viewModel::setConverterMode,
                                    onStepDay = viewModel::updateConverterDay,
                                    onStepMonth = viewModel::updateConverterMonth,
                                    onStepYear = viewModel::updateConverterYear,
                                    onToggleLeap = viewModel::toggleConverterLeap,
                                    onJumpToDate = { date ->
                                        viewModel.selectDate(date, switchToTodayTab = true)
                                    },
                                    onOpenAddEvent = viewModel::openAddEventSheet,
                                    onDeleteCustomEvent = viewModel::deleteCustomEvent,
                                    onOpenSettings = viewModel::openSettings,
                                )

                                AppTab.PRAYERS -> PrayersScreen(
                                    dayInfo = state.selectedDayInfo,
                                    profile = state.familyProfile,
                                    onOpenPrayer = viewModel::openPrayer,
                                    onOpenFamilyEditor = viewModel::openFamilyEditor,
                                    onOpenSettings = viewModel::openSettings,
                                )
                            }
                        }
                    }

                    state.activePrayer?.let { prayer ->
                        PrayerReaderSheet(
                            prayer = prayer,
                            dayInfo = state.selectedDayInfo,
                            profile = state.familyProfile,
                            onEditFamily = { viewModel.openFamilyEditor() },
                            onDismiss = viewModel::closePrayer,
                        )
                    }

                    if (state.showFamilyEditor) {
                        FamilyProfileSheet(
                            profile = state.familyProfile,
                            currentLunarYear = state.selectedDayInfo.lunar.year,
                            onAutoSave = viewModel::autoSaveFamilyProfile,
                            onSave = viewModel::saveFamilyProfile,
                            onClearProfile = viewModel::clearFamilyProfile,
                            onDismiss = viewModel::closeFamilyEditor,
                        )
                    }

                    if (state.showAddEventSheet) {
                        AddCustomEventSheet(
                            defaultDay = state.selectedDate.day,
                            defaultMonth = state.selectedDate.month,
                            onSave = viewModel::addCustomEvent,
                            onDismiss = viewModel::closeAddEventSheet,
                        )
                    }

                    if (state.showCityPicker) {
                        CityPickerSheet(
                            searchQuery = state.citySearchQuery,
                            searchResults = state.citySearchResults,
                            selectedCity = state.selectedCity,
                            onSearchChange = viewModel::onCitySearchChange,
                            onSelectCity = viewModel::selectWeatherCity,
                            onDismiss = viewModel::closeCityPicker,
                        )
                    }

                    if (state.showSettingsSheet) {
                        SettingsSheet(
                            todayInfo = state.todayInfo,
                            nextHoliday = state.upcomingHolidays.firstOrNull(),
                            weather = state.weather,
                            widgetOpacity = state.widgetOpacity,
                            themeMode = state.themeMode,
                            weekStartMonday = state.weekStartMonday,
                            onWidgetOpacityChange = viewModel::setWidgetOpacity,
                            onSelectThemeMode = viewModel::setThemeMode,
                            onSetWeekStartMonday = viewModel::setWeekStartMonday,
                            onDismiss = viewModel::closeSettings,
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTodayIfChanged()
        LunarWidgetUpdater.updateAllWidgets(this)
    }
}

@Composable
private fun IosFlatBottomBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    val colors = AmLichThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (colors.isDark) Color(0xFF0A0A0C) else Color(0xFFFBFBFD))
            .navigationBarsPadding(),
    ) {
        HairlineDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            BottomBarItem(
                label = stringResource(R.string.nav_today),
                selectedIcon = Icons.Rounded.Today,
                unselectedIcon = Icons.Outlined.Today,
                selected = currentTab == AppTab.TODAY,
                onClick = { onSelectTab(AppTab.TODAY) },
                testTag = "nav_today_tab",
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                label = stringResource(R.string.nav_month),
                selectedIcon = Icons.Rounded.CalendarMonth,
                unselectedIcon = Icons.Outlined.CalendarMonth,
                selected = currentTab == AppTab.MONTH,
                onClick = { onSelectTab(AppTab.MONTH) },
                testTag = "nav_month_tab",
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                label = stringResource(R.string.nav_weather),
                selectedIcon = Icons.Rounded.Cloud,
                unselectedIcon = Icons.Outlined.Cloud,
                selected = currentTab == AppTab.WEATHER,
                onClick = { onSelectTab(AppTab.WEATHER) },
                testTag = "nav_weather_tab",
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                label = stringResource(R.string.nav_convert),
                selectedIcon = Icons.Rounded.SwapHoriz,
                unselectedIcon = Icons.Outlined.SwapHoriz,
                selected = currentTab == AppTab.CONVERT,
                onClick = { onSelectTab(AppTab.CONVERT) },
                testTag = "nav_convert_tab",
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                label = stringResource(R.string.nav_prayers),
                selectedIcon = Icons.Rounded.MenuBook,
                unselectedIcon = Icons.Outlined.MenuBook,
                selected = currentTab == AppTab.PRAYERS,
                onClick = { onSelectTab(AppTab.PRAYERS) },
                testTag = "nav_prayers_tab",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = AmLichThemeTokens.colors
    val tint = if (selected) colors.solarCyan else colors.textTertiary

    Column(
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(21.dp),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = tint,
            maxLines = 1,
        )
    }
}
