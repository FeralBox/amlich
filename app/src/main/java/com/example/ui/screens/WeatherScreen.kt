package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HairlineDivider
import com.example.ui.theme.AmLichThemeTokens
import com.example.weather.DailyForecast
import com.example.weather.WeatherCity
import com.example.weather.WeatherData

@Composable
fun WeatherScreen(
    selectedCity: WeatherCity,
    weather: WeatherData?,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onUseDeviceLocation: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AmLichThemeTokens.colors
    val context = LocalContext.current

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUseDeviceLocation()
        } else {
            Toast.makeText(context, R.string.weather_location_denied, Toast.LENGTH_SHORT).show()
        }
    }

    fun openGoogleWeather() {
        val query = Uri.encode("thời tiết ${selectedCity.name}")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$query"))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Không thể mở trình duyệt", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .widthIn(max = 560.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenCityPicker)
                    .padding(vertical = 6.dp)
                    .testTag("weather_city_picker_button"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = colors.solarCyan,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = selectedCity.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                modifier = Modifier.testTag("weather_location_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "Vị trí hiện tại",
                    tint = colors.solarCyan,
                    modifier = Modifier.size(20.dp),
                )
            }

            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("weather_refresh_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Làm mới thời tiết",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(21.dp),
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("weather_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(21.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isLoading && weather == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 64.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = colors.solarCyan, strokeWidth = 2.5.dp)
            }
        } else if (weather == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = null,
                    tint = colors.textTertiary,
                    modifier = Modifier.size(44.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage ?: stringResource(R.string.weather_error_generic),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(50),
                    color = colors.solarCyanSoft,
                ) {
                    Text(
                        text = "Thử lại",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.solarCyan,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    )
                }
            }
        } else {
            // Borderless Open Hero Temperature Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = weatherIconFor(weather.weatherCode, weather.isDay),
                        contentDescription = weather.conditionText,
                        tint = colors.solarCyan,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${weather.tempC}°",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 72.sp,
                            lineHeight = 76.sp,
                            fontWeight = FontWeight.Light,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.solarCyan,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = weather.conditionText,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cao ${weather.highC}°  •  Thấp ${weather.lowC}°  •  Cập nhật ${weather.updatedAtLabel}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.textTertiary,
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            HairlineDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // Borderless Metrics Row (4 compact items including PM2.5 & AQI)
            Row(modifier = Modifier.fillMaxWidth()) {
                WeatherMetricItem(
                    icon = Icons.Rounded.Thermostat,
                    label = "Cảm giác",
                    value = "${weather.feelsLikeC}°",
                    modifier = Modifier.weight(1f),
                )
                WeatherMetricItem(
                    icon = Icons.Rounded.WaterDrop,
                    label = "Độ ẩm",
                    value = "${weather.humidity}%",
                    modifier = Modifier.weight(1f),
                )
                WeatherMetricItem(
                    icon = Icons.Rounded.Air,
                    label = "Gió",
                    value = "${weather.windKmh} km/h",
                    modifier = Modifier.weight(1f),
                )
                WeatherMetricItem(
                    icon = Icons.Rounded.BlurOn,
                    label = if (weather.aqi != null) "PM2.5 • ${weather.aqiLabelVi}" else "Bụi mịn PM2.5",
                    value = if (weather.pm25 != null) "${weather.pm25Label()} µg/m³" else "—",
                    modifier = Modifier.weight(1.15f),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            HairlineDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // Hourly Forecast Strip
            Text(
                text = "DỰ BÁO THEO GIỜ",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                ),
                color = colors.textTertiary,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(end = 8.dp),
            ) {
                items(weather.hourly) { item ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = item.hourLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Icon(
                            imageVector = weatherIconFor(item.weatherCode, true),
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (item.rainChance > 0) {
                            Text(
                                text = "${item.rainChance}%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.solarCyan,
                            )
                        } else {
                            Spacer(modifier = Modifier.height(11.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${item.tempC}°",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textPrimary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HairlineDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // 7-Day Forecast List
            Text(
                text = "DỰ BÁO 7 NGÀY",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                ),
                color = colors.textTertiary,
                modifier = Modifier.padding(bottom = 6.dp),
            )

            val weekMin = remember(weather.daily) { weather.daily.minOfOrNull { it.minC } ?: 0 }
            val weekMax = remember(weather.daily) { weather.daily.maxOfOrNull { it.maxC } ?: 40 }

            weather.daily.forEachIndexed { index, day ->
                DailyForecastRow(
                    day = day,
                    weekMin = weekMin,
                    weekMax = weekMax,
                )
                if (index < weather.daily.lastIndex) {
                    HairlineDivider()
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Direct shortcut to Google Weather
            Surface(
                onClick = { openGoogleWeather() },
                shape = RoundedCornerShape(14.dp),
                color = colors.solarCyanSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_google_weather_button"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(R.string.weather_open_google),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.solarCyan,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = colors.solarCyan,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun WeatherMetricItem(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = AmLichThemeTokens.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textTertiary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DailyForecastRow(
    day: DailyForecast,
    weekMin: Int,
    weekMax: Int,
) {
    val colors = AmLichThemeTokens.colors
    val span = (weekMax - weekMin).coerceAtLeast(1).toFloat()
    val startFrac = ((day.minC - weekMin) / span).coerceIn(0f, 1f)
    val endFrac = ((day.maxC - weekMin) / span).coerceIn(startFrac, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = day.dayLabel,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
            color = colors.textPrimary,
            modifier = Modifier.width(64.dp),
        )
        Icon(
            imageVector = weatherIconFor(day.weatherCode, true),
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = if (day.rainChance > 0) "${day.rainChance}%" else "",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontFeatureSettings = "tnum",
            ),
            color = colors.solarCyan,
            modifier = Modifier.width(34.dp),
            textAlign = TextAlign.End,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${day.minC}°",
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = colors.textTertiary,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.End,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.surfaceSecondary),
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (startFrac > 0f) {
                    Spacer(modifier = Modifier.weight(startFrac))
                }
                Box(
                    modifier = Modifier
                        .weight((endFrac - startFrac).coerceAtLeast(0.08f))
                        .fillMaxSize()
                        .clip(RoundedCornerShape(50))
                        .background(colors.solarCyan),
                )
                val remaining = (1f - endFrac).coerceAtLeast(0f)
                if (remaining > 0f) {
                    Spacer(modifier = Modifier.weight(remaining))
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${day.maxC}°",
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = colors.textPrimary,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.End,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    searchQuery: String,
    searchResults: List<WeatherCity>,
    selectedCity: WeatherCity,
    onSearchChange: (String) -> Unit,
    onSelectCity: (WeatherCity) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = AmLichThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val displayCities = if (searchQuery.trim().length >= 2) searchResults else WeatherCity.VIETNAM_PRESETS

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
                    text = "Chọn khu vực",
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

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Tìm tỉnh, thành phố...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = colors.textTertiary,
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.solarCyan,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = colors.surfaceSecondary,
                    unfocusedContainerColor = colors.surfaceSecondary,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            displayCities.forEachIndexed { index, city ->
                val isCurrent = city.name == selectedCity.name
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCity(city) }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = city.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (isCurrent) colors.solarCyan else colors.textPrimary,
                        )
                        if (city.region.isNotBlank()) {
                            Text(
                                text = city.region,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textTertiary,
                            )
                        }
                    }
                    if (isCurrent) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colors.solarCyan,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                if (index < displayCities.lastIndex) {
                    HairlineDivider()
                }
            }
        }
    }
}

private fun weatherIconFor(code: Int, isDay: Boolean): ImageVector = when (code) {
    0 -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    1, 2 -> if (isDay) Icons.Rounded.WbCloudy else Icons.Rounded.Cloud
    3, 45, 48 -> Icons.Rounded.Cloud
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Rounded.Grain
    95, 96, 99 -> Icons.Rounded.Thunderstorm
    else -> Icons.Rounded.Cloud
}
