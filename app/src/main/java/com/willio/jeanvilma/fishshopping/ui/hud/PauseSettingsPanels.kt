package com.willio.jeanvilma.fishshopping.ui.hud

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.res.painterResource
import com.willio.jeanvilma.fishshopping.R
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.core.store.LicensesNotice
import com.willio.jeanvilma.fishshopping.core.store.StoreListing
import com.willio.jeanvilma.fishshopping.core.sim.ContextCard
import com.willio.jeanvilma.fishshopping.core.sim.DailyGoalView
import com.willio.jeanvilma.fishshopping.core.sim.MachineStatus
import com.willio.jeanvilma.fishshopping.core.sim.ActiveContractView
import com.willio.jeanvilma.fishshopping.core.sim.BankView
import com.willio.jeanvilma.fishshopping.core.sim.BaitOfferView
import com.willio.jeanvilma.fishshopping.core.sim.ContractOfferView
import com.willio.jeanvilma.fishshopping.core.sim.CosmeticIapOfferView
import com.willio.jeanvilma.fishshopping.core.sim.DecorOfferView
import com.willio.jeanvilma.fishshopping.core.sim.HarborMapEntryView
import com.willio.jeanvilma.fishshopping.core.sim.OfflineReport
import com.willio.jeanvilma.fishshopping.core.sim.PrestigeView
import com.willio.jeanvilma.fishshopping.core.sim.QuestView
import com.willio.jeanvilma.fishshopping.core.sim.SeasonalEventBannerView
import com.willio.jeanvilma.fishshopping.core.sim.SimConstants
import com.willio.jeanvilma.fishshopping.core.sim.SimView
import com.willio.jeanvilma.fishshopping.core.sim.CosmeticPresentation
import com.willio.jeanvilma.fishshopping.core.sim.TutorialFriction
import com.willio.jeanvilma.fishshopping.core.sim.StaffHireView
import com.willio.jeanvilma.fishshopping.core.sim.WorkerView
import com.willio.jeanvilma.fishshopping.core.sim.StationView
import com.willio.jeanvilma.fishshopping.core.sim.TrophySetView
import com.willio.jeanvilma.fishshopping.core.sim.UpgradeView
import com.willio.jeanvilma.fishshopping.core.sim.BusinessDashboardView
import com.willio.jeanvilma.fishshopping.core.sim.SpeciesBookView
import com.willio.jeanvilma.fishshopping.core.sim.WarehouseView
import com.willio.jeanvilma.fishshopping.core.persistence.SyncSource
import com.willio.jeanvilma.fishshopping.game.CameraRig
import com.willio.jeanvilma.fishshopping.game.CloudConflictView
import com.willio.jeanvilma.fishshopping.game.GameUiState
import com.willio.jeanvilma.fishshopping.game.GameViewModel
import com.willio.jeanvilma.fishshopping.game.LocalRecoveryView
import com.willio.jeanvilma.fishshopping.game.SnapshotChoiceRow
import com.willio.jeanvilma.fishshopping.persistence.GameSettings
import com.willio.jeanvilma.fishshopping.persistence.JoystickSide
import com.willio.jeanvilma.fishshopping.persistence.QualityPreset
import com.willio.jeanvilma.fishshopping.render.HarborView
import com.willio.jeanvilma.fishshopping.ui.ControlQa
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsButton
import com.willio.jeanvilma.fishshopping.ui.shell.FsButtonStyle
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette
import kotlinx.coroutines.delay

/** Final remaining shell — Pause full screen. */
@Composable
internal fun PausePanel(
    coins: Long = 0L,
    onResume: () -> Unit,
    onSettings: () -> Unit,
    onTitle: () -> Unit,
    onMenu: () -> Unit = {},
) {
    val p = LocalHarborPalette.current
    Surface(
        Modifier
            .fillMaxSize()
            .testTag(ComposeUiTags.PAUSE_ROOT)
            .a11yPane("pause.title")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("pause.title"),
                coins = coins,
                onBack = onResume,
                onMenu = onMenu,
            )
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = FsShell.ScreenPadH)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(24.dp))
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(p.tealSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    FsStrokeIcon(FsIcons.Play, tint = p.action, size = 30.dp)
                }
                Text(
                    UiStrings.t("pause.subtitle"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = p.muted,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(FsShell.CardRadius),
                    color = p.card,
                    shadowElevation = 6.dp,
                ) {
                    Column(
                        Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FsButton(
                            label = UiStrings.t("pause.resume"),
                            onClick = onResume,
                            style = FsButtonStyle.Primary,
                            large = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(ComposeUiTags.PAUSE_RESUME),
                            leading = { FsStrokeIcon(FsIcons.Play, tint = p.onAction, size = 16.dp) },
                        )
                        FsButton(
                            label = UiStrings.t("pause.settings"),
                            onClick = onSettings,
                            style = FsButtonStyle.Soft,
                            large = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(ComposeUiTags.PAUSE_SETTINGS),
                            leading = { FsStrokeIcon(FsIcons.Sliders, tint = p.actionPress, size = 16.dp) },
                        )
                        FsButton(
                            label = UiStrings.t("pause.titleScreen"),
                            onClick = onTitle,
                            style = FsButtonStyle.Ghost,
                            large = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(ComposeUiTags.PAUSE_TITLE),
                            leading = { FsStrokeIcon(FsIcons.Logout, tint = p.ink, size = 16.dp) },
                        )
                    }
                }
                Text(
                    UiStrings.t("pause.hint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = p.muted,
                )
            }
        }
    }
}

@Composable
internal fun AchievementsPanel(
    achievements: List<com.willio.jeanvilma.fishshopping.core.sim.AchievementView>,
    unlockedCount: Int,
    onClose: () -> Unit,
) {
    val harbor = LocalHarborPalette.current
    Surface(
        Modifier
            .fillMaxSize()
            .a11yPane("achievements.title")
            .then(rememberSheetClicks()),
        color = harbor.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = FsShell.ScreenPadH)
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    UiStrings.t("achievements.title"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                Text(
                    UiStrings.t(
                        "achievements.count",
                        mapOf("unlocked" to unlockedCount, "total" to achievements.size),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(end = 8.dp),
                )
                TextButton(onClick = onClose, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(UiStrings.t("common.back"))
                }
            }
            Text(UiStrings.t("achievements.lifetimeHint"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(achievements, key = { it.id }) { a ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(a.name, fontWeight = FontWeight.SemiBold)
                            Text(
                                a.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            )
                            Text(
                                a.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            )
                            if (a.rewardCoins > 0) {
                                Text(UiStrings.t("achievements.rewardCoins", mapOf("amount" to a.rewardCoins)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            if (a.status == "active") {
                                LinearProgressIndicator(
                                    progress = {
                                        if (a.goalAtLeast <= 0L) 0f
                                        else (a.progress.toFloat() / a.goalAtLeast.toFloat()).coerceIn(0f, 1f)
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                )
                            }
                        }
                        Text(
                            if (a.status == "unlocked") "Done" else "${a.progress}/${a.goalAtLeast}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (a.status == "unlocked") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun LicensesPanel(onClose: () -> Unit) {
    val harbor = LocalHarborPalette.current
    Surface(
        Modifier
            .fillMaxSize()
            .then(rememberSheetClicks())
            .a11yPane("panels.licenses"),
        color = harbor.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = FsShell.ScreenPadH)
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    UiStrings.t("panels.licenses"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClose, modifier = Modifier.heightIn(min = 48.dp)) { Text(UiStrings.t("common.close")) }
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .semantics { contentDescription = UiStrings.t("a11y.licensesSection") },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(
                        UiStrings.t("settings.licensesIntro"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    )
                }
                item {
                    Text(UiStrings.t("settings.firstPartyAssets"), fontWeight = FontWeight.SemiBold)
                    Text(UiStrings.t("settings.licenseRef"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    )
                }
                items(LicensesNotice.OSS_NOTICES, key = { it.id }) { notice ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(notice.headline(), fontWeight = FontWeight.SemiBold)
                        Text(notice.notice, style = MaterialTheme.typography.bodySmall)
                        Text(
                            notice.url,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
