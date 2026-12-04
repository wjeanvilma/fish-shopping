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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.willio.jeanvilma.fishshopping.R
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.persistence.SyncSource
import com.willio.jeanvilma.fishshopping.core.sim.ActiveContractView
import com.willio.jeanvilma.fishshopping.core.sim.BankView
import com.willio.jeanvilma.fishshopping.core.sim.BaitOfferView
import com.willio.jeanvilma.fishshopping.core.sim.BusinessDashboardView
import com.willio.jeanvilma.fishshopping.core.sim.ContextCard
import com.willio.jeanvilma.fishshopping.core.sim.ContractOfferView
import com.willio.jeanvilma.fishshopping.core.sim.CosmeticIapOfferView
import com.willio.jeanvilma.fishshopping.core.sim.CosmeticPresentation
import com.willio.jeanvilma.fishshopping.core.sim.DailyGoalView
import com.willio.jeanvilma.fishshopping.core.sim.DecorOfferView
import com.willio.jeanvilma.fishshopping.core.sim.HarborMapEntryView
import com.willio.jeanvilma.fishshopping.core.sim.MachineStatus
import com.willio.jeanvilma.fishshopping.core.sim.OfflineReport
import com.willio.jeanvilma.fishshopping.core.sim.PrestigeView
import com.willio.jeanvilma.fishshopping.core.sim.QuestView
import com.willio.jeanvilma.fishshopping.core.sim.SeasonalEventBannerView
import com.willio.jeanvilma.fishshopping.core.sim.SimConstants
import com.willio.jeanvilma.fishshopping.core.sim.SimView
import com.willio.jeanvilma.fishshopping.core.sim.SpeciesBookView
import com.willio.jeanvilma.fishshopping.core.sim.StaffHireView
import com.willio.jeanvilma.fishshopping.core.sim.StationView
import com.willio.jeanvilma.fishshopping.core.sim.TrophySetView
import com.willio.jeanvilma.fishshopping.core.sim.TutorialFriction
import com.willio.jeanvilma.fishshopping.core.sim.UpgradeView
import com.willio.jeanvilma.fishshopping.core.sim.WarehouseView
import com.willio.jeanvilma.fishshopping.core.sim.WorkerView
import com.willio.jeanvilma.fishshopping.core.store.LicensesNotice
import com.willio.jeanvilma.fishshopping.core.store.StoreListing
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
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.ControlQa
import com.willio.jeanvilma.fishshopping.ui.shell.FsButton
import com.willio.jeanvilma.fishshopping.ui.shell.FsButtonStyle
import com.willio.jeanvilma.fishshopping.ui.shell.FsCard
import com.willio.jeanvilma.fishshopping.ui.shell.FsChip
import com.willio.jeanvilma.fishshopping.ui.shell.FsChipTone
import com.willio.jeanvilma.fishshopping.ui.shell.FsCoinIcon
import com.willio.jeanvilma.fishshopping.ui.shell.FsIconButton
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.shell.WelcomeHeroArt
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette
import kotlinx.coroutines.delay

/**
 * Finish 3.0 Phase 21 / mobile PNG Phase 1 — welcome shell matching designs/mobile/png/01-welcome.png.
 * Callback-driven for Compose tests (no ViewModel required).
 */
@Composable
fun TitleMenuContent(
    hasSave: Boolean,
    onContinue: () -> Unit,
    onNewGameRequest: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    savePreview: GameUiState.TitleSavePreview? = null,
    onSettings: (() -> Unit)? = null,
) {
    val p = LocalHarborPalette.current
    Column(
        modifier
            .testTag(ComposeUiTags.TITLE_ROOT)
            .fillMaxSize()
            .background(p.canvas)
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(320.dp),
        ) {
            WelcomeHeroArt(Modifier.fillMaxSize())
            if (onSettings != null) {
                FsIconButton(
                    onClick = onSettings,
                    contentDescription = UiStrings.t("settings.title"),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 18.dp)
                        .testTag(ComposeUiTags.TITLE_SETTINGS),
                ) {
                    FsStrokeIcon(FsIcons.Sliders, tint = p.ink)
                }
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = FsShell.ContentPadH)
                .padding(bottom = 28.dp)
                .offset(y = (-18).dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_brand_welcome),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                )
                Text(
                    UiStrings.t("common.brandName"),
                    style = MaterialTheme.typography.displayLarge,
                    color = p.ink,
                    modifier = Modifier.testTag(ComposeUiTags.TITLE_BRAND),
                )
            }
            Text(
                UiStrings.t("landing.tagline"),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                ),
                color = p.muted,
                modifier = Modifier.padding(top = 10.dp),
            )
            if (hasSave) {
                val preview = savePreview
                FsCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp),
                    padded = false,
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                        listOf(Color(0xFFA8DDEE), Color(0xFF62B6D6)),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(18.dp)
                                    .background(Color(0xFFE8D1A8)),
                            )
                            Image(
                                painter = painterResource(id = R.drawable.ic_brand_mark),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(36.dp)
                                    .padding(bottom = 6.dp),
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                preview?.stallName ?: UiStrings.t("title.stallName"),
                                style = MaterialTheme.typography.titleMedium,
                                color = p.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                Modifier.padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                FsStrokeIcon(FsIcons.Anchor, tint = p.muted, size = 13.dp)
                                Text(
                                    buildString {
                                        append(preview?.harborName ?: UiStrings.t("title.savedHarbor"))
                                        if (preview != null) {
                                            append(" · Day ")
                                            append(preview.day)
                                            append(" · ")
                                        } else {
                                            append(" · ")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = p.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (preview != null) {
                                    FsCoinIcon(mod = Modifier.size(14.dp))
                                    Text(
                                        formatCoins(preview.coins),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = p.muted,
                                    )
                                }
                            }
                        }
                        if (preview?.synced == true) {
                            FsChip(
                                label = UiStrings.t("title.synced"),
                                tone = FsChipTone.Leaf,
                                leading = {
                                    FsStrokeIcon(FsIcons.Cloud, tint = p.leafInk, size = 13.dp)
                                },
                            )
                        }
                    }
                }
            } else {
                Text(
                    UiStrings.t("title.firstSessionHint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = p.muted,
                    modifier = Modifier.padding(top = 18.dp),
                )
            }
            Spacer(Modifier.height(28.dp))
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (hasSave) {
                    FsButton(
                        label = UiStrings.t("common.continue"),
                        onClick = onContinue,
                        large = true,
                        style = FsButtonStyle.Primary,
                        modifier = Modifier.testTag(ComposeUiTags.TITLE_CONTINUE),
                        leading = {
                            FsStrokeIcon(FsIcons.Play, tint = p.onAction, size = 18.dp)
                        },
                    )
                    FsButton(
                        label = UiStrings.t("common.newGame"),
                        onClick = onNewGameRequest,
                        large = true,
                        style = FsButtonStyle.Ghost,
                        modifier = Modifier.testTag(ComposeUiTags.TITLE_NEW_GAME),
                    )
                } else {
                    FsButton(
                        label = UiStrings.t("common.play"),
                        onClick = onPlay,
                        large = true,
                        style = FsButtonStyle.Primary,
                        modifier = Modifier.testTag(ComposeUiTags.TITLE_PLAY),
                        leading = {
                            FsStrokeIcon(FsIcons.Play, tint = p.onAction, size = 18.dp)
                        },
                    )
                }
            }
        }
    }
}

/**
 * Finish 3.0 Phase 21 — testable analytics consent gate.
 */
@Composable
fun TitleAnalyticsConsentContent(
    onAllow: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.widthIn(min = 280.dp, max = 400.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_brand_mark),
            contentDescription = null,
            modifier = Modifier.size(72.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            UiStrings.t("common.brandName"),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag(ComposeUiTags.TITLE_BRAND),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            UiStrings.t("title.analyticsPrompt"),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            UiStrings.t("title.analyticsBody"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onAllow,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(ComposeUiTags.TITLE_ANALYTICS_ALLOW),
        ) { Text(UiStrings.t("title.allowAnalytics")) }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onDecline,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(ComposeUiTags.TITLE_ANALYTICS_DECLINE),
        ) { Text(UiStrings.t("title.noThanks")) }
    }
}

@Composable
internal fun TitleScreen(state: GameUiState.Title, vm: GameViewModel) {
    var confirmNew by remember { mutableStateOf(false) }
    var titleSettings by remember { mutableStateOf(false) }
    val conflict = state.cloudConflict
    val recovery = state.localRecovery
    when {
        conflict != null -> CloudConflictPanel(conflict, vm)
        recovery != null -> LocalRecoveryPanel(recovery, vm)
        !state.settings.analyticsConsentDecided -> Box(
            Modifier
                .fillMaxSize()
                .background(LocalHarborPalette.current.canvas),
            contentAlignment = Alignment.Center,
        ) {
            CenterCard {
                TitleAnalyticsConsentContent(
                    onAllow = { vm.setAnalyticsConsent(true) },
                    onDecline = { vm.setAnalyticsConsent(false) },
                )
            }
        }
        else -> TitleMenuContent(
            hasSave = state.hasSave,
            onContinue = vm::continueGame,
            onNewGameRequest = { confirmNew = true },
            onPlay = vm::newGame,
            savePreview = state.savePreview,
            onSettings = { titleSettings = true },
        )
    }
    if (titleSettings && conflict == null && recovery == null) {
        OverlayScrim(onDismiss = { titleSettings = false }) {
            Surface(
                Modifier
                    .managementSheet(maxWidth = 400.dp, maxHeight = 360.dp)
                    .then(rememberSheetClicks()),
                shape = RoundedCornerShape(22.dp),
                color = LocalHarborPalette.current.card,
                shadowElevation = 8.dp,
            ) {
                Column(
                    Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        UiStrings.t("settings.title"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        UiStrings.t("title.settingsHint"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalHarborPalette.current.muted,
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(UiStrings.t("settings.mute"), fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = state.settings.muted,
                            onCheckedChange = { vm.updateSettings(muted = it) },
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(UiStrings.t("title.allowAnalytics"), fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = state.settings.analyticsConsent,
                            onCheckedChange = { vm.setAnalyticsConsent(it) },
                        )
                    }
                    FsButton(
                        label = UiStrings.t("common.close"),
                        onClick = { titleSettings = false },
                        large = true,
                        style = FsButtonStyle.Soft,
                    )
                }
            }
        }
    }
    if (confirmNew && conflict == null && recovery == null) {
        AlertDialog(
            onDismissRequest = { confirmNew = false },
            title = { Text(UiStrings.t("common.newGame")) },
            text = { Text(UiStrings.t("title.newGameConfirm")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmNew = false
                    vm.newGame()
                }) { Text(UiStrings.t("common.newGame")) }
            },
            dismissButton = {
                TextButton(onClick = { confirmNew = false }) { Text(UiStrings.t("common.cancel")) }
            },
        )
    }
}

@Composable
internal fun CloudConflictPanel(conflict: CloudConflictView, vm: GameViewModel) {
    CenterCard {
        Column(
            Modifier
                .widthIn(min = 300.dp, max = 420.dp)
                .semantics {
                    paneTitle = UiStrings.t("cloud.chooseSave")
                    liveRegion = LiveRegionMode.Assertive
                    contentDescription = UiStrings.t("a11y.cloudConflictLive")
                },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(UiStrings.t("cloud.chooseSave"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            val reasonLabel = buildString {
                append(conflict.reason)
                if (conflict.reasonCode.isNotBlank()) {
                    append(" · ")
                    append(conflict.reasonCode)
                }
            }
            Text(
                UiStrings.t("cloud.differsHint", mapOf("reason" to reasonLabel)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                modifier = Modifier.semantics {
                    contentDescription = UiStrings.t("a11y.cloudConflictSection")
                },
            )
            if (conflict.diffHints.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (hint in conflict.diffHints) {
                        Text(
                            buildString {
                                append('\u2022')
                                append(' ')
                                append(hint)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        )
                    }
                }
            }
            Text(
                buildString {
                    append(UiStrings.t("cloud.severity"))
                    append(": ")
                    append(conflict.severity)
                    if (conflict.ageSkewMs > 0L) {
                        append(" · ")
                        append(UiStrings.t("cloud.ageSkew"))
                        append(' ')
                        append(conflict.ageSkewMs / 1000L)
                        append('s')
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
            Text(
                buildString {
                    append(UiStrings.t("cloud.preferredSide"))
                    append(": ")
                    append(conflict.preferredSide.name.lowercase())
                    append(" · ")
                    append(UiStrings.t("cloud.conflictScore"))
                    append(' ')
                    append(conflict.conflictScore)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.semantics {
                    contentDescription = UiStrings.t("a11y.nestConflictSection")
                },
            )
            if (conflict.nestConflictHint.isNotBlank()) {
                Text(
                    buildString {
                        append(UiStrings.t("cloud.nestConflictHint"))
                        append(": ")
                        append(conflict.nestConflictHint)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                        contentDescription = UiStrings.t("a11y.nestConflictLive")
                    },
                )
            }
            if (conflict.syncDiagnostics.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        UiStrings.t("cloud.syncDiagnostics"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    )
                    for (line in conflict.syncDiagnostics) {
                        Text(
                            buildString {
                                append('\u2022')
                                append(' ')
                                append(line)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        )
                    }
                }
            }
            SnapshotChoiceCard(conflict.local)
            SnapshotChoiceCard(conflict.remote)
            Button(
                onClick = {
                    vm.resolveCloudConflict(
                        if (conflict.recommended == SyncSource.REMOTE) SyncSource.REMOTE else SyncSource.LOCAL,
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(
                    if (conflict.recommended == SyncSource.REMOTE) {
                        UiStrings.t("cloud.useCloudRecommended")
                    } else {
                        UiStrings.t("cloud.useDeviceRecommended")
                    },
                )
            }
            OutlinedButton(
                onClick = {
                    vm.resolveCloudConflict(
                        if (conflict.recommended == SyncSource.REMOTE) SyncSource.LOCAL else SyncSource.REMOTE,
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(
                    if (conflict.recommended == SyncSource.REMOTE) {
                        UiStrings.t("cloud.useDeviceInstead")
                    } else {
                        UiStrings.t("cloud.useCloudInstead")
                    },
                )
            }
        }
    }
}

@Composable
internal fun LocalRecoveryPanel(recovery: LocalRecoveryView, vm: GameViewModel) {
    CenterCard {
        Column(Modifier.widthIn(min = 300.dp, max = 420.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(UiStrings.t("title.recoverSave"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(recovery.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
            SnapshotChoiceCard(recovery.previous)
            Button(
                onClick = vm::confirmLocalRecovery,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text(UiStrings.t("title.recoverPrevious")) }
            OutlinedButton(
                onClick = vm::dismissLocalRecovery,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text(UiStrings.t("common.cancel")) }
        }
    }
}

@Composable
internal fun SnapshotChoiceCard(row: SnapshotChoiceRow) {
    Surface(
        Modifier.fillMaxWidth(),
        shape = PanelShape,
        color = if (row.recommended) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(row.sourceLabel, fontWeight = FontWeight.Bold)
                if (row.recommended) {
                    Text(UiStrings.t("common.recommended"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Text(row.harborName, style = Tabular)
            Text(buildString { append((formatCoins(row.coins)).toString()); append(" coins · "); append((row.playtimeLabel).toString()); append(" play") }, style = Tabular)
            Text(row.savedAtLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}
