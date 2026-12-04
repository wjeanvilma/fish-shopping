package com.willio.jeanvilma.fishshopping.ui.hud

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.OfflineReport
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsButton
import com.willio.jeanvilma.fishshopping.ui.shell.FsButtonStyle
import com.willio.jeanvilma.fishshopping.ui.shell.FsChip
import com.willio.jeanvilma.fishshopping.ui.shell.FsChipTone
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette

/** Final remaining shell — Offline / away summary full screen. */
@Composable
internal fun OfflineSummaryPanel(
    report: OfflineReport,
    coins: Long = 0L,
    onContinue: () -> Unit,
    onMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    val duration = formatAwayDuration(report.elapsedMillis)
    val lines = offlineSummaryLines(report)

    Surface(
        modifier
            .fillMaxSize()
            .testTag(ComposeUiTags.OFFLINE_ROOT)
            .a11yPane("offline.title")
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = UiStrings.t("a11y.offlineSummaryLive")
            }
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("offline.title"),
                coins = coins,
                onBack = onContinue,
                onMenu = onMenu,
            )
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = FsShell.ScreenPadH)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.verticalGradient(listOf(p.action, p.actionPress)))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        UiStrings.t("panels.offline").uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.0.sp,
                        ),
                        color = Color.White.copy(alpha = 0.82f),
                    )
                    Text(
                        UiStrings.t("offline.awayFor", mapOf("duration" to duration)),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        UiStrings.t("offline.subtitle"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (report.capped) {
                            FsChip(UiStrings.t("offline.capped"), tone = FsChipTone.Gold)
                        }
                        if (offlineNestJournalActive(report)) {
                            FsChip(UiStrings.t("offline.nestJournal"), tone = FsChipTone.Teal)
                        }
                    }
                }

                Text(
                    UiStrings.t("offline.staffKeptRunning"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = p.ink,
                    modifier = Modifier.semantics {
                        contentDescription = UiStrings.t("a11y.offlineSection")
                    },
                )

                if (offlineNestJournalActive(report)) {
                    Text(
                        UiStrings.t("offline.nestJournalDetail"),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                        modifier = Modifier.semantics {
                            contentDescription = UiStrings.t("a11y.offlineNestJournal")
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
                        lines.forEachIndexed { index, line ->
                            OfflineLineRow(line = line, index = index)
                            if (index != lines.lastIndex) {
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

            FsButton(
                label = UiStrings.t("common.continue"),
                onClick = onContinue,
                style = FsButtonStyle.Primary,
                large = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FsShell.ScreenPadH)
                    .padding(bottom = 24.dp)
                    .testTag(ComposeUiTags.OFFLINE_CONTINUE),
                leading = { FsStrokeIcon(FsIcons.Check, tint = p.onAction, size = 16.dp) },
            )
        }
    }
}

@Composable
private fun OfflineLineRow(line: String, index: Int) {
    val p = LocalHarborPalette.current
    val icon = when (index % 4) {
        0 -> FsIcons.Spark
        1 -> FsIcons.Fish
        2 -> FsIcons.Users
        else -> FsIcons.Clock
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
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(p.tealSoft),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(icon, tint = p.action, size = 18.dp)
        }
        Text(
            line,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = p.ink,
            modifier = Modifier.weight(1f),
        )
    }
}

internal fun offlineNestJournalActive(report: OfflineReport): Boolean =
    report.loanRepaid > 0L ||
        report.contractRevenue > 0L ||
        report.rivalSalesStolen > 0L ||
        report.endgameSigilsEarned > 0L

internal fun offlineSummaryLines(report: OfflineReport): List<String> = buildList {
    if (report.coinsDelta != 0L) {
        val delta = "${if (report.coinsDelta > 0) "+" else ""}${formatCoins(report.coinsDelta)}"
        add(UiStrings.t("offline.coinsLine", mapOf("delta" to delta)))
    }
    if (report.sales > 0) add(UiStrings.t("offline.salesLine", mapOf("count" to report.sales.toString())))
    if (report.workerFishCaught > 0) {
        add(UiStrings.t("offline.staffFish", mapOf("count" to report.workerFishCaught.toString())))
    }
    if (report.workerItemsMoved > 0) {
        add(UiStrings.t("offline.staffMoved", mapOf("count" to report.workerItemsMoved.toString())))
    }
    if (report.journalLines.isNotEmpty()) addAll(report.journalLines)
    if (isEmpty() && !report.hadActivity) add(UiStrings.t("offline.quietShift"))
}
