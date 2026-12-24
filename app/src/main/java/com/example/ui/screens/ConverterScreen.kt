package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.lunar.SolarDate
import com.example.lunar.UpcomingHoliday
import com.example.ui.ConverterState
import com.example.ui.components.FlatGroupCard
import com.example.ui.components.FlatPill
import com.example.ui.components.FlatSegmentedControl
import com.example.ui.components.HairlineDivider
import com.example.ui.theme.AmLichThemeTokens

@Composable
fun ConverterScreen(
    converter: ConverterState,
    upcomingHolidays: List<UpcomingHoliday>,
    onToggleMode: (Boolean) -> Unit,
    onStepDay: (Int) -> Unit,
    onStepMonth: (Int) -> Unit,
    onStepYear: (Int) -> Unit,
    onToggleLeap: (Boolean) -> Unit,
    onJumpToDate: (SolarDate) -> Unit,
    onOpenAddEvent: () -> Unit,
    onDeleteCustomEvent: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AmLichThemeTokens.colors
    val resultInfo = converter.resultSolarInfo
    val leapMonth = converter.leapMonthInSelectedYear
    var eventPendingDelete by remember { mutableStateOf<UpcomingHoliday?>(null) }

    eventPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { eventPendingDelete = null },
            containerColor = colors.surface,
            title = {
                Text(
                    text = stringResource(R.string.custom_event_delete_title),
                    color = colors.textPrimary,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.custom_event_delete_desc, target.holiday.name),
                    color = colors.textSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        target.holiday.customEventId?.let(onDeleteCustomEvent)
                        eventPendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_custom_event_button"),
                ) {
                    Text(
                        text = stringResource(R.string.custom_event_delete_action),
                        color = colors.accentRed,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { eventPendingDelete = null }) {
                    Text(
                        text = stringResource(R.string.label_cancel),
                        color = colors.textSecondary,
                    )
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .widthIn(max = 560.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.nav_convert),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("converter_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        FlatSegmentedControl(
            options = listOf(
                stringResource(R.string.convert_solar_to_lunar),
                stringResource(R.string.convert_lunar_to_solar),
            ),
            selectedIndex = if (converter.solarToLunar) 0 else 1,
            onSelect = { index -> onToggleMode(index == 0) },
            modifier = Modifier.testTag("converter_mode_segment"),
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Input Steppers Card
        FlatGroupCard(cornerRadius = 22.dp) {
            StepperRow(
                label = stringResource(R.string.label_day_prefix),
                value = converter.inputDay.toString(),
                onDecrease = { onStepDay(-1) },
                onIncrease = { onStepDay(1) },
                testTagPrefix = "converter_day",
            )
            HairlineDivider(startIndent = 18.dp)
            StepperRow(
                label = stringResource(R.string.label_month_prefix),
                value = converter.inputMonth.toString(),
                onDecrease = { onStepMonth(-1) },
                onIncrease = { onStepMonth(1) },
                testTagPrefix = "converter_month",
            )
            HairlineDivider(startIndent = 18.dp)
            StepperRow(
                label = stringResource(R.string.label_year_prefix),
                value = converter.inputYear.toString(),
                onDecrease = { onStepYear(-1) },
                onIncrease = { onStepYear(1) },
                testTagPrefix = "converter_year",
            )

            if (!converter.solarToLunar && leapMonth == converter.inputMonth) {
                HairlineDivider(startIndent = 18.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.convert_leap_toggle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Năm ${converter.inputYear} có tháng $leapMonth nhuận",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                    Switch(
                        checked = converter.inputIsLeap,
                        onCheckedChange = onToggleLeap,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.accentRed,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = colors.hairline,
                        ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Live Conversion Result Card
        FlatGroupCard(cornerRadius = 22.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Text(
                    text = stringResource(R.string.convert_result_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                    ),
                    color = colors.textTertiary,
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (resultInfo == null) {
                    Text(
                        text = stringResource(R.string.invalid_lunar_date),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.accentRed,
                    )
                } else {
                    if (converter.solarToLunar) {
                        Text(
                            text = "${resultInfo.lunar.day} ${resultInfo.lunar.monthName(false)}, ${resultInfo.lunar.year}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.lunarPurple,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${resultInfo.weekdayName} • Năm ${resultInfo.canChiYear} • Ngày ${resultInfo.canChiDay}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    } else {
                        Text(
                            text = "${resultInfo.solar.day} tháng ${resultInfo.solar.month}, ${resultInfo.solar.year}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.solarCyan,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${resultInfo.weekdayName} • Tiết ${resultInfo.solarTerm} • Ngày ${resultInfo.canChiDay}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        onClick = { onJumpToDate(resultInfo.solar) },
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("converter_jump_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.convert_jump_to_day),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Upcoming Vietnamese Holidays + Custom Recurring Events
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.upcoming_holidays_title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Surface(
                onClick = onOpenAddEvent,
                shape = RoundedCornerShape(50),
                color = colors.solarCyanSoft,
                modifier = Modifier.testTag("add_custom_event_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = colors.solarCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.custom_event_add_button),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.solarCyan,
                    )
                }
            }
        }

        FlatGroupCard(cornerRadius = 22.dp) {
            upcomingHolidays.forEachIndexed { index, item ->
                UpcomingHolidayRow(
                    item = item,
                    onClick = { onJumpToDate(item.solarDate) },
                    onDeleteClick = if (item.holiday.isCustom) {
                        { eventPendingDelete = item }
                    } else {
                        null
                    },
                )
                if (index < upcomingHolidays.lastIndex) {
                    HairlineDivider(startIndent = 34.dp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    testTagPrefix: String,
) {
    val colors = AmLichThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            modifier = Modifier.weight(1f),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onDecrease,
                modifier = Modifier.testTag("${testTagPrefix}_dec"),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceSecondary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = stringResource(R.string.cd_decrease) + " " + label,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.textPrimary,
                modifier = Modifier.widthIn(min = 52.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )

            IconButton(
                onClick = onIncrease,
                modifier = Modifier.testTag("${testTagPrefix}_inc"),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceSecondary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_increase) + " " + label,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingHolidayRow(
    item: UpcomingHoliday,
    onClick: () -> Unit,
    onDeleteClick: (() -> Unit)? = null,
) {
    val colors = AmLichThemeTokens.colors
    val countdownText = when (item.daysRemaining) {
        0 -> stringResource(R.string.holiday_today)
        1 -> stringResource(R.string.holiday_tomorrow)
        else -> stringResource(R.string.holiday_in_days, item.daysRemaining)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                start = 16.dp,
                end = if (onDeleteClick != null) 4.dp else 16.dp,
                top = 12.dp,
                bottom = 12.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(
                    when {
                        item.holiday.isCustom -> colors.solarCyan
                        item.holiday.isMajor -> colors.accentRed
                        else -> colors.textTertiary
                    }
                ),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.holiday.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (item.holiday.isCustom) {
                    Spacer(modifier = Modifier.width(6.dp))
                    FlatPill(
                        text = stringResource(R.string.custom_event_badge),
                        containerColor = colors.solarCyanSoft,
                        contentColor = colors.solarCyan,
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            val dateSummary = if (item.holiday.isLunar) {
                "Âm ${item.lunarDate.formatShort()} • Dương ${item.solarDate.formatShort()}"
            } else {
                "Dương ${item.solarDate.formatShort()} • Âm ${item.lunarDate.formatShort()}"
            }
            val subText = if (item.holiday.note.isNotBlank()) {
                "$dateSummary • ${item.holiday.note}"
            } else {
                dateSummary
            }
            Text(
                text = subText,
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        FlatPill(
            text = countdownText,
            containerColor = if (item.daysRemaining <= 7) colors.accentRedSoft else colors.surfaceSecondary,
            contentColor = if (item.daysRemaining <= 7) colors.accentRed else colors.textSecondary,
        )
        if (onDeleteClick != null) {
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.testTag("delete_custom_event_${item.holiday.customEventId ?: ""}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.custom_event_delete_action),
                    tint = colors.accentRed,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomEventSheet(
    defaultDay: Int,
    defaultMonth: Int,
    onSave: (name: String, day: Int, month: Int, isLunar: Boolean, note: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = AmLichThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var isLunar by remember { mutableStateOf(false) }
    var day by remember { mutableIntStateOf(defaultDay.coerceIn(1, 31)) }
    var month by remember { mutableIntStateOf(defaultMonth.coerceIn(1, 12)) }
    var nameError by remember { mutableStateOf(false) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.solarCyan,
        unfocusedBorderColor = colors.hairline,
        focusedLabelColor = colors.solarCyan,
        unfocusedLabelColor = colors.textSecondary,
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        cursorColor = colors.solarCyan,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.background,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.custom_event_sheet_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.label_close),
                        tint = colors.textSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (nameError && it.isNotBlank()) nameError = false
                },
                label = { Text(stringResource(R.string.custom_event_name_label)) },
                singleLine = true,
                isError = nameError,
                colors = textFieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_event_name_input"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            FlatSegmentedControl(
                options = listOf(
                    stringResource(R.string.custom_event_type_solar),
                    stringResource(R.string.custom_event_type_lunar),
                ),
                selectedIndex = if (isLunar) 1 else 0,
                onSelect = { idx ->
                    val nextLunar = idx == 1
                    isLunar = nextLunar
                    val maxD = if (nextLunar) 30 else 31
                    if (day > maxD) day = maxD
                },
                modifier = Modifier.testTag("custom_event_calendar_type"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlatGroupCard(cornerRadius = 20.dp) {
                val maxDay = if (isLunar) 30 else 31
                StepperRow(
                    label = stringResource(R.string.label_day_prefix),
                    value = day.toString(),
                    onDecrease = { day = ((day - 2 + maxDay) % maxDay) + 1 },
                    onIncrease = { day = (day % maxDay) + 1 },
                    testTagPrefix = "custom_event_day",
                )
                HairlineDivider(startIndent = 18.dp)
                StepperRow(
                    label = stringResource(R.string.label_month_prefix),
                    value = month.toString(),
                    onDecrease = { month = ((month - 2 + 12) % 12) + 1 },
                    onIncrease = { month = (month % 12) + 1 },
                    testTagPrefix = "custom_event_month",
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.custom_event_note_label)) },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_event_note_input"),
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        nameError = true
                    } else {
                        onSave(trimmed, day, month, isLunar, note.trim())
                    }
                },
                shape = RoundedCornerShape(14.dp),
                color = colors.solarCyan,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_custom_event_button"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.custom_event_save),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (colors.isDark) Color.Black else Color.White,
                    )
                }
            }
        }
    }
}
