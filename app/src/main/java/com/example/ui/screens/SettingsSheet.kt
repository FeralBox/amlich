package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ThemeMode
import com.example.lunar.LunarDayInfo
import com.example.lunar.UpcomingHoliday
import com.example.ui.components.FlatSegmentedControl
import com.example.ui.components.HairlineDivider
import com.example.ui.theme.AmLichThemeTokens
import com.example.weather.WeatherData
import com.example.widget.LunarWidget5x2Provider
import com.example.widget.LunarWidgetHolidayProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    todayInfo: LunarDayInfo,
    nextHoliday: UpcomingHoliday?,
    weather: WeatherData?,
    widgetOpacity: Int,
    themeMode: ThemeMode,
    weekStartMonday: Boolean,
    onWidgetOpacityChange: (Int) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSetWeekStartMonday: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = AmLichThemeTokens.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val previewAlpha = (widgetOpacity / 100f).coerceIn(0f, 1f)

    fun requestPinWidget(providerClass: Class<*>) {
        val manager = AppWidgetManager.getInstance(context)
        val componentName = ComponentName(context, providerClass)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
            val requested = manager.requestPinAppWidget(componentName, null, null)
            val msg = if (requested) {
                R.string.widget_pin_requested
            } else {
                R.string.widget_pin_unsupported
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(context, R.string.widget_pin_unsupported, Toast.LENGTH_LONG).show()
        }
    }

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
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.label_close),
                        tint = colors.textSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Appearance Section
            Text(
                text = stringResource(R.string.settings_appearance).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                ),
                color = colors.textTertiary,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            FlatSegmentedControl(
                options = listOf(
                    stringResource(R.string.theme_system),
                    stringResource(R.string.theme_light),
                    stringResource(R.string.theme_dark),
                ),
                selectedIndex = when (themeMode) {
                    ThemeMode.SYSTEM -> 0
                    ThemeMode.LIGHT -> 1
                    ThemeMode.DARK -> 2
                },
                onSelect = { idx ->
                    onSelectThemeMode(
                        when (idx) {
                            1 -> ThemeMode.LIGHT
                            2 -> ThemeMode.DARK
                            else -> ThemeMode.SYSTEM
                        }
                    )
                },
                modifier = Modifier.testTag("theme_mode_segment"),
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Week Start Section
            Text(
                text = stringResource(R.string.settings_week_start).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                ),
                color = colors.textTertiary,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            FlatSegmentedControl(
                options = listOf(
                    stringResource(R.string.week_start_monday),
                    stringResource(R.string.week_start_sunday),
                ),
                selectedIndex = if (weekStartMonday) 0 else 1,
                onSelect = { idx -> onSetWeekStartMonday(idx == 0) },
                modifier = Modifier.testTag("week_start_segment"),
            )

            Spacer(modifier = Modifier.height(22.dp))
            HairlineDivider()
            Spacer(modifier = Modifier.height(18.dp))

            // Home Screen Widgets Section + Transparency Slider
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = colors.solarCyan,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.settings_widgets_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                    ),
                    color = colors.textTertiary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.widget_opacity_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Text(
                    text = if (widgetOpacity == 0) "Trong suốt" else "$widgetOpacity%",
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = colors.solarCyan,
                )
            }
            Slider(
                value = widgetOpacity.toFloat(),
                onValueChange = { onWidgetOpacityChange(it.toInt()) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = colors.solarCyan,
                    activeTrackColor = colors.solarCyan,
                    inactiveTrackColor = colors.surfaceSecondary,
                ),
                modifier = Modifier.testTag("widget_opacity_slider"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Wallpaper-style preview backdrop so transparency slider visibly changes widgets
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364))
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 5x2 with Weather
                Widget5x2Preview(info = todayInfo, weather = weather, alpha = previewAlpha)
                WidgetActionFooter(
                    title = stringResource(R.string.widget_5x2_title),
                    desc = stringResource(R.string.widget_5x2_desc),
                    onPin = { requestPinWidget(LunarWidget5x2Provider::class.java) },
                    testTag = "pin_5x2_widget_button",
                )

                // Holiday Countdown
                WidgetHolidayPreview(upcoming = nextHoliday, alpha = previewAlpha)
                WidgetActionFooter(
                    title = stringResource(R.string.widget_holiday_title),
                    desc = stringResource(R.string.widget_holiday_desc),
                    onPin = { requestPinWidget(LunarWidgetHolidayProvider::class.java) },
                    testTag = "pin_holiday_widget_button",
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.widget_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textTertiary,
            )

            Spacer(modifier = Modifier.height(20.dp))
            HairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.settings_about_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.settings_about_desc),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun WidgetActionFooter(
    title: String,
    desc: String,
    onPin: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f),
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            onClick = onPin,
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF22D3EE),
            modifier = Modifier.testTag(testTag),
        ) {
            Text(
                text = stringResource(R.string.widget_add_button),
                style = MaterialTheme.typography.labelLarge,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun Widget5x2Preview(
    info: LunarDayInfo,
    weather: WeatherData?,
    alpha: Float,
) {
    val bgColor = Color(0xFF141418).copy(alpha = alpha)
    val cyan = Color(0xFF22D3EE)
    val secondary = Color.White.copy(alpha = 0.85f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        // Top row: Solar & Lunar dates (no Hoàng đạo, no Tiết khí)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = info.solar.day.toString(),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 31.sp,
                    fontWeight = FontWeight.Light,
                    fontFeatureSettings = "tnum",
                ),
                color = cyan,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = info.weekdayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
                Text(
                    text = "Tháng ${info.solar.month}, ${info.solar.year}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = cyan,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(28.dp)
                    .background(Color.White.copy(alpha = 0.25f)),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Âm ${info.lunar.day} ${info.lunar.monthName(false)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                )
                Text(
                    text = "Năm ${info.canChiYear} • Ngày ${info.canChiDay}",
                    style = MaterialTheme.typography.labelSmall,
                    color = secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(Color.White.copy(alpha = 0.22f)),
        )
        Spacer(modifier = Modifier.height(5.dp))

        // Location + Condition row (snug right below solar/lunar dates)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = cyan,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = weather?.city?.name ?: "Hà Nội",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = weather?.shortSymbol ?: "⛅", fontSize = 11.sp, color = cyan)
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = weather?.conditionText ?: "Mở ứng dụng cập nhật",
                style = MaterialTheme.typography.labelSmall,
                color = secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (weather != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${weather.lowC}°–${weather.highC}°",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = Color.White,
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Weather icon metrics row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Thermostat,
                contentDescription = null,
                tint = cyan,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = weather?.let { "${it.tempC}°" } ?: "--°",
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = cyan,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.WaterDrop,
                contentDescription = null,
                tint = cyan,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = weather?.let { "${it.humidity}%" } ?: "--%",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = Color.White,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.Air,
                contentDescription = null,
                tint = secondary,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = weather?.let { "${it.windKmh} km/h" } ?: "-- km/h",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = secondary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.BlurOn,
                contentDescription = null,
                tint = secondary,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            val dustText = when {
                weather?.pm25 != null && weather.aqi != null -> "PM2.5 ${weather.pm25Label()} • AQI ${weather.aqi}"
                weather?.pm25 != null -> "PM2.5 ${weather.pm25Label()}"
                weather?.aqi != null -> "AQI ${weather.aqi}"
                else -> "PM2.5 —"
            }
            Text(
                text = dustText,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun WidgetHolidayPreview(upcoming: UpcomingHoliday?, alpha: Float) {
    val bgColor = Color(0xFF141418).copy(alpha = alpha)
    val cyan = Color(0xFF22D3EE)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .width(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x3322D3EE))
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = upcoming?.daysRemaining?.toString() ?: "—",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = cyan,
                )
                Text(
                    text = if (upcoming?.daysRemaining == 0) "HÔM NAY" else "NGÀY",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                    color = cyan,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = upcoming?.holiday?.name ?: "Chưa có sự kiện",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    maxLines = 1,
                )
                if (upcoming != null) {
                    Text(
                        text = "Dương ${upcoming.solarDate.formatShort()} • Âm ${upcoming.lunarDate.formatShort()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
