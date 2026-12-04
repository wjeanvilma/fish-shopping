package com.willio.jeanvilma.fishshopping.ui.hud

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.AutomationIssueView
import com.willio.jeanvilma.fishshopping.core.sim.StaffGearView
import com.willio.jeanvilma.fishshopping.core.sim.StaffHireView
import com.willio.jeanvilma.fishshopping.core.sim.WorkerView
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsCoinIcon
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsSectionHead
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette

/** Soft display names for roster cards (design uses first names). */
private val StaffNicknames = listOf(
    "Rosa", "Teo", "Mira", "Kai", "Noa", "Luz", "Ari", "Sol", "Niko", "Ivy",
)

/** Phase 8 — full Staff shell matching designs/mobile/png/08-staff.png. */
@Composable
internal fun StaffPanel(
    staff: List<StaffHireView>,
    workers: List<WorkerView>,
    staffGear: List<StaffGearView>,
    automationIssues: List<AutomationIssueView>,
    onShiftCount: Int,
    freeOnShiftSlots: Int,
    overtimeOnShiftCount: Int,
    wagePerWorkerPerHour: Int,
    maintenanceCoinsPerStation: Int,
    economyUnlocked: Boolean,
    bagFishSpoilActive: Boolean,
    coins: Long,
    onOpenDashboard: () -> Unit,
    onHire: (String) -> Unit,
    onSetShift: (String, Boolean) -> Unit,
    onAssignGear: (String, String) -> Unit,
    onUnequipGear: (String, String) -> Unit,
    onTrainBranch: (String, String) -> Unit,
    onSelectBranch: (String, String?) -> Unit,
    onSetSchedule: (String, String?) -> Unit,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    val freeGear = staffGear.filter { it.equippedOnWorkerId == null }
    val maxPerRole = staff.maxOfOrNull { it.maxHired } ?: 2
    val previewAvatars = workers.take(2).ifEmpty { emptyList() }

    Surface(
        modifier
            .fillMaxSize()
            .a11yPane("staff.title")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("staff.title"),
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
                CrewSummaryCard(
                    onShiftCount = onShiftCount,
                    preview = previewAvatars,
                    overtimeOnShiftCount = overtimeOnShiftCount,
                    wagePerWorkerPerHour = wagePerWorkerPerHour,
                    freeOnShiftSlots = freeOnShiftSlots,
                    onOpenDashboard = onOpenDashboard,
                )

                FsSectionHead(title = UiStrings.t("staff.yourTeam"))

                if (workers.isEmpty()) {
                    Text(
                        UiStrings.t("common.empty"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.muted,
                    )
                } else {
                    workers.forEach { worker ->
                        WorkerCard(
                            worker = worker,
                            freeGear = freeGear,
                            onSetShift = onSetShift,
                            onAssignGear = onAssignGear,
                            onUnequipGear = onUnequipGear,
                            onTrainBranch = onTrainBranch,
                            onSelectBranch = onSelectBranch,
                            onSetSchedule = onSetSchedule,
                        )
                    }
                }

                if (automationIssues.isNotEmpty()) {
                    automationIssues.forEach { issue ->
                        Text(
                            "${issue.label}: ${issue.reason}",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.danger,
                        )
                    }
                }

                FsSectionHead(
                    title = UiStrings.t("staff.hire"),
                    meta = UiStrings.t("staff.hireMeta", mapOf("max" to maxPerRole.toString())),
                )

                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(FsShell.CardRadius),
                    color = p.card,
                    shadowElevation = 4.dp,
                ) {
                    Column {
                        staff.forEachIndexed { index, row ->
                            HireRow(row = row, onHire = { onHire(row.roleId) })
                            if (index != staff.lastIndex) {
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

                if (economyUnlocked && (maintenanceCoinsPerStation > 0 || bagFishSpoilActive)) {
                    Text(
                        buildString {
                            if (maintenanceCoinsPerStation > 0) {
                                append("Upkeep $maintenanceCoinsPerStation/station")
                            }
                            if (bagFishSpoilActive) {
                                if (isNotEmpty()) append(" · ")
                                append("Bag fish spoil")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun CrewSummaryCard(
    onShiftCount: Int,
    preview: List<WorkerView>,
    overtimeOnShiftCount: Int,
    wagePerWorkerPerHour: Int,
    freeOnShiftSlots: Int,
    onOpenDashboard: () -> Unit,
) {
    val p = LocalHarborPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(FsShell.CardRadius))
            .clip(RoundedCornerShape(FsShell.CardRadius))
            .background(p.card)
            .clickable(onClick = onOpenDashboard)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
            if (preview.isEmpty()) {
                StaffAvatar(roleKind = "fisher", size = 44.dp)
                StaffAvatar(roleKind = "porter", size = 44.dp)
            } else {
                preview.forEach { StaffAvatar(roleKind = it.roleKind, size = 44.dp) }
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                UiStrings.t("staff.onShift", mapOf("count" to onShiftCount.toString())),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
            )
            Text(
                buildString {
                    append(UiStrings.t("staff.onShiftHint"))
                    if (freeOnShiftSlots > 0) append(" · $freeOnShiftSlots free")
                    if (overtimeOnShiftCount > 0) append(" · $overtimeOnShiftCount OT")
                    if (wagePerWorkerPerHour > 0) append(" · $wagePerWorkerPerHour/hr")
                },
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}

@Composable
private fun WorkerCard(
    worker: WorkerView,
    freeGear: List<StaffGearView>,
    onSetShift: (String, Boolean) -> Unit,
    onAssignGear: (String, String) -> Unit,
    onUnequipGear: (String, String) -> Unit,
    onTrainBranch: (String, String) -> Unit,
    onSelectBranch: (String, String?) -> Unit,
    onSetSchedule: (String, String?) -> Unit,
) {
    val p = LocalHarborPalette.current
    var manageOpen by remember(worker.id) { mutableStateOf(false) }
    val nickname = staffNickname(worker.id)
    val status = workerStatus(worker)
    val chipColors = workerStatusColors(worker)

    Column(
        Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(FsShell.CardRadius))
            .clip(RoundedCornerShape(FsShell.CardRadius))
            .background(p.card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StaffAvatar(roleKind = worker.roleKind, size = 52.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    nickname,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = p.ink,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    worker.roleName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.muted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(chipColors.first)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    "● $status",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                    color = chipColors.second,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            workerStatTiles(worker).forEach { (value, label) ->
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(p.line.copy(alpha = 0.55f))
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        value,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = p.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = p.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        worker.blockedReason?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = p.danger)
        }

        TextButton(
            onClick = { manageOpen = !manageOpen },
            modifier = Modifier.align(Alignment.Start).heightIn(min = 40.dp),
        ) {
            Text(
                if (manageOpen) UiStrings.t("common.close") else UiStrings.t("staff.manage"),
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (manageOpen) {
            WorkerManageSection(
                worker = worker,
                freeGear = freeGear,
                onSetShift = onSetShift,
                onAssignGear = onAssignGear,
                onUnequipGear = onUnequipGear,
                onTrainBranch = onTrainBranch,
                onSelectBranch = onSelectBranch,
                onSetSchedule = onSetSchedule,
            )
        }
    }
}

@Composable
private fun WorkerManageSection(
    worker: WorkerView,
    freeGear: List<StaffGearView>,
    onSetShift: (String, Boolean) -> Unit,
    onAssignGear: (String, String) -> Unit,
    onUnequipGear: (String, String) -> Unit,
    onTrainBranch: (String, String) -> Unit,
    onSelectBranch: (String, String?) -> Unit,
    onSetSchedule: (String, String?) -> Unit,
) {
    val p = LocalHarborPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(
            onClick = { onSetShift(worker.id, !worker.onShift) },
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(if (worker.onShift) UiStrings.t("staff.statusOff") else UiStrings.t("staff.onShift", mapOf("count" to "1")))
        }
        worker.equipment.forEach { eq ->
            TextButton(
                onClick = { onUnequipGear(worker.id, eq.slotId) },
                modifier = Modifier.heightIn(min = 40.dp),
            ) { Text("${eq.slotName}: ${eq.upgradeName} ×") }
        }
        freeGear.forEach { g ->
            TextButton(
                onClick = { onAssignGear(worker.id, g.upgradeId) },
                modifier = Modifier.heightIn(min = 40.dp),
            ) { Text(UiStrings.t("staff.equipSlot", mapOf("slot" to g.slotName))) }
        }
        if (worker.branches.isNotEmpty()) {
            Text(
                buildString {
                    append(UiStrings.t("staff.trainSection"))
                    worker.activeBranchName?.let { append(": $it") }
                },
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                modifier = Modifier
                    .testTag(ComposeUiTags.STAFF_TRAIN)
                    .semantics { contentDescription = UiStrings.t("a11y.staffTrainSection") },
            )
            worker.branches.forEach { b ->
                TextButton(
                    onClick = {
                        if (b.unlocked) onSelectBranch(worker.id, if (b.active) null else b.id)
                        else onTrainBranch(worker.id, b.id)
                    },
                    enabled = b.active || b.unlocked || b.canTrain,
                    modifier = Modifier.heightIn(min = 40.dp),
                ) {
                    Text(
                        when {
                            b.active -> "Using ${b.name}"
                            b.unlocked -> "Use ${b.name}"
                            else -> "Train ${b.name} · ${formatCoins(b.trainingCostCoins.toLong())}"
                        },
                    )
                }
                if (!b.unlocked && !b.canTrain && !b.trainReason.isNullOrBlank()) {
                    Text(b.trainReason!!, style = MaterialTheme.typography.bodySmall, color = p.danger)
                }
            }
        }
        if (worker.schedules.isNotEmpty()) {
            Text(
                buildString {
                    append("Schedule")
                    worker.scheduleName?.let { append(": $it") }
                },
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
            )
            worker.schedules.forEach { sch ->
                TextButton(
                    onClick = { onSetSchedule(worker.id, if (sch.active) null else sch.id) },
                    modifier = Modifier.heightIn(min = 40.dp),
                ) { Text(if (sch.active) "Using ${sch.name}" else sch.name) }
            }
        }
    }
}

@Composable
private fun HireRow(
    row: StaffHireView,
    onHire: () -> Unit,
) {
    val p = LocalHarborPalette.current
    val locked = !row.purchasable
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (locked) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(p.line2),
                contentAlignment = Alignment.Center,
            ) {
                FsStrokeIcon(FsIcons.Lock, tint = p.muted, size = 22.dp)
            }
        } else {
            StaffAvatar(roleKind = row.roleKind, size = 52.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                row.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (locked) p.muted else p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                row.reason ?: hireDescription(row.roleKind),
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
            Text(
                "${row.hired}/${row.maxHired}",
                style = MaterialTheme.typography.labelSmall,
                color = p.muted,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        if (locked) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FsCoinIcon(mod = Modifier.size(14.dp))
                Text(
                    row.cost.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = p.muted,
                )
            }
        } else {
            Box(
                Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.action)
                    .clickable(onClick = onHire)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FsCoinIcon(mod = Modifier.size(14.dp))
                    Text(
                        row.cost.toString(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun StaffAvatar(
    roleKind: String,
    size: androidx.compose.ui.unit.Dp,
) {
    val colors = avatarColors(roleKind)
    Canvas(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.bg),
    ) {
        val s = this.size.minDimension
        fun px(v: Float) = v / 48f * s
        // Body
        drawOval(
            color = colors.shirt,
            topLeft = Offset(px(8f), px(34f)),
            size = Size(px(32f), px(20f)),
        )
        // Neck
        drawRoundRect(
            color = colors.skin,
            topLeft = Offset(px(20.5f), px(28f)),
            size = Size(px(7f), px(7f)),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(px(3f)),
        )
        // Head
        drawCircle(color = colors.skin, radius = px(9.5f), center = Offset(px(24f), px(21.5f)))
        // Eyes
        drawCircle(color = Color(0xFF153449), radius = px(1.2f), center = Offset(px(20.6f), px(22.5f)))
        drawCircle(color = Color(0xFF153449), radius = px(1.2f), center = Offset(px(27.4f), px(22.5f)))
        // Smile
        drawArc(
            color = Color(0xFF153449),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(px(20f), px(23.5f)),
            size = Size(px(8f), px(6f)),
            style = Stroke(width = px(1.3f), cap = StrokeCap.Round),
        )
        // Hat
        drawOval(
            color = colors.hat,
            topLeft = Offset(px(13f), px(10f)),
            size = Size(px(22f), px(12f)),
        )
        drawRoundRect(
            color = colors.hat,
            topLeft = Offset(px(11f), px(17.2f)),
            size = Size(px(26f), px(3f)),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(px(1.5f)),
        )
    }
}

private data class AvatarPalette(
    val bg: Color,
    val shirt: Color,
    val skin: Color,
    val hat: Color,
)

@Composable
private fun avatarColors(roleKind: String): AvatarPalette {
    val p = LocalHarborPalette.current
    return when (roleKind.lowercase()) {
        "fisher" -> AvatarPalette(p.tealSoft, p.action, Color(0xFFE6B48C), p.reward)
        "porter" -> AvatarPalette(p.coralSoft, p.coral, Color(0xFFB7825A), Color(0xFF2E7FA8))
        "cashier" -> AvatarPalette(p.leafSoft, p.leaf, Color(0xFFF2C9A0), p.leaf)
        "operator" -> AvatarPalette(Color(0xFFE3F1F8), Color(0xFF2E7FA8), Color(0xFFD9A57A), Color(0xFF153449))
        "greeter" -> AvatarPalette(p.rewardSoft, p.reward, Color(0xFFE6B48C), p.coral)
        "supervisor" -> AvatarPalette(p.line2, p.ink2, Color(0xFFE6B48C), p.muted)
        else -> AvatarPalette(p.seaSoft, p.water, Color(0xFFE6B48C), p.action)
    }
}

@Composable
private fun workerStatus(worker: WorkerView): String {
    if (!worker.onShift) return UiStrings.t("staff.statusOff")
    return when (worker.phase.uppercase()) {
        "WORK" -> when (worker.roleKind.lowercase()) {
            "fisher" -> UiStrings.t("staff.statusFishing")
            else -> UiStrings.t("staff.statusWorking")
        }
        "PICKUP", "WALK_TO_DROP", "DROP", "WALK_TO_WORK" -> when (worker.roleKind.lowercase()) {
            "porter", "fisher" -> UiStrings.t("staff.statusCarrying")
            else -> UiStrings.t("staff.statusWorking")
        }
        else -> UiStrings.t("staff.statusIdle")
    }
}

@Composable
private fun workerStatusColors(worker: WorkerView): Pair<Color, Color> {
    val p = LocalHarborPalette.current
    if (!worker.onShift) return p.line2 to p.muted
    return when (worker.roleKind.lowercase()) {
        "porter" -> p.rewardSoft to p.rewardText
        "cashier", "greeter" -> p.leafSoft to p.leafInk
        else -> p.tealSoft to p.actionPress
    }
}

@Composable
private fun workerStatTiles(worker: WorkerView): List<Pair<String, String>> {
    val carries = UiStrings.t("staff.units", mapOf("n" to worker.bagCapacityUnits.toString()))
    val branchSpeed = worker.branches.firstOrNull { it.active }?.catchSpeedMultPermille
        ?: worker.branches.firstOrNull()?.catchSpeedMultPermille
    return when (worker.roleKind.lowercase()) {
        "fisher" -> listOf(
            carries to UiStrings.t("staff.carries"),
            UiStrings.t(
                "staff.speedMult",
                mapOf("n" to formatSpeedMult(branchSpeed ?: 800)),
            ) to UiStrings.t("staff.catchSpeed"),
            worker.xp.coerceAtLeast(worker.level).toString() to UiStrings.t("staff.fishToday"),
        )
        "porter" -> listOf(
            carries to UiStrings.t("staff.carries"),
            (
                if ((worker.branches.firstOrNull { it.active }?.moveSpeedMultPermille ?: 1000) >= 1100) {
                    UiStrings.t("staff.walkFast")
                } else {
                    UiStrings.t("staff.walkSteady")
                }
                ) to UiStrings.t("staff.walk"),
            worker.xp.coerceAtLeast(worker.level).toString() to UiStrings.t("staff.tripsToday"),
        )
        else -> listOf(
            carries to UiStrings.t("staff.carries"),
            worker.level.toString() to UiStrings.t("staff.level"),
            (worker.xpToNext?.toString() ?: "Max") to "XP",
        )
    }
}

private fun formatSpeedMult(permille: Int): String {
    val v = permille / 1000.0
    return if (v == v.toInt().toDouble()) v.toInt().toString() else "%.1f".format(v)
}

private fun hireDescription(roleKind: String): String {
    val key = "staff.hireDesc.${roleKind.lowercase()}"
    val value = UiStrings.t(key)
    return if (value == key) UiStrings.t("staff.hireDesc.default") else value
}

internal fun staffNickname(workerId: String): String {
    val hash = workerId.fold(0) { acc, c -> acc * 31 + c.code }
    return StaffNicknames[kotlin.math.abs(hash) % StaffNicknames.size]
}
