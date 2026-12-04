package com.willio.jeanvilma.fishshopping.ui.hud

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import com.willio.jeanvilma.fishshopping.R
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.ItemCount
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsButton
import com.willio.jeanvilma.fishshopping.ui.shell.FsButtonStyle
import com.willio.jeanvilma.fishshopping.ui.shell.FsChip
import com.willio.jeanvilma.fishshopping.ui.shell.FsChipTone
import com.willio.jeanvilma.fishshopping.ui.shell.FsCoinIcon
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsSectionHead
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette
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
import kotlinx.coroutines.delay

/** Phase 4 — full Bag & bait shell matching designs/mobile/png/04-bag.png. */
@Composable
internal fun BagDetailPanel(
    v: SimView,
    onSelectBait: (String?) -> Unit,
    onSelectTechnique: (String?) -> Unit,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
    onOpenUpgrades: () -> Unit = {},
) {
    val p = LocalHarborPalette.current
    val catchItems = v.bag.filter { it.itemId.startsWith("species.") }
    val baitItems = v.bag.filter { it.itemId.startsWith("bait.") }
    val otherItems = v.bag.filter { !it.itemId.startsWith("species.") && !it.itemId.startsWith("bait.") }
    val freeUnits = (v.bagCapacityUnits - v.bagUsedUnits).coerceAtLeast(0)
    val fill = if (v.bagCapacityUnits <= 0) 0f else v.bagUsedUnits.toFloat() / v.bagCapacityUnits.toFloat()
    val fishCount = catchItems.sumOf { it.count }
    // Presentation estimate for the PNG worth chips (cut ≈ 3× raw coaching tip).
    val rawWorth = fishCount * 2L
    val cutWorth = fishCount * 6L
    val spoilTicks = v.ticksUntilBagSpoil
    val spoilFrac = when {
        !v.bagFishSpoilActive || spoilTicks == null -> 0.86f
        else -> (spoilTicks / 800f).coerceIn(0.08f, 1f)
    }
    val crateUpgrade = v.upgrades.firstOrNull { it.id == "upgrade.bag_capacity_3" && !it.owned }
    val preferredBait = baitItems.firstOrNull { it.itemId == v.preferredBaitId }
        ?: baitItems.firstOrNull()
    val autoBait = v.preferredBaitId == null

    Surface(
        Modifier
            .fillMaxSize()
            .testTag(ComposeUiTags.BAG_PANEL)
            .a11yPane("menu.bagBait")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("menu.bagBait"),
                coins = v.coins,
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
                BagCapacityCard(
                    used = v.bagUsedUnits,
                    capacity = v.bagCapacityUnits,
                    free = freeUnits,
                    fill = fill.coerceIn(0f, 1f),
                    rawWorth = rawWorth,
                    cutWorth = cutWorth,
                )

                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(p.seaSoft)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FsStrokeIcon(FsIcons.Fish, tint = p.water, size = 20.dp)
                    Text(
                        buildAnnotatedNextStop(),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 18.sp),
                        color = p.ink2,
                    )
                }

                FsSectionHead(
                    title = UiStrings.t("bag.catch"),
                    meta = UiStrings.t("bag.catchMeta", mapOf("count" to fishCount.toString())),
                )
                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(FsShell.CardRadius),
                    color = p.card,
                    shadowElevation = 4.dp,
                ) {
                    Column(Modifier.padding(vertical = 4.dp)) {
                        if (catchItems.isEmpty()) {
                            Text(
                                UiStrings.t("common.empty"),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                color = p.muted,
                            )
                        } else {
                            catchItems.forEachIndexed { index, item ->
                                val urgent = v.bagFishSpoilActive && spoilTicks != null &&
                                    (spoilTicks < 400 || v.bagSpoilPressurePermille > 1100) &&
                                    index == 0
                                BagCatchRow(
                                    item = item,
                                    freshFrac = if (urgent) spoilFrac.coerceAtMost(0.4f) else spoilFrac,
                                    urgent = urgent,
                                    spoilTicks = spoilTicks,
                                )
                            }
                        }
                        otherItems.forEach { item ->
                            BagSimpleRow(name = item.name, qty = item.count)
                        }
                    }
                }

                FsSectionHead(
                    title = UiStrings.t("bag.bait"),
                    meta = UiStrings.t("bag.baitMeta"),
                )
                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(FsShell.CardRadius),
                    color = p.card,
                    shadowElevation = 4.dp,
                ) {
                    Column(Modifier.padding(vertical = 4.dp)) {
                        if (preferredBait != null) {
                            BagBaitRow(
                                name = preferredBait.name,
                                subtitle = UiStrings.t(
                                    "bag.castsLeft",
                                    mapOf("count" to preferredBait.count.toString()),
                                ),
                                inUse = v.preferredBaitId == preferredBait.itemId ||
                                    (autoBait && preferredBait == baitItems.firstOrNull()),
                                onPrefer = { onSelectBait(preferredBait.itemId) },
                            )
                        }
                        baitItems.filter { it.itemId != preferredBait?.itemId }.forEach { item ->
                            BagBaitRow(
                                name = item.name,
                                subtitle = UiStrings.t(
                                    "bag.castsLeft",
                                    mapOf("count" to item.count.toString()),
                                ),
                                inUse = v.preferredBaitId == item.itemId,
                                onPrefer = { onSelectBait(item.itemId) },
                            )
                        }
                        if (baitItems.isEmpty()) {
                            Text(
                                UiStrings.t("common.empty"),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                color = p.muted,
                            )
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    UiStrings.t("bag.autoBait"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = p.ink,
                                )
                                Text(
                                    UiStrings.t("bag.autoBaitHint"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.muted,
                                    modifier = Modifier.padding(top = 3.dp),
                                )
                            }
                            Switch(
                                checked = autoBait,
                                onCheckedChange = { on ->
                                    if (on) onSelectBait(null)
                                    else baitItems.firstOrNull()?.let { onSelectBait(it.itemId) }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = p.action,
                                    checkedThumbColor = Color.White,
                                    uncheckedTrackColor = p.line2,
                                ),
                            )
                        }
                    }
                }

                if (crateUpgrade != null) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(FsShell.CardRadius))
                            .clip(RoundedCornerShape(FsShell.CardRadius))
                            .background(p.card)
                            .clickable(onClick = onOpenUpgrades)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(p.rewardSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            FsStrokeIcon(FsIcons.Box, tint = p.rewardText, size = 24.dp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                UiStrings.t("bag.needRoom"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = p.ink,
                            )
                            Text(
                                UiStrings.t("bag.crateBlurb"),
                                style = MaterialTheme.typography.bodySmall,
                                color = p.muted,
                                modifier = Modifier.padding(top = 3.dp),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FsCoinIcon(mod = Modifier.size(14.dp))
                            Text(
                                crateUpgrade.cost.toString(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = p.ink,
                            )
                        }
                        FsStrokeIcon(FsIcons.Chevron, tint = p.muted, size = 18.dp)
                    }
                }

                // Keep technique selection reachable without cluttering the PNG shell.
                if (v.techniques.isNotEmpty()) {
                    Text(
                        UiStrings.t("bag.rodTechnique", mapOf("level" to v.masteryGlobalLevel.toString())),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                    )
                    v.techniques.filter { it.unlocked || it.active }.take(3).forEach { tech ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(tech.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = p.ink)
                            when {
                                tech.active -> Text(UiStrings.t("common.active"), color = p.action, style = MaterialTheme.typography.bodySmall)
                                tech.unlocked -> TextButton(onClick = { onSelectTechnique(tech.id) }) {
                                    Text(UiStrings.t("common.use"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildAnnotatedNextStop(): String {
    val lead = UiStrings.t("bag.nextStopLead")
    val full = UiStrings.t("bag.nextStop")
    return if (full.startsWith(lead)) full else "$lead ${full.removePrefix(lead).trim()}"
}

@Composable
private fun BagCapacityCard(
    used: Int,
    capacity: Int,
    free: Int,
    fill: Float,
    rawWorth: Long,
    cutWorth: Long,
) {
    val p = LocalHarborPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(FsShell.CardRadius))
            .clip(RoundedCornerShape(FsShell.CardRadius))
            .background(p.card)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(96.dp)) {
                val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(color = Color(0xFFEEF2F4), style = stroke)
                drawArc(
                    color = Color(0xFF008F95),
                    startAngle = -90f,
                    sweepAngle = 360f * fill,
                    useCenter = false,
                    style = stroke,
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "$used/$capacity",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp),
                    color = p.ink,
                )
                Text(
                    UiStrings.t("bag.units"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                    color = p.muted,
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                UiStrings.t("bag.unitsFree", mapOf("count" to free.toString())),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
                color = p.ink,
            )
            Text(
                UiStrings.t("bag.cutTip"),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
                color = p.muted,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(
                Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FsChip(
                    label = "${UiStrings.t("bag.rawChip")} $rawWorth",
                    tone = FsChipTone.Mute,
                    leading = { FsCoinIcon(mod = Modifier.size(12.dp)) },
                )
                FsChip(
                    label = "${UiStrings.t("bag.cutChip")} ~$cutWorth",
                    tone = FsChipTone.Gold,
                    leading = { FsCoinIcon(mod = Modifier.size(12.dp)) },
                )
            }
        }
    }
}

@Composable
private fun BagCatchRow(
    item: ItemCount,
    freshFrac: Float,
    urgent: Boolean,
    spoilTicks: Int?,
) {
    val p = LocalHarborPalette.current
    val barColor = if (urgent) p.coral else p.leaf
    val statusColor = if (urgent) p.danger else p.leafInk
    val status = if (urgent && spoilTicks != null) {
        val sec = (spoilTicks + SimConstants.TICKS_PER_SECOND - 1) / SimConstants.TICKS_PER_SECOND
        val mm = sec / 60
        val ss = sec % 60
        UiStrings.t("bag.spoilsIn", mapOf("time" to "%d:%02d".format(mm, ss)))
    } else {
        UiStrings.t("bag.fresh")
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(p.seaSoft),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(FsIcons.Fish, tint = p.water, size = 24.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                item.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(p.line2),
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(freshFrac.coerceIn(0.05f, 1f))
                            .background(barColor),
                    )
                }
                Text(
                    status,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                    color = statusColor,
                    maxLines = 1,
                )
            }
        }
        Text(
            UiStrings.t("bag.qty", mapOf("count" to item.count.toString())),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 17.sp),
            color = p.ink,
        )
    }
}

@Composable
private fun BagSimpleRow(name: String, qty: Int) {
    val p = LocalHarborPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = p.ink)
        Text(UiStrings.t("bag.qty", mapOf("count" to qty.toString())), fontWeight = FontWeight.Bold, color = p.ink)
    }
}

@Composable
private fun BagBaitRow(
    name: String,
    subtitle: String,
    inUse: Boolean,
    onPrefer: () -> Unit,
) {
    val p = LocalHarborPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onPrefer)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(p.coralSoft),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(FsIcons.Spark, tint = p.coral, size = 22.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                modifier = Modifier.padding(top = 3.dp),
                maxLines = 2,
            )
        }
        if (inUse) {
            FsChip(
                label = UiStrings.t("bag.inUse"),
                tone = FsChipTone.Teal,
                leading = { FsStrokeIcon(FsIcons.Check, tint = p.action, size = 12.dp) },
            )
        } else {
            Text(UiStrings.t("common.prefer"), color = p.action, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun BaitKioskPanel(
    offers: List<BaitOfferView>,
    preferredBaitId: String?,
    coins: Long,
    onBuy: (String) -> Unit,
    onSelect: (String?) -> Unit,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
) {
    val p = LocalHarborPalette.current
    Surface(
        Modifier
            .fillMaxSize()
            .a11yPane("panels.baitKiosk")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("panels.baitKiosk"),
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(UiStrings.t("bait.kioskHint"), style = MaterialTheme.typography.bodyMedium, color = p.muted)
                FsButton(
                    label = UiStrings.t("bait.auto"),
                    onClick = { onSelect(null) },
                    enabled = preferredBaitId != null,
                    style = FsButtonStyle.Soft,
                    large = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(FsShell.CardRadius),
                    color = p.card,
                    shadowElevation = 4.dp,
                ) {
                    Column {
                        offers.forEachIndexed { index, offer ->
                            BaitOfferRow(
                                offer = offer,
                                onBuy = { onBuy(offer.id) },
                                onPrefer = { onSelect(offer.id) },
                            )
                            if (index != offers.lastIndex) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp)
                                        .height(1.dp)
                                        .background(p.line),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BaitOfferRow(
    offer: BaitOfferView,
    onBuy: () -> Unit,
    onPrefer: () -> Unit,
) {
    val p = LocalHarborPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(p.tealSoft),
                contentAlignment = Alignment.Center,
            ) {
                FsStrokeIcon(FsIcons.Fish, tint = p.action, size = 22.dp)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    offer.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = p.ink,
                )
                Text(offer.description, style = MaterialTheme.typography.bodySmall, color = p.muted)
                Text(
                    UiStrings.t(
                        "bait.ownedPack",
                        mapOf(
                            "owned" to offer.ownedCount.toString(),
                            "pack" to offer.packQuantity.toString(),
                        ),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = p.ink2,
                )
            }
            if (offer.preferred) {
                FsChip(UiStrings.t("common.preferred"), tone = FsChipTone.Teal)
            }
        }
        offer.reason?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = p.danger)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (offer.ownedCount > 0 && !offer.preferred) {
                FsButton(
                    label = UiStrings.t("common.prefer"),
                    onClick = onPrefer,
                    style = FsButtonStyle.Ghost,
                )
            }
            FsButton(
                label = formatCoins(offer.cost),
                onClick = onBuy,
                enabled = offer.purchasable,
                style = FsButtonStyle.Primary,
                leading = { FsCoinIcon(mod = Modifier.size(12.dp)) },
            )
        }
    }
}

@Composable
internal fun StationDetailPanel(
    card: ContextCard,
    stations: List<StationView>,
    coins: Long,
    onCycleRecipe: (() -> Unit)?,
    onSetPaused: (String, Boolean) -> Unit,
    onRepair: (String) -> Unit,
    onBuildPlot: (() -> Unit)?,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
) {
    val p = LocalHarborPalette.current
    val station = card.stationId?.let { id -> stations.firstOrNull { it.stationId == id } }
    val paused = station?.status == MachineStatus.PAUSED || station?.statusText == "Paused"
    Surface(
        Modifier
            .fillMaxSize()
            .a11yPane("station.titleFallback")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = card.title.ifBlank { UiStrings.t("station.titleFallback") },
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(FsShell.CardRadius),
                    color = p.card,
                    shadowElevation = 4.dp,
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        card.lines.forEach {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = p.ink)
                        }
                        if (station?.needsRepair == true) {
                            val hint = if (station.status == MachineStatus.NEEDS_REPAIR) {
                                UiStrings.t("station.brokenHint")
                            } else {
                                UiStrings.t("station.slowHint")
                            }
                            val detail = if (station.slowTicksRemaining > 0) {
                                "$hint · ${UiStrings.t("station.slowRemaining", mapOf("seconds" to formatRushSeconds(station.slowTicksRemaining).toString()))}"
                            } else {
                                hint
                            }
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(p.coralSoft)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FsStrokeIcon(FsIcons.Alert, tint = p.danger, size = 18.dp)
                                Text(detail, style = MaterialTheme.typography.bodySmall, color = p.ink)
                            }
                        }
                        card.progress?.let { progress ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(p.line2),
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(p.action),
                                )
                            }
                        }
                    }
                }

                if (onCycleRecipe != null || card.stationId != null || onBuildPlot != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (onCycleRecipe != null && card.recipeModeLabel != null) {
                            FsButton(
                                label = UiStrings.t("hud.recipeLabel", mapOf("label" to (card.recipeModeLabel ?: ""))),
                                onClick = onCycleRecipe,
                                style = FsButtonStyle.Soft,
                                large = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        card.stationId?.let { id ->
                            if (station?.needsRepair == true) {
                                FsButton(
                                    label = UiStrings.t(
                                        "station.repairCost",
                                        mapOf("cost" to formatCoins(station.repairCost)),
                                    ),
                                    onClick = { onRepair(id) },
                                    enabled = coins >= station.repairCost,
                                    style = FsButtonStyle.Gold,
                                    large = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    leading = { FsStrokeIcon(FsIcons.Refresh, tint = Color(0xFF3F2A05), size = 16.dp) },
                                )
                            }
                            FsButton(
                                label = if (paused) {
                                    UiStrings.t("station.resumeMachine")
                                } else {
                                    UiStrings.t("station.pauseMachine")
                                },
                                onClick = { onSetPaused(id, !paused) },
                                style = FsButtonStyle.Primary,
                                large = true,
                                modifier = Modifier.fillMaxWidth(),
                                leading = {
                                    FsStrokeIcon(
                                        if (paused) FsIcons.Play else FsIcons.Clock,
                                        tint = p.onAction,
                                        size = 16.dp,
                                    )
                                },
                            )
                        }
                        val plotCost = card.plotCost
                        if (onBuildPlot != null && plotCost != null) {
                            FsButton(
                                label = UiStrings.t("station.buildCost", mapOf("cost" to formatCoins(plotCost))),
                                onClick = onBuildPlot,
                                enabled = card.plotBuildable,
                                style = FsButtonStyle.Primary,
                                large = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun stationIsPaused(status: MachineStatus, statusText: String): Boolean =
    status == MachineStatus.PAUSED || statusText == "Paused"
