package com.willio.jeanvilma.fishshopping.ui.hud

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.ActiveContractView
import com.willio.jeanvilma.fishshopping.core.sim.ContractOfferView
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsCoinIcon
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsSectionHead
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette

/** Content-pack contracts.maxActive — presentation soft floor for slot meta. */
private const val JobsMaxActiveSlots = 2

/** Phase 6 — full Jobs board shell matching designs/mobile/png/06-jobs.png. */
@Composable
internal fun ContractsPanel(
    unlocked: Boolean,
    lockedReason: String?,
    offers: List<ContractOfferView>,
    active: List<ActiveContractView>,
    refreshTicksLeft: Int,
    failStreak: Int,
    failStreakThreshold: Int,
    ticksUntilNearestContractDeadline: Int? = null,
    contractBoardPressurePermille: Int = 0,
    coins: Long = 0L,
    onAccept: (String) -> Unit,
    onDeliver: (String) -> Unit,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    val boardFull = unlocked && active.size >= JobsMaxActiveSlots
    val penaltyDetails = active.joinToString(", ") { job ->
        UiStrings.t(
            "jobs.penaltyItem",
            mapOf("amount" to job.penalty.toString(), "name" to job.name),
        )
    }

    Surface(
        modifier
            .fillMaxSize()
            .testTag(ComposeUiTags.CONTRACTS_PANEL)
            .a11yPane("jobs.title")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("jobs.title"),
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
                if (!unlocked) {
                    Text(
                        lockedReason ?: UiStrings.t("common.locked"),
                        color = p.danger,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    return@Column
                }

                FsSectionHead(
                    title = UiStrings.t("jobs.active"),
                    meta = UiStrings.t(
                        "jobs.slots",
                        mapOf(
                            "used" to active.size.toString(),
                            "max" to JobsMaxActiveSlots.toString(),
                        ),
                    ),
                )

                if (active.isEmpty()) {
                    Text(
                        UiStrings.t("common.empty"),
                        color = p.muted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    active.forEach { job ->
                        ActiveJobCard(job = job, onDeliver = { onDeliver(job.contractId) })
                    }
                    if (penaltyDetails.isNotBlank()) {
                        Text(
                            UiStrings.t("jobs.penaltyNote", mapOf("details" to penaltyDetails)),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                            color = p.muted,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }

                FsSectionHead(
                    title = UiStrings.t("jobs.newOffers"),
                    meta = if (refreshTicksLeft > 0) {
                        UiStrings.t("jobs.refreshIn", mapOf("time" to formatJobClock(refreshTicksLeft)))
                    } else {
                        null
                    },
                )

                if (boardFull) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(p.rewardSoft)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FsStrokeIcon(FsIcons.Alert, tint = p.rewardText, size = 20.dp)
                        Text(
                            UiStrings.t("jobs.boardFull"),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 18.sp),
                            color = p.rewardText,
                        )
                    }
                }

                if (failStreak > 0) {
                    Text(
                        UiStrings.t("a11y.failStreak", mapOf("count" to failStreak.toString())),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (failStreak >= failStreakThreshold || contractBoardPressurePermille >= 1000) {
                            p.danger
                        } else {
                            p.muted
                        },
                    )
                }

                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(FsShell.CardRadius),
                    color = p.card,
                    shadowElevation = 4.dp,
                ) {
                    Column {
                        if (offers.isEmpty()) {
                            Text(
                                UiStrings.t("contracts.noOffers"),
                                modifier = Modifier.padding(16.dp),
                                color = p.muted,
                            )
                        } else {
                            offers.forEachIndexed { index, offer ->
                                JobOfferRow(
                                    offer = offer,
                                    onAccept = { onAccept(offer.offerId) },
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

                // Keep nearest-deadline cue available without cluttering the PNG shell.
                ticksUntilNearestContractDeadline?.let { ticks ->
                    Text(
                        UiStrings.t("jobs.left", mapOf("time" to formatJobClock(ticks))),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (ticks <= 200) p.danger else p.muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveJobCard(
    job: ActiveContractView,
    onDeliver: () -> Unit,
) {
    val p = LocalHarborPalette.current
    val urgent = job.ticksRemaining <= 200
    val remaining = (job.quantity - job.delivered).coerceAtLeast(0)
    val actionLabel = if (job.deliverEnabled) {
        UiStrings.t("jobs.deliverN", mapOf("count" to job.bagAvailable.coerceAtMost(remaining).coerceAtLeast(1).toString()))
    } else {
        UiStrings.t(
            "jobs.catchN",
            mapOf("count" to remaining.toString(), "item" to job.itemName),
        )
    }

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
            verticalAlignment = Alignment.Top,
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
                    job.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = p.ink,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    job.itemName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.muted,
                    modifier = Modifier.padding(top = 3.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (job.standing) {
                    Text(
                        UiStrings.t("contracts.standingStreak", mapOf("streak" to job.standingStreak.toString())),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            JobProgressDots(delivered = job.delivered, quantity = job.quantity)
            Text(
                UiStrings.t(
                    "jobs.progress",
                    mapOf(
                        "delivered" to job.delivered.toString(),
                        "quantity" to job.quantity.toString(),
                    ),
                ),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                color = p.ink,
            )
        }

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                FsStrokeIcon(FsIcons.Clock, tint = if (urgent) p.danger else p.ink, size = 16.dp)
                Text(
                    UiStrings.t("jobs.left", mapOf("time" to formatJobClock(job.ticksRemaining))),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (urgent) p.danger else p.ink2,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("+", fontWeight = FontWeight.Bold, color = p.ink)
                FsCoinIcon(mod = Modifier.size(14.dp))
                Text(
                    job.payout.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = p.ink,
                )
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onDeliver,
                enabled = job.deliverEnabled,
                modifier = Modifier.heightIn(min = 40.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = p.action,
                    contentColor = p.onAction,
                    disabledContainerColor = p.line2,
                    disabledContentColor = p.muted,
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
            ) {
                Text(
                    actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun JobProgressDots(delivered: Int, quantity: Int) {
    val p = LocalHarborPalette.current
    val count = quantity.coerceIn(1, 12)
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(count) { i ->
            Box(
                Modifier
                    .size(width = 18.dp, height = 8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (i < delivered) p.action else p.line2),
            )
        }
    }
}

@Composable
private fun JobOfferRow(
    offer: ContractOfferView,
    onAccept: () -> Unit,
) {
    val p = LocalHarborPalette.current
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
                .background(offerThumbBg(offer.itemId)),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(FsIcons.Fish, tint = offerThumbTint(offer.itemId), size = 22.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                offer.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                UiStrings.t(
                    "jobs.offerMeta",
                    mapOf(
                        "quantity" to offer.quantity.toString(),
                        "item" to offer.itemName,
                        "time" to formatJobClock(offer.durationTicks),
                    ),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
            offer.reason?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.danger,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("+", fontWeight = FontWeight.Bold, color = p.ink)
                FsCoinIcon(mod = Modifier.size(14.dp))
                Text(
                    offer.payout.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = p.ink,
                )
            }
            Box(
                Modifier
                    .padding(top = 8.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (offer.acceptEnabled) p.action else p.line2)
                    .clickable(enabled = offer.acceptEnabled, onClick = onAccept)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    UiStrings.t("jobs.accept"),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                    color = if (offer.acceptEnabled) Color.White else p.muted,
                )
            }
        }
    }
}

@Composable
private fun offerThumbBg(itemId: String): Color {
    val p = LocalHarborPalette.current
    return when {
        itemId.contains("fillet") || itemId.contains("portion") -> p.coralSoft
        itemId.contains("smoked") || itemId.contains("grill") -> p.rewardSoft
        else -> p.tealSoft
    }
}

@Composable
private fun offerThumbTint(itemId: String): Color {
    val p = LocalHarborPalette.current
    return when {
        itemId.contains("fillet") || itemId.contains("portion") -> p.coral
        itemId.contains("smoked") || itemId.contains("grill") -> p.rewardText
        else -> p.action
    }
}

internal fun formatJobClock(ticks: Int): String {
    val sec = formatRushSeconds(ticks).coerceAtLeast(0)
    return "%d:%02d".format(sec / 60, sec % 60)
}
