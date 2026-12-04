package com.willio.jeanvilma.fishshopping.ui.hud

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.AchievementView
import com.willio.jeanvilma.fishshopping.core.sim.TelemetryRatesView
import com.willio.jeanvilma.fishshopping.core.store.StoreListing
import com.willio.jeanvilma.fishshopping.persistence.GameSettings
import com.willio.jeanvilma.fishshopping.persistence.JoystickSide
import com.willio.jeanvilma.fishshopping.persistence.QualityPreset
import com.willio.jeanvilma.fishshopping.persistence.SaveStatusView
import com.willio.jeanvilma.fishshopping.persistence.ThemePreference
import com.willio.jeanvilma.fishshopping.ui.ControlQa
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette

/** Next remaining screen — Settings full shell matching harbor shell pattern. */
@Composable
internal fun SettingsPanel(
    settings: GameSettings,
    cloudAvailable: Boolean,
    saveStatus: SaveStatusView,
    achievements: List<AchievementView>,
    unlockedAchievementsCount: Int,
    coins: Long = 0L,
    onMuted: (Boolean) -> Unit,
    onMusicVolume: (Float) -> Unit,
    onSfxVolume: (Float) -> Unit,
    onHaptics: (Boolean) -> Unit,
    onQuality: (QualityPreset) -> Unit,
    onJoystickSide: (JoystickSide) -> Unit,
    onJoystickScale: (Float) -> Unit,
    onTapToMove: (Boolean) -> Unit,
    onCloudSync: (Boolean) -> Unit,
    onAnalyticsConsent: (Boolean) -> Unit,
    onDailyGoalReminders: (Boolean) -> Unit,
    onBalanceStrip: (Boolean) -> Unit,
    onReducedMotion: (Boolean) -> Unit,
    onCaptions: (Boolean) -> Unit,
    onHudTextScale: (Float) -> Unit,
    onShapeCues: (Boolean) -> Unit,
    onTimingAssist: (Boolean) -> Unit,
    onAccessibilityPreset: () -> Unit,
    onLocale: (String) -> Unit,
    onThemePreference: (ThemePreference) -> Unit,
    telemetryRates: TelemetryRatesView,
    analyticsAlertActive: Boolean,
    onExportTelemetry: () -> String?,
    onExportBalance: () -> String?,
    onExportAnalyticsDashboard: () -> String,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
) {
    val p = LocalHarborPalette.current
    val context = LocalContext.current
    var exportNote by remember { mutableStateOf<String?>(null) }
    var showLicenses by remember { mutableStateOf(false) }
    var showAchievements by remember { mutableStateOf(false) }

    if (showAchievements) {
        AchievementsPanel(
            achievements = achievements,
            unlockedCount = unlockedAchievementsCount,
            onClose = { showAchievements = false },
        )
        return
    }
    if (showLicenses) {
        LicensesPanel(onClose = { showLicenses = false })
        return
    }

    Surface(
        Modifier
            .fillMaxSize()
            .a11yPane("settings.title")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("settings.title"),
                coins = coins,
                onBack = onClose,
                onMenu = onMenu,
            )
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = FsShell.ScreenPadH)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SettingsSection(
                    title = UiStrings.t("settings.language"),
                    hint = UiStrings.t("settings.languageHint"),
                    modifier = Modifier.semantics { contentDescription = UiStrings.t("a11y.languageGroup") },
                ) {
                    SettingsChipRow {
                        for (loc in listOf("en", "es", "pt", "fr", "ht", "it", "ca", "ru")) {
                            val labelKey = when (loc) {
                                "es" -> "settings.languageEs"
                                "pt" -> "settings.languagePt"
                                "fr" -> "settings.languageFr"
                                "ht" -> "settings.languageHt"
                                "it" -> "settings.languageIt"
                                "ca" -> "settings.languageCa"
                                "ru" -> "settings.languageRu"
                                else -> "settings.languageEn"
                            }
                            SettingsChip(
                                label = UiStrings.t(labelKey),
                                selected = settings.locale == loc,
                                onClick = { onLocale(loc) },
                            )
                        }
                    }
                }

                SettingsSection(
                    title = UiStrings.t("settings.theme"),
                    hint = UiStrings.t("settings.themeHint"),
                    modifier = Modifier.semantics { contentDescription = UiStrings.t("a11y.themeGroup") },
                ) {
                    SettingsChipRow {
                        for (pref in listOf(ThemePreference.SYSTEM, ThemePreference.LIGHT, ThemePreference.DARK)) {
                            val labelKey = when (pref) {
                                ThemePreference.LIGHT -> "settings.themeLight"
                                ThemePreference.DARK -> "settings.themeDark"
                                else -> "settings.themeSystem"
                            }
                            SettingsChip(
                                label = UiStrings.t(labelKey),
                                selected = settings.themePreference == pref,
                                onClick = { onThemePreference(pref) },
                            )
                        }
                    }
                }

                SettingsSection(title = UiStrings.t("settings.music")) {
                    SettingsToggle(
                        title = UiStrings.t("settings.mute"),
                        hint = UiStrings.t("settings.muteHint"),
                        checked = settings.muted,
                        onCheckedChange = onMuted,
                    )
                    Text(UiStrings.t("settings.music"), style = MaterialTheme.typography.labelLarge, color = p.muted)
                    SettingsChipRow {
                        GameSettings.VOLUME_OPTIONS.forEach { step ->
                            SettingsChip(
                                label = volumeLabel(step),
                                selected = settings.musicVolume == step,
                                onClick = { onMusicVolume(step) },
                            )
                        }
                    }
                    Text(UiStrings.t("settings.sfx"), style = MaterialTheme.typography.labelLarge, color = p.muted)
                    SettingsChipRow {
                        GameSettings.VOLUME_OPTIONS.forEach { step ->
                            SettingsChip(
                                label = volumeLabel(step),
                                selected = settings.sfxVolume == step,
                                onClick = { onSfxVolume(step) },
                            )
                        }
                    }
                    SettingsToggle(
                        title = UiStrings.t("settings.haptics"),
                        hint = UiStrings.t("settings.hapticsHint"),
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onHaptics,
                    )
                }

                SettingsSection(
                    title = UiStrings.t("settings.quality"),
                    hint = UiStrings.t("settings.qualityHint"),
                ) {
                    SettingsChipRow {
                        QualityPreset.entries.forEach { preset ->
                            val label = when (preset) {
                                QualityPreset.LOW -> UiStrings.t("settings.volumeLow")
                                QualityPreset.MEDIUM -> UiStrings.t("settings.volumeMed")
                                QualityPreset.HIGH -> UiStrings.t("settings.volumeHigh")
                            }
                            SettingsChip(
                                label = label,
                                selected = settings.quality == preset,
                                onClick = { onQuality(preset) },
                            )
                        }
                    }
                }

                SettingsSection(title = UiStrings.t("settings.controls")) {
                    Text(UiStrings.t("settings.joystickSide"), style = MaterialTheme.typography.labelLarge, color = p.muted)
                    SettingsChipRow {
                        JoystickSide.entries.forEach { side ->
                            SettingsChip(
                                label = if (side == JoystickSide.LEFT) "Left" else "Right",
                                selected = settings.joystickSide == side,
                                onClick = { onJoystickSide(side) },
                            )
                        }
                    }
                    Text(UiStrings.t("settings.joystickSize"), style = MaterialTheme.typography.labelLarge, color = p.muted)
                    SettingsChipRow {
                        GameSettings.SCALE_OPTIONS.forEach { scale ->
                            val label = when (scale) {
                                0.75f -> "S"
                                1.25f -> "L"
                                else -> "M"
                            }
                            SettingsChip(
                                label = label,
                                selected = settings.joystickScale == scale,
                                onClick = { onJoystickScale(scale) },
                            )
                        }
                    }
                    SettingsToggle(
                        title = UiStrings.t("settings.tapToMove"),
                        hint = UiStrings.t("settings.tapToMoveHint"),
                        checked = settings.tapToMove,
                        onCheckedChange = onTapToMove,
                    )
                    Text(
                        ControlQa.controlsHelpLine(),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                    )
                }

                SettingsSection(title = UiStrings.t("settings.progress")) {
                    SettingsToggle(
                        title = if (saveStatus.cloudPendingUpload) "Cloud sync · pending" else "Cloud sync",
                        hint = buildString {
                            append(
                                if (cloudAvailable) {
                                    "Optional anonymous link. Newest checksummed save wins; local play works with this off."
                                } else {
                                    "Optional. Add fish.firebase.* to local.properties (see local.properties.example). Local saves still work offline."
                                },
                            )
                            if (saveStatus.cloudPendingUpload) append(" Pending upload will retry when online.")
                        },
                        checked = settings.cloudSyncEnabled,
                        onCheckedChange = onCloudSync,
                    )
                    SettingsToggle(
                        title = if (settings.analyticsConsent && analyticsAlertActive) "Analytics · alert" else "Analytics",
                        hint = buildString {
                            append(
                                "Privacy-safe events only (tutorial, first sale, harbors, offline, save recovery, frame timing, sessions). Never includes account ids, bag contents, or full saves.",
                            )
                            if (settings.analyticsConsent && analyticsAlertActive) {
                                append(" Stability alert: crash-free session rate below 99%.")
                            }
                        },
                        checked = settings.analyticsConsent,
                        onCheckedChange = onAnalyticsConsent,
                    )
                    SettingsToggle(
                        title = UiStrings.t("settings.dailyReminders"),
                        hint = UiStrings.t("settings.dailyRemindersHint"),
                        checked = settings.dailyGoalRemindersEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                com.willio.jeanvilma.fishshopping.push.DailyGoalReminderNotifier.ensureChannel(context)
                                if (android.os.Build.VERSION.SDK_INT >= 33) {
                                    val act = context as? android.app.Activity
                                    if (act != null &&
                                        androidx.core.content.ContextCompat.checkSelfPermission(
                                            act,
                                            android.Manifest.permission.POST_NOTIFICATIONS,
                                        ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                    ) {
                                        androidx.core.app.ActivityCompat.requestPermissions(
                                            act,
                                            arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                                            1818,
                                        )
                                    }
                                }
                            }
                            onDailyGoalReminders(enabled)
                        },
                    )
                    Text(UiStrings.t("settings.saveStatus"), fontWeight = FontWeight.SemiBold, color = p.ink)
                    Text(
                        buildString {
                            append(if (saveStatus.persistent) "Local slots: latest + previous backup." else "Memory-only (storage unavailable).")
                            append(" ")
                            append(saveStatus.lastSavedLabel)
                            append(
                                when {
                                    !saveStatus.cloudEnabled -> " · Cloud off"
                                    !saveStatus.cloudAvailable -> " · Cloud on, keys missing"
                                    saveStatus.cloudLinked && saveStatus.cloudPendingUpload ->
                                        " · Cloud linked · pending upload"
                                    saveStatus.cloudLinked -> " · Cloud linked"
                                    else -> " · Cloud on, linking…"
                                },
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                    )
                }

                SettingsSection(
                    title = UiStrings.t("settings.a11yPreset"),
                    hint = UiStrings.t("settings.a11yHint"),
                ) {
                    OutlinedButton(
                        onClick = onAccessibilityPreset,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text(UiStrings.t("settings.a11yPreset")) }
                    SettingsToggle(
                        title = UiStrings.t("settings.reducedMotion"),
                        hint = UiStrings.t("settings.reducedMotionHint"),
                        checked = settings.reducedMotion,
                        onCheckedChange = onReducedMotion,
                    )
                    SettingsToggle(
                        title = UiStrings.t("settings.captions"),
                        hint = UiStrings.t("settings.captionsHint"),
                        checked = settings.captionsEnabled,
                        onCheckedChange = onCaptions,
                    )
                    Text(UiStrings.t("settings.hudTextSize"), style = MaterialTheme.typography.labelLarge, color = p.muted)
                    SettingsChipRow {
                        GameSettings.HUD_TEXT_SCALE_OPTIONS.forEach { step ->
                            val label = when (step) {
                                1.15f -> "Med"
                                1.3f -> "Large"
                                else -> "Default"
                            }
                            SettingsChip(
                                label = label,
                                selected = settings.hudTextScale == step,
                                onClick = { onHudTextScale(step) },
                            )
                        }
                    }
                    SettingsToggle(
                        title = UiStrings.t("settings.shapeCues"),
                        hint = UiStrings.t("settings.shapeCuesHint"),
                        checked = settings.shapeCues,
                        onCheckedChange = onShapeCues,
                    )
                    SettingsToggle(
                        title = UiStrings.t("settings.timingMeter"),
                        hint = UiStrings.t("settings.timingMeterHint"),
                        checked = settings.timingAssist,
                        onCheckedChange = onTimingAssist,
                    )
                    SettingsToggle(
                        title = UiStrings.t("settings.balanceStrip"),
                        hint = UiStrings.t("settings.balanceStripHint"),
                        checked = settings.showBalanceStrip,
                        onCheckedChange = onBalanceStrip,
                    )
                }

                SettingsSection(
                    title = UiStrings.t("settings.telemetry"),
                    hint = UiStrings.t("settings.telemetryHint"),
                ) {
                    Text(
                        buildString {
                            append("Abandon ${telemetryRates.abandonPermille / 10}%")
                            append(" · Wage ${telemetryRates.wageRatioPermille / 10}%")
                            val top = telemetryRates.topSpecies.firstOrNull()
                            if (top != null) append(" · Top ${top.name} ${top.sharePermille / 10}%")
                            else append(" · No catches yet")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = p.action,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val json = onExportTelemetry()
                                exportNote = if (json != null) {
                                    copyTextToClipboard(context, "Fish Shopping telemetry", json)
                                    "Play stats copied"
                                } else {
                                    "Start a harbor to export play stats"
                                }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) { Text(UiStrings.t("settings.copyStats")) }
                        OutlinedButton(
                            onClick = {
                                val json = onExportBalance()
                                exportNote = if (json != null) {
                                    copyTextToClipboard(context, "Fish Shopping balance", json)
                                    "Balance knobs copied"
                                } else {
                                    "Balance export unavailable"
                                }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) { Text(UiStrings.t("settings.copyBalance")) }
                    }
                    OutlinedButton(
                        onClick = {
                            val json = onExportAnalyticsDashboard()
                            copyTextToClipboard(context, "Fish Shopping analytics dashboard", json)
                            exportNote = "Analytics dashboard copied"
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text(UiStrings.t("settings.copyAnalytics")) }
                    exportNote?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = p.action)
                    }
                }

                SettingsSection(title = UiStrings.t("settings.progress")) {
                    Button(
                        onClick = { showAchievements = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text("Achievements ($unlockedAchievementsCount/${achievements.size})")
                    }
                }

                SettingsSection(
                    title = UiStrings.t("settings.legal"),
                    hint = StoreListing.SHORT_DESCRIPTION,
                ) {
                    Text(
                        com.willio.jeanvilma.fishshopping.core.store.SupportRunbook.RESTORE_HELP_LINE,
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { openHttpUrl(context, StoreListing.PRIVACY_POLICY_URL) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) { Text(UiStrings.t("landing.ctaPrivacy")) }
                        OutlinedButton(
                            onClick = {
                                openHttpUrl(
                                    context,
                                    com.willio.jeanvilma.fishshopping.core.store.SupportRunbook.SUPPORT_RESTORE_URL,
                                )
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Text(com.willio.jeanvilma.fishshopping.core.store.SupportRunbook.SETTINGS_SUPPORT_LABEL)
                        }
                    }
                    OutlinedButton(
                        onClick = { showLicenses = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) { Text(UiStrings.t("settings.licenses")) }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    hint: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val p = LocalHarborPalette.current
    Column(
        modifier
            .fillMaxWidth()
            .shadow(5.dp, RoundedCornerShape(FsShell.CardRadius))
            .clip(RoundedCornerShape(FsShell.CardRadius))
            .background(p.card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = p.ink,
            modifier = Modifier.semantics { heading() },
        )
        hint?.let {
            Text(it, style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp), color = p.muted)
        }
        content()
    }
}

@Composable
private fun SettingsToggle(
    title: String,
    hint: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val p = LocalHarborPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = p.ink)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsChipRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun SettingsChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val p = LocalHarborPalette.current
    Box(
        Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) p.action else p.line.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color.White else p.ink2,
        )
    }
}

private fun volumeLabel(step: Float): String = when (step) {
    0f -> UiStrings.t("settings.volumeOff")
    0.35f -> UiStrings.t("settings.volumeLow")
    0.7f -> UiStrings.t("settings.volumeMed")
    else -> UiStrings.t("settings.volumeHigh")
}
