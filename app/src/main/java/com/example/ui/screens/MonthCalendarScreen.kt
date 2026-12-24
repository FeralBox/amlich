package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.lunar.DayQuality
import com.example.lunar.LunarDayInfo
import com.example.lunar.SolarDate
import com.example.ui.components.FlatGroupCard
import com.example.ui.components.FlatPill
import com.example.ui.components.HairlineDivider
import com.example.ui.components.MoonPhaseIcon
import com.example.ui.theme.AmLichThemeTokens

@Composable
fun MonthCalendarScreen(
    displayedMonth: Int,
    displayedYear: Int,
    monthDays: List<LunarDayInfo>,
    selectedDate: SolarDate,
    selectedDayInfo: LunarDayInfo,
    today: SolarDate,
    weekStartMonday: Boolean,
    onSelectDate: (SolarDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToday: () -> Unit,
    onOpenDayDetail: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AmLichThemeTokens.colors
    var accumulatedDrag by remember { mutableFloatStateOf(0f) }

    val weekdayHeaders = remember(weekStartMonday) {
        if (weekStartMonday) {
            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        } else {
            listOf("CN", "T2", "T3", "T4", "T5", "T6", "T7")
        }
    }

    val leadingEmptyCells = remember(monthDays, weekStartMonday) {
        val firstDow = monthDays.firstOrNull()?.dayOfWeekIndex ?: 0 // 0=CN, 1=T2..6=T7
        if (weekStartMonday) {
            (firstDow + 6) % 7
        } else {
            firstDow
        }
    }

    val isCurrentMonth = displayedMonth == today.month && displayedYear == today.year

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .widthIn(max = 560.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Tháng $displayedMonth, $displayedYear",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            if (!isCurrentMonth || selectedDate != today) {
                Surface(
                    onClick = onGoToday,
                    shape = RoundedCornerShape(50),
                    color = colors.solarCyanSoft,
                    modifier = Modifier.testTag("month_today_button"),
                ) {
                    Text(
                        text = stringResource(R.string.label_today_button),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.solarCyan,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("month_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Month calendar flat card
        FlatGroupCard(
            cornerRadius = 24.dp,
            modifier = Modifier.pointerInput(displayedMonth, displayedYear) {
                detectHorizontalDragGestures(
                    onDragStart = { accumulatedDrag = 0f },
                    onHorizontalDrag = { _, dragAmount -> accumulatedDrag += dragAmount },
                    onDragEnd = {
                        if (accumulatedDrag > 90f) {
                            onPrevMonth()
                        } else if (accumulatedDrag < -90f) {
                            onNextMonth()
                        }
                        accumulatedDrag = 0f
                    },
                )
            },
        ) {
            Column(modifier = Modifier.padding(top = 8.dp, bottom = 14.dp, start = 8.dp, end = 8.dp)) {
                // Month stepper row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onPrevMonth,
                        modifier = Modifier.testTag("prev_month_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = stringResource(R.string.cd_prev_month),
                            tint = colors.textPrimary,
                        )
                    }

                    val firstLunar = monthDays.firstOrNull()?.lunar
                    val lastLunar = monthDays.lastOrNull()?.lunar
                    val lunarSpan = if (firstLunar != null && lastLunar != null) {
                        if (firstLunar.month == lastLunar.month) {
                            "Âm lịch ${firstLunar.monthName(short = false)}"
                        } else {
                            "Âm lịch T${firstLunar.month} – T${lastLunar.month}"
                        }
                    } else {
                        ""
                    }

                    Text(
                        text = lunarSpan,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                    )

                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.testTag("next_month_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = stringResource(R.string.cd_next_month),
                            tint = colors.textPrimary,
                        )
                    }
                }

                // Weekday headers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    weekdayHeaders.forEach { label ->
                        val isSun = label == "CN"
                        Text(
                            text = label,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp,
                            ),
                            color = if (isSun) colors.accentRed else colors.textTertiary,
                        )
                    }
                }

                HairlineDivider(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))

                // Grid rows (6 weeks max)
                val totalCells = leadingEmptyCells + monthDays.size
                val rows = (totalCells + 6) / 7

                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                    ) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val dayIndex = cellIndex - leadingEmptyCells
                            if (dayIndex in monthDays.indices) {
                                val info = monthDays[dayIndex]
                                CalendarDayCell(
                                    info = info,
                                    isToday = info.solar == today,
                                    isSelected = info.solar == selectedDate,
                                    onClick = { onSelectDate(info.solar) },
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(52.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Selected Day Summary Card
        FlatGroupCard(
            cornerRadius = 22.dp,
            modifier = Modifier
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onOpenDayDetail)
                .testTag("selected_day_summary_card"),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MoonPhaseIcon(
                        phaseFraction = selectedDayInfo.moonPhaseFraction,
                        description = stringResource(R.string.cd_moon_phase),
                        modifier = Modifier.size(34.dp),
                        litColor = colors.lunarPurple,
                        shadowColor = colors.surfaceSecondary,
                        ringColor = colors.hairline,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedDayInfo.weekdayName}, ${selectedDayInfo.solar.formatShort()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Âm lịch ${selectedDayInfo.lunar.day} ${selectedDayInfo.lunar.monthName(false)} • ${selectedDayInfo.canChiYear}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = stringResource(R.string.label_view_detail),
                        tint = colors.textTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HairlineDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FlatPill(
                        text = "Ngày ${selectedDayInfo.canChiDay}",
                        containerColor = colors.surfaceSecondary,
                        contentColor = colors.textPrimary,
                    )
                    FlatPill(
                        text = selectedDayInfo.solarTerm,
                        containerColor = colors.surfaceSecondary,
                        contentColor = colors.textSecondary,
                    )
                    if (selectedDayInfo.dayQuality == DayQuality.HOANG_DAO) {
                        FlatPill(
                            text = stringResource(R.string.label_good_day),
                            containerColor = colors.goodJadeSoft,
                            contentColor = colors.goodJade,
                        )
                    }
                }

                if (selectedDayInfo.holidays.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(colors.accentRed),
                        )
                        Text(
                            text = selectedDayInfo.holidays.joinToString(" • ") { it.name },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accentRed,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CalendarDayCell(
    info: LunarDayInfo,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AmLichThemeTokens.colors
    val isSpecialLunar = info.lunar.day == 1 || info.lunar.day == 15
    val hasHoliday = info.holidays.isNotEmpty()

    val circleColor = when {
        isSelected && isToday -> colors.solarCyan
        isSelected -> colors.solarCyanSoft
        isToday -> colors.solarCyanSoft
        else -> Color.Transparent
    }

    val solarTextColor = when {
        isSelected && isToday -> if (colors.isDark) Color.Black else Color.White
        else -> colors.solarCyan
    }

    val lunarTextColor = when {
        isSelected && isToday -> (if (colors.isDark) Color.Black else Color.White).copy(alpha = 0.88f)
        else -> colors.lunarPurple
    }

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(circleColor),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = info.solar.day.toString(),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 13.5.sp,
                    lineHeight = 15.5.sp,
                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
                color = solarTextColor,
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = info.lunar.formatCellLabel(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    fontWeight = if (isSpecialLunar) FontWeight.SemiBold else FontWeight.Normal,
                    fontFeatureSettings = "tnum",
                ),
                color = lunarTextColor,
                maxLines = 1,
            )
        }

        if (hasHoliday && !isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 6.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(colors.accentRed),
            )
        }
    }
}
