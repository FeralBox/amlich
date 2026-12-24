package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.lunar.DayQuality
import com.example.lunar.LunarDayInfo
import com.example.ui.components.FlatGroupCard
import com.example.ui.components.FlatPill
import com.example.ui.components.HairlineDivider
import com.example.ui.components.MoonPhaseIcon
import com.example.ui.theme.AmLichThemeTokens

@Composable
fun TodayScreen(
    dayInfo: LunarDayInfo,
    isToday: Boolean,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onGoToday: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AmLichThemeTokens.colors
    var accumulatedDrag by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .widthIn(max = 560.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tháng ${dayInfo.solar.month}, ${dayInfo.solar.year}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (!isToday) {
                Surface(
                    onClick = onGoToday,
                    shape = RoundedCornerShape(50),
                    color = colors.solarCyanSoft,
                    modifier = Modifier.testTag("today_jump_button"),
                ) {
                    Text(
                        text = stringResource(R.string.label_today_button),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.solarCyan,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("settings_button"),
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

        // Main Hero Tear-Off Flat Card (supports horizontal swipe)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(dayInfo.julianDay) {
                    detectHorizontalDragGestures(
                        onDragStart = { accumulatedDrag = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            accumulatedDrag += dragAmount
                        },
                        onDragEnd = {
                            if (accumulatedDrag > 90f) {
                                onPrevDay()
                            } else if (accumulatedDrag < -90f) {
                                onNextDay()
                            }
                            accumulatedDrag = 0f
                        },
                    )
                },
        ) {
            AnimatedContent(
                targetState = dayInfo,
                transitionSpec = {
                    if (targetState.julianDay >= initialState.julianDay) {
                        (slideInHorizontally { it / 6 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 6 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 6 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 6 } + fadeOut())
                    }
                },
                label = "day_hero_transition",
            ) { info ->
                HeroDateCard(
                    info = info,
                    isToday = isToday,
                    onPrevDay = onPrevDay,
                    onNextDay = onNextDay,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Can Chi Trio Card
        FlatGroupCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CanChiColumn(
                    label = stringResource(R.string.label_year_prefix),
                    value = dayInfo.canChiYear,
                    subValue = dayInfo.zodiacAnimal,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(0.5.dp)
                        .height(40.dp)
                        .background(colors.hairline),
                )
                CanChiColumn(
                    label = stringResource(R.string.label_month_prefix),
                    value = dayInfo.canChiMonth,
                    subValue = dayInfo.lunar.monthName(short = false),
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(0.5.dp)
                        .height(40.dp)
                        .background(colors.hairline),
                )
                CanChiColumn(
                    label = stringResource(R.string.label_day_prefix),
                    value = dayInfo.canChiDay,
                    subValue = "Giờ ${dayInfo.canChiHour}",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Solar Term & Day Quality Info Card
        FlatGroupCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.label_solar_term),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (dayInfo.solarTermIsToday) {
                        FlatPill(
                            text = "Khởi tiết",
                            containerColor = colors.amberSoft,
                            contentColor = colors.amber,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = dayInfo.solarTerm,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                }
            }

            HairlineDivider(startIndent = 44.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Sao chiếu ngày",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dayInfo.dayStarName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val (bg, fg, label) = when (dayInfo.dayQuality) {
                        DayQuality.HOANG_DAO -> Triple(
                            colors.goodJadeSoft,
                            colors.goodJade,
                            stringResource(R.string.label_good_day),
                        )
                        DayQuality.HAC_DAO -> Triple(
                            colors.surfaceSecondary,
                            colors.textSecondary,
                            stringResource(R.string.label_bad_day),
                        )
                        DayQuality.NORMAL -> Triple(
                            colors.surfaceSecondary,
                            colors.textSecondary,
                            stringResource(R.string.label_normal_day),
                        )
                    }
                    FlatPill(text = label, containerColor = bg, contentColor = fg)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Auspicious Hours (Giờ Hoàng Đạo) Card
        FlatGroupCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.label_good_hours),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    dayInfo.auspiciousHours.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowItems.forEach { hour ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surfaceSecondary)
                                        .padding(vertical = 10.dp, horizontal = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = hour.chiName,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                            color = colors.textPrimary,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = hour.timeRange,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = colors.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Minimalist Daily Wisdom Card
        FlatGroupCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Rounded.FormatQuote,
                    contentDescription = null,
                    tint = colors.accentRed.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = dayInfo.quote,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic,
                        lineHeight = 22.sp,
                    ),
                    color = colors.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun HeroDateCard(
    info: LunarDayInfo,
    isToday: Boolean,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
) {
    val colors = AmLichThemeTokens.colors
    val isSunday = info.dayOfWeekIndex == 0
    val isSpecialLunar = info.lunar.day == 1 || info.lunar.day == 15

    FlatGroupCard(cornerRadius = 26.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 22.dp, start = 8.dp, end = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Weekday eyebrow + subtle special day dot
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = info.weekdayName.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = if (isSunday) colors.accentRed else colors.textSecondary,
                )
                if (info.holidays.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    FlatPill(
                        text = info.holidays.first().name,
                        containerColor = colors.accentRedSoft,
                        contentColor = colors.accentRed,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Huge solar day in Solar Cyan flanked by crisp prev/next chevrons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onPrevDay,
                    modifier = Modifier.testTag("prev_day_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = stringResource(R.string.cd_prev_day),
                        tint = colors.textTertiary,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Text(
                    text = info.solar.day.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 93.6.sp,
                        lineHeight = 97.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-4.0).sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.solarCyan,
                    textAlign = TextAlign.Center,
                )

                IconButton(
                    onClick = onNextDay,
                    modifier = Modifier.testTag("next_day_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = stringResource(R.string.cd_next_day),
                        tint = colors.textTertiary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HairlineDivider(modifier = Modifier.padding(horizontal = 16.dp))

            Spacer(modifier = Modifier.height(18.dp))

            // Lunar Date in Soft Purple & Moon Phase row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.label_lunar_prefix).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                            ),
                            color = colors.lunarPurple,
                        )
                        if (isSpecialLunar) {
                            Spacer(modifier = Modifier.width(6.dp))
                            FlatPill(
                                text = if (info.lunar.day == 1) {
                                    stringResource(R.string.label_first_day)
                                } else {
                                    stringResource(R.string.label_full_moon)
                                },
                                containerColor = colors.lunarPurpleSoft,
                                contentColor = colors.lunarPurple,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = info.lunar.day.toString(),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.lunarPurple,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = info.lunar.monthName(short = false),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium,
                            ),
                            color = colors.lunarPurple.copy(alpha = 0.85f),
                            modifier = Modifier.padding(bottom = 7.dp),
                        )
                    }

                    Text(
                        text = "Năm ${info.canChiYear}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textTertiary,
                    )
                }

                // Minimalist flat Moon Phase Disc
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 12.dp),
                ) {
                    MoonPhaseIcon(
                        phaseFraction = info.moonPhaseFraction,
                        description = stringResource(R.string.cd_moon_phase) + ": " + info.moonPhaseName,
                        modifier = Modifier.size(44.dp),
                        litColor = colors.lunarPurple,
                        shadowColor = colors.surfaceSecondary,
                        ringColor = colors.hairline,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = info.moonPhaseName,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CanChiColumn(
    label: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier,
) {
    val colors = AmLichThemeTokens.colors
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = colors.textTertiary,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subValue,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
