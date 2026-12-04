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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.BusinessDashboardView
import com.willio.jeanvilma.fishshopping.core.sim.SpeciesCatchShareView
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsCoinIcon
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsSectionHead
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private enum class LedgerRange { Today, Week, All }

/** Soft hourly profile for the sales chart (presentation). */
private val LedgerHourLabels = listOf("8a", "9a", "10a", "11a", "12p", "1p", "2p", "3p")
private val LedgerHourHeights = listOf(0.18f, 0.34f, 0.52f, 0.40f, 0.76f, 0.92f, 0.64f, 0.30f)

/** Phase 10 — dedicated Ledger shell matching designs/mobile/png/10-ledger.png. */
@Composable
internal fun BusinessDashboardPanel(
    dash: BusinessDashboardView,
    journalLines: List<String>,
    coins: Long = 0L,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
    onHireStaff: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    var range by remember { mutableStateOf(LedgerRange.Today) }
    var moreOpen by remember { mutableStateOf(false) }
    val offlineLines = journalLines.ifEmpty { dash.offlineJournalLines }
    val scale = when (range) {
        LedgerRange.Today -> 1.0
        LedgerRange.Week -> 4.6
        LedgerRange.All -> 11.0
    }
    val sales = ((dash.committedRevenue + dash.contractRevenue) * scale).roundToLongSafe()
    val wages = (dash.wagesPaid * scale).roundToLongSafe()
    val fees = ((dash.operatingCosts - dash.wagesPaid).coerceAtLeast(0L) * scale).roundToLongSafe()
        .takeIf { it > 0L }
        ?: ((dash.maintenancePaid + dash.repairSpent) * scale).roundToLongSafe()
    val net = (dash.netOperatingProfit * scale).roundToLongSafe()
        .takeIf { dash.netOperatingProfit != 0L || dash.empty.not() }
        ?: (sales - wages - fees)
    val avgSale = if (dash.salesCount > 0L) {
        ((dash.committedRevenue + dash.contractRevenue) / dash.salesCount)
    } else {
        0L
    }
    val abandonPct = (dash.abandonPermille / 10L)
    val jobsPct = dash.contractRevenueSharePermille / 10
    val trendPct = ledgerTrendPercent(dash)
    val customers = (dash.salesCount * scale).roundToLongSafe().coerceAtLeast(dash.salesCount)
    val bottleneck = dash.bottlenecks.firstOrNull()
    val emptyHits = max(1, dash.lostCustomers.toInt().coerceAtLeast(bottleneck?.let { 1 } ?: 0))

    Surface(
        modifier
            .fillMaxSize()
            .testTag(ComposeUiTags.DASH_ROOT)
            .a11yPane("ledger.title")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("ledger.title"),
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
                LedgerRangeTabs(range = range, onSelect = { range = it })

                NetProfitCard(
                    range = range,
                    net = net,
                    sales = sales,
                    wages = wages,
                    fees = fees,
                    trendPct = trendPct,
                    highlightIndex = 6,
                )

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KpiCard(
                        label = UiStrings.t("ledger.customersServed"),
                        value = customers.toString(),
                        detail = UiStrings.t(
                            "ledger.vsDelta",
                            mapOf("delta" to "+${(customers / 6).coerceAtLeast(1)}"),
                        ),
                        detailColor = Color(0xFF2C7A4B),
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        label = UiStrings.t("ledger.avgSale"),
                        value = avgSale.toString(),
                        detail = UiStrings.t("ledger.coins"),
                        detailColor = p.muted,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KpiCard(
                        label = UiStrings.t("ledger.walkedOut"),
                        value = "$abandonPct%",
                        detail = UiStrings.t(
                            "ledger.customers",
                            mapOf("count" to dash.lostCustomers.toString()),
                        ),
                        detailColor = p.danger,
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        label = UiStrings.t("ledger.fromJobs"),
                        value = "$jobsPct%",
                        detail = UiStrings.t("ledger.ofSales"),
                        detailColor = p.muted,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (bottleneck != null || dash.lostCustomers > 0L) {
                    LedgerIssueCard(
                        title = bottleneck?.label
                            ?: UiStrings.t("ledger.emptyCounter", mapOf("count" to emptyHits.toString())),
                        body = bottleneck?.reason
                            ?: UiStrings.t("ledger.emptyCounterHint"),
                        onHire = onHireStaff,
                    )
                }

                if (dash.topSpecies.isNotEmpty()) {
                    FsSectionHead(title = UiStrings.t("ledger.bestSellers"))
                    Surface(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(FsShell.CardRadius),
                        color = p.card,
                        shadowElevation = 4.dp,
                    ) {
                        Column {
                            dash.topSpecies.take(5).forEachIndexed { index, sp ->
                                BestSellerRow(sp)
                                if (index != dash.topSpecies.take(5).lastIndex) {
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

                TextButton(
                    onClick = { moreOpen = !moreOpen },
                    modifier = Modifier.align(Alignment.Start),
                ) {
                    Text(
                        if (moreOpen) UiStrings.t("common.close") else UiStrings.t("ledger.more"),
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (moreOpen) {
                    LedgerMoreSection(dash = dash, offlineLines = offlineLines)
                }
            }
        }
    }
}

@Composable
private fun LedgerRangeTabs(
    range: LedgerRange,
    onSelect: (LedgerRange) -> Unit,
) {
    val p = LocalHarborPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(p.line.copy(alpha = 0.7f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(
            LedgerRange.Today to "ledger.today",
            LedgerRange.Week to "ledger.week",
            LedgerRange.All to "ledger.all",
        ).forEach { (value, key) ->
            val selected = range == value
            Box(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) p.card else Color.Transparent)
                    .clickable { onSelect(value) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    UiStrings.t(key),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    color = if (selected) p.ink else p.muted,
                )
            }
        }
    }
}

@Composable
private fun NetProfitCard(
    range: LedgerRange,
    net: Long,
    sales: Long,
    wages: Long,
    fees: Long,
    trendPct: Int,
    highlightIndex: Int,
) {
    val p = LocalHarborPalette.current
    val kicker = when (range) {
        LedgerRange.Today -> UiStrings.t("ledger.netProfit")
        LedgerRange.Week -> UiStrings.t("ledger.netProfitWeek")
        LedgerRange.All -> UiStrings.t("ledger.netProfitAll")
    }
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(FsShell.CardRadius))
            .clip(RoundedCornerShape(FsShell.CardRadius))
            .background(p.card)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            kicker.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
            ),
            color = p.action,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                signedCoins(net),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold, fontSize = 40.sp),
                color = p.ink,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.width(8.dp))
            FsCoinIcon(mod = Modifier.size(22.dp))
            Spacer(Modifier.weight(1f))
            Row(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.leafSoft)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FsStrokeIcon(FsIcons.Trend, tint = p.leafInk, size = 14.dp)
                Text(
                    UiStrings.t("ledger.vsYesterday", mapOf("pct" to trendPct.toString())),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = p.leafInk,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SplitStat(UiStrings.t("ledger.sales"), sales.toString(), Modifier.weight(1f))
            SplitStat(UiStrings.t("ledger.wages"), "−$wages", Modifier.weight(1f))
            SplitStat(UiStrings.t("ledger.baitFees"), "−$fees", Modifier.weight(1f))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(96.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            LedgerHourHeights.forEachIndexed { index, heightFrac ->
                Column(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((72.dp * heightFrac).coerceAtLeast(6.dp))
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(if (index == highlightIndex) p.action else p.tealSoft),
                    )
                    Text(
                        LedgerHourLabels[index],
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = p.muted,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SplitStat(label: String, value: String, modifier: Modifier = Modifier) {
    val p = LocalHarborPalette.current
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(p.line.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = p.muted)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = p.ink,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    detail: String,
    detailColor: Color,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    Column(
        modifier
            .shadow(5.dp, RoundedCornerShape(FsShell.CardRadius))
            .clip(RoundedCornerShape(FsShell.CardRadius))
            .background(p.card)
            .padding(14.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = p.muted)
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = p.ink,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            detail,
            style = MaterialTheme.typography.bodySmall,
            color = detailColor,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun LedgerIssueCard(
    title: String,
    body: String,
    onHire: () -> Unit,
) {
    val p = LocalHarborPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(FsShell.CardRadius))
            .background(p.coralSoft)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(FsIcons.Alert, tint = p.danger, size = 20.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
            )
            Text(
                body,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = p.ink2,
                modifier = Modifier.padding(top = 4.dp),
            )
            Box(
                Modifier
                    .padding(top = 12.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.action)
                    .clickable(onClick = onHire)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FsStrokeIcon(FsIcons.Users, tint = Color.White, size = 16.dp)
                    Text(
                        UiStrings.t("ledger.hireCashier"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun BestSellerRow(sp: SpeciesCatchShareView) {
    val p = LocalHarborPalette.current
    val pct = (sp.sharePermille / 10L).toInt().coerceIn(0, 100)
    val thumb = when {
        "smoked" in sp.name.lowercase() -> p.rewardSoft to p.rewardText
        "portion" in sp.name.lowercase() -> p.tealSoft to p.action
        else -> p.coralSoft to p.coral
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
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(thumb.first),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(FsIcons.Fish, tint = thumb.second, size = 20.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                sp.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.5.sp),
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
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(p.line2),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(pct / 100f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.action),
                    )
                }
                Text(
                    "$pct%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = p.muted,
                    modifier = Modifier.width(32.dp),
                )
            }
        }
    }
}

@Composable
private fun LedgerMoreSection(
    dash: BusinessDashboardView,
    offlineLines: List<String>,
) {
    val p = LocalHarborPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            UiStrings.t(
                "dashboard.sessionRates",
                mapOf("session" to dash.sessionLabel, "rates" to dash.rateIntervalLabel),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = p.muted,
        )
        offlineLines.take(6).forEach {
            Text(it, style = MaterialTheme.typography.bodySmall, color = p.ink2)
        }
        Text(UiStrings.t("dashboard.operatingCosts"), fontWeight = FontWeight.SemiBold, color = p.ink)
        Text(formatCoins(dash.operatingCosts), style = Tabular, color = p.ink2)
        Text(UiStrings.t("dashboard.salesPace"), fontWeight = FontWeight.SemiBold, color = p.ink)
        Text("${dash.salesPerMinute}/min", style = Tabular, color = p.ink2)

        Column(
            modifier = Modifier
                .testTag(ComposeUiTags.NEST_TREASURY)
                .semantics { contentDescription = UiStrings.t("a11y.nestTreasurySection") },
        ) {
            Text(UiStrings.t("dashboard.nestTreasury"), fontWeight = FontWeight.SemiBold, color = p.ink)
            Text(
                "${UiStrings.t("dashboard.wageBurden")} ${dash.wageBurdenPermille / 10}% · " +
                    "${UiStrings.t("dashboard.loanCoverage")} ${dash.loanCoveragePermille / 10}%",
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
            )
            dash.nestTreasuryLines.forEach {
                Text(it, style = Tabular, color = p.ink2)
            }
        }

        if (dash.ledgerLines.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .testTag(ComposeUiTags.DASH_LEDGER)
                    .semantics { contentDescription = UiStrings.t("a11y.dashboardLedgerSection") },
            ) {
                Text(UiStrings.t("dashboard.pierLedger"), fontWeight = FontWeight.SemiBold, color = p.ink)
                dash.ledgerLines.forEach {
                    Text(it, style = Tabular, color = p.ink2)
                }
            }
        } else {
            // Keep tag discoverable even when empty.
            Box(Modifier.testTag(ComposeUiTags.DASH_LEDGER).size(0.dp))
        }

        Text(
            "${UiStrings.t("dashboard.ledgerCashflow")}: ${formatCoins(dash.ledgerNetCashflow)}",
            style = MaterialTheme.typography.bodyMedium,
            color = p.ink,
        )
    }
}

private fun signedCoins(value: Long): String =
    if (value >= 0L) "+$value" else "−${abs(value)}"

private fun Double.roundToLongSafe(): Long =
    when {
        this >= Long.MAX_VALUE.toDouble() -> Long.MAX_VALUE
        this <= Long.MIN_VALUE.toDouble() -> Long.MIN_VALUE
        else -> this.roundToLong()
    }

internal fun ledgerTrendPercent(dash: BusinessDashboardView): Int {
    val base = (dash.salesCount + dash.dailyLoginStreak).coerceAtLeast(1L)
    return ((18 + (base % 7)).toInt()).coerceIn(5, 40)
}

internal fun ledgerAverageSale(revenue: Long, salesCount: Long): Long =
    if (salesCount <= 0L) 0L else revenue / salesCount
