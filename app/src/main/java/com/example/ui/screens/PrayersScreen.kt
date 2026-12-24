package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FamilyMember
import com.example.data.FamilyProfile
import com.example.data.PrayerRepository
import com.example.data.PrayerTemplate
import com.example.lunar.LunarDayInfo
import com.example.lunar.VietnameseLunarCalendar
import com.example.ui.components.FlatGroupCard
import com.example.ui.components.FlatPill
import com.example.ui.components.HairlineDivider
import com.example.ui.theme.AmLichThemeTokens

@Composable
fun PrayersScreen(
    dayInfo: LunarDayInfo,
    profile: FamilyProfile,
    onOpenPrayer: (PrayerTemplate) -> Unit,
    onOpenFamilyEditor: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AmLichThemeTokens.colors
    val categories = PrayerRepository.categories
    var selectedCategory by remember { mutableStateOf("Tất cả") }

    val filteredPrayers = remember(selectedCategory) {
        if (selectedCategory == "Tất cả") {
            PrayerRepository.prayers
        } else {
            PrayerRepository.prayers.filter { it.category == selectedCategory }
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.nav_prayers),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("prayers_settings_button"),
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

        // Family profile summary card
        FlatGroupCard(
            cornerRadius = 22.dp,
            modifier = Modifier
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onOpenFamilyEditor)
                .testTag("family_profile_card"),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.lunarPurpleSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = colors.lunarPurple,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (profile.homeownerName.isNotBlank()) {
                                profile.homeownerName
                            } else {
                                stringResource(R.string.family_profile_title)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val ageText = profile.homeownerLunarAge(dayInfo.lunar.year)?.let { age ->
                            val cc = profile.homeownerCanChi() ?: ""
                            "$age tuổi âm ($cc) • "
                        } ?: ""
                        val subtitle = if (profile.isComplete) {
                            "${ageText}${profile.members.size} thành viên"
                        } else {
                            stringResource(R.string.family_profile_empty_hint)
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    FlatPill(
                        text = if (profile.isComplete) "Sửa" else "Điền",
                        containerColor = colors.solarCyanSoft,
                        contentColor = colors.solarCyan,
                    )
                }

                if (profile.address.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HairlineDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Địa chỉ: ${profile.address}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Category pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
        ) {
            items(categories) { category ->
                val active = category == selectedCategory
                Surface(
                    onClick = { selectedCategory = category },
                    shape = RoundedCornerShape(50),
                    color = if (active) colors.solarCyan else colors.surfaceSecondary,
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) {
                            if (colors.isDark) Color.Black else Color.White
                        } else {
                            colors.textSecondary
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Curated prayer templates list
        FlatGroupCard(cornerRadius = 22.dp) {
            filteredPrayers.forEachIndexed { index, prayer ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPrayer(prayer) }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("prayer_item_${prayer.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = colors.lunarPurple,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prayer.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = prayer.occasion,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.textTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (index < filteredPrayers.lastIndex) {
                    HairlineDivider(startIndent = 46.dp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerReaderSheet(
    prayer: PrayerTemplate,
    dayInfo: LunarDayInfo,
    profile: FamilyProfile,
    onEditFamily: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = AmLichThemeTokens.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var readerFontSize by remember { mutableFloatStateOf(14f) }

    val renderedText = remember(prayer, profile, dayInfo) {
        PrayerRepository.renderPrayer(prayer, profile, dayInfo)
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = prayer.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tự động điền: Âm ${dayInfo.lunar.day} ${dayInfo.lunar.monthName(false)} • ${dayInfo.canChiYear}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.lunarPurple,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_prayer_reader"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.label_close),
                        tint = colors.textSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick toolbar: edit family, font size, copy
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = onEditFamily,
                    shape = RoundedCornerShape(10.dp),
                    color = colors.solarCyanSoft,
                    modifier = Modifier.testTag("reader_edit_family_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = colors.solarCyan,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Gia chủ",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.solarCyan,
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = { readerFontSize = (readerFontSize - 1.5f).coerceAtLeast(11f) }) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = stringResource(R.string.cd_decrease),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = "${readerFontSize.toInt()}sp",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = colors.textSecondary,
                )
                IconButton(onClick = { readerFontSize = (readerFontSize + 1.5f).coerceAtMost(22f) }) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_increase),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }

                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText(prayer.title, renderedText))
                        Toast.makeText(context, R.string.prayer_copied, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("copy_prayer_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.prayer_copy),
                        tint = colors.solarCyan,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlatGroupCard(
                cornerRadius = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                ) {
                    Text(
                        text = renderedText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = readerFontSize.sp,
                            lineHeight = (readerFontSize * 1.55f).sp,
                        ),
                        color = colors.textPrimary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyProfileSheet(
    profile: FamilyProfile,
    currentLunarYear: Int,
    onAutoSave: (FamilyProfile) -> Unit,
    onSave: (FamilyProfile) -> Unit,
    onClearProfile: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = AmLichThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Initialize once so live auto-save updates don't reset cursor/pending inputs
    var homeownerName by remember { mutableStateOf(profile.homeownerName) }
    var homeownerBirthYear by remember { mutableStateOf(profile.homeownerBirthYear) }
    var address by remember { mutableStateOf(profile.address) }
    val members = remember { mutableStateListOf<FamilyMember>().apply { addAll(profile.members) } }

    var newMemberName by remember { mutableStateOf("") }
    var newMemberRelation by remember { mutableStateOf("") }
    var newMemberBirthYear by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }

    fun currentSnapshot(extraMembers: List<FamilyMember> = members.toList()): FamilyProfile =
        FamilyProfile(
            homeownerName = homeownerName.trim(),
            homeownerBirthYear = homeownerBirthYear.trim(),
            address = address.trim(),
            members = extraMembers,
        )

    fun persistNow(extraMembers: List<FamilyMember> = members.toList()) {
        onAutoSave(currentSnapshot(extraMembers))
    }

    val parsedOwnerYear = homeownerBirthYear.trim().toIntOrNull()?.takeIf { it in 1900..2100 }
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.solarCyan,
        unfocusedBorderColor = colors.hairline,
        focusedLabelColor = colors.solarCyan,
        unfocusedLabelColor = colors.textSecondary,
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        cursorColor = colors.solarCyan,
    )

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = stringResource(R.string.family_clear_confirm_title),
                    color = colors.textPrimary,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.family_clear_confirm_desc),
                    color = colors.textSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearProfile()
                    },
                    modifier = Modifier.testTag("confirm_clear_family_button"),
                ) {
                    Text(
                        text = stringResource(R.string.family_clear_confirm_action),
                        color = colors.accentRed,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(
                        text = stringResource(R.string.label_cancel),
                        color = colors.textSecondary,
                    )
                }
            },
        )
    }

    ModalBottomSheet(
        onDismissRequest = {
            persistNow()
            onDismiss()
        },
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
                    text = stringResource(R.string.family_profile_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = {
                    persistNow()
                    onDismiss()
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.label_close),
                        tint = colors.textSecondary,
                    )
                }
            }

            Text(
                text = stringResource(R.string.family_autosave_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.solarCyan,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Homeowner info
            FlatGroupCard(cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = homeownerName,
                        onValueChange = {
                            homeownerName = it
                            persistNow()
                        },
                        label = { Text(stringResource(R.string.family_homeowner_name)) },
                        singleLine = true,
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("homeowner_name_input"),
                    )

                    OutlinedTextField(
                        value = homeownerBirthYear,
                        onValueChange = {
                            homeownerBirthYear = it.filter { ch -> ch.isDigit() }.take(4)
                            persistNow()
                        },
                        label = { Text(stringResource(R.string.family_birth_year)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("homeowner_year_input"),
                    )

                    if (parsedOwnerYear != null) {
                        val lunarAge = (currentLunarYear - parsedOwnerYear + 1).coerceAtLeast(1)
                        val canChi = VietnameseLunarCalendar.getCanChiYear(parsedOwnerYear)
                        Text(
                            text = "Tuổi âm năm $currentLunarYear: $lunarAge tuổi ($canChi)",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.lunarPurple,
                        )
                    }

                    OutlinedTextField(
                        value = address,
                        onValueChange = {
                            address = it
                            persistNow()
                        },
                        label = { Text(stringResource(R.string.family_address)) },
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("homeowner_address_input"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.family_members_title).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                ),
                color = colors.textTertiary,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            )

            // Current members list
            if (members.isNotEmpty()) {
                FlatGroupCard(cornerRadius = 20.dp) {
                    members.forEachIndexed { index, member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val relPrefix = if (member.relation.isNotBlank()) "${member.relation}: " else ""
                                Text(
                                    text = "$relPrefix${member.name}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "Sinh ${member.birthYear} (${member.canChiYear()}) • ${member.lunarAge(currentLunarYear)} tuổi âm",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.lunarPurple,
                                )
                            }
                            IconButton(
                                onClick = {
                                    members.removeAt(index)
                                    persistNow()
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Xóa thành viên",
                                    tint = colors.accentRed,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (index < members.lastIndex) {
                            HairlineDivider(startIndent = 16.dp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Add new member form
            FlatGroupCard(cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.family_add_member),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newMemberRelation,
                            onValueChange = { newMemberRelation = it },
                            label = { Text("Quan hệ") },
                            placeholder = { Text("Vợ, Con...") },
                            singleLine = true,
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.42f),
                        )
                        OutlinedTextField(
                            value = newMemberBirthYear,
                            onValueChange = { newMemberBirthYear = it.filter { ch -> ch.isDigit() }.take(4) },
                            label = { Text("Năm sinh") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = textFieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.58f),
                        )
                    }
                    OutlinedTextField(
                        value = newMemberName,
                        onValueChange = { newMemberName = it },
                        label = { Text("Họ và tên thành viên") },
                        singleLine = true,
                        colors = textFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Surface(
                        onClick = {
                            val name = newMemberName.trim()
                            val yr = newMemberBirthYear.trim().toIntOrNull()
                            if (name.isNotEmpty() && yr != null && yr in 1900..2100) {
                                members.add(
                                    FamilyMember(
                                        id = System.nanoTime().toString(),
                                        name = name,
                                        relation = newMemberRelation.trim(),
                                        birthYear = yr,
                                    )
                                )
                                newMemberName = ""
                                newMemberRelation = ""
                                newMemberBirthYear = ""
                                persistNow()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = colors.lunarPurpleSoft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_member_button"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = colors.lunarPurple,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Thêm thành viên",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.lunarPurple,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Save button
            Surface(
                onClick = {
                    val autoAddedMembers = members.toMutableList()
                    val pendingName = newMemberName.trim()
                    val pendingYear = newMemberBirthYear.trim().toIntOrNull()
                    if (pendingName.isNotEmpty() && pendingYear != null && pendingYear in 1900..2100) {
                        autoAddedMembers.add(
                            FamilyMember(
                                id = System.nanoTime().toString(),
                                name = pendingName,
                                relation = newMemberRelation.trim(),
                                birthYear = pendingYear,
                            )
                        )
                    }
                    onSave(
                        FamilyProfile(
                            homeownerName = homeownerName.trim(),
                            homeownerBirthYear = homeownerBirthYear.trim(),
                            address = address.trim(),
                            members = autoAddedMembers,
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                color = colors.solarCyan,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_family_profile_button"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.family_save),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (colors.isDark) Color.Black else Color.White,
                    )
                }
            }

            if (homeownerName.isNotBlank() || homeownerBirthYear.isNotBlank() || address.isNotBlank() || members.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = { showClearDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.accentRedSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_family_profile_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = colors.accentRed,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.family_clear_all),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accentRed,
                        )
                    }
                }
            }
        }
    }
}
