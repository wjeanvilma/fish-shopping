package com.willio.jeanvilma.fishshopping.ui.hud

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.UpgradeView
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsCoinIcon
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsSectionHead
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette

private enum class UpgradeFilter { All, Fishing, Kitchen, Carry, Staff }

/** Phase 5 — full Upgrades shell matching designs/mobile/png/05-upgrades.png. */
@Composable
internal fun UpgradePanel(
    upgrades: List<UpgradeView>,
    coins: Long,
    onBuy: (String) -> Unit,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    var filter by remember { mutableStateOf(UpgradeFilter.All) }
    var showOwned by remember { mutableStateOf(false) }

    val filtered = remember(upgrades, filter) {
        upgrades.filter { matchesFilter(it.id, filter) }
    }
    val ready = filtered.filter { !it.owned && (it.purchasable || isCoinsShort(it.reason)) }
    val coming = filtered.filter { !it.owned && !it.purchasable && !isCoinsShort(it.reason) }
    val owned = filtered.filter { it.owned }
    val featured = remember(ready) {
        ready.firstOrNull { it.id == "upgrade.bag_capacity_3" && it.purchasable }
            ?: ready.firstOrNull { it.purchasable }
    }
    val readyList = ready.filter { it.id != featured?.id }

    Surface(
        modifier
            .fillMaxSize()
            .testTag(ComposeUiTags.NAV_UPGRADES)
            .a11yPane("panels.upgrades")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("panels.upgrades"),
                coins = coins,
                onBack = onClose,
                onMenu = onMenu,
            )
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = FsShell.ScreenPadH),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    UpgradeFilter.entries.forEach { tab ->
                        val selected = filter == tab
                        val label = when (tab) {
                            UpgradeFilter.All -> UiStrings.t("upgrades.all")
                            UpgradeFilter.Fishing -> UiStrings.t("upgrades.fishing")
                            UpgradeFilter.Kitchen -> UiStrings.t("upgrades.kitchen")
                            UpgradeFilter.Carry -> UiStrings.t("upgrades.carry")
                            UpgradeFilter.Staff -> UiStrings.t("upgrades.staff")
                        }
                        Box(
                            Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) p.ink else p.card)
                                .border(
                                    width = if (selected) 0.dp else 1.5.dp,
                                    color = if (selected) Color.Transparent else p.line,
                                    shape = RoundedCornerShape(999.dp),
                                )
                                .clickable { filter = tab }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color.White else p.ink,
                            )
                        }
                    }
                }

                if (featured != null) {
                    UpgradeFeaturedCard(
                        upgrade = featured,
                        onBuy = { onBuy(featured.id) },
                        modifier = Modifier.padding(horizontal = FsShell.ScreenPadH),
                    )
                }

                if (readyList.isNotEmpty()) {
                    Column(Modifier.padding(horizontal = FsShell.ScreenPadH)) {
                        FsSectionHead(
                            title = UiStrings.t("upgrades.ready"),
                            meta = null,
                        )
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                UiStrings.t("upgrades.youHave"),
                                style = MaterialTheme.typography.labelMedium,
                                color = p.muted,
                            )
                            Spacer(Modifier.width(5.dp))
                            FsCoinIcon(mod = Modifier.size(14.dp))
                            Text(
                                " $coins",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = p.rewardText,
                            )
                        }
                        Surface(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(FsShell.CardRadius),
                            color = p.card,
                            shadowElevation = 4.dp,
                        ) {
                            Column {
                                readyList.forEachIndexed { index, u ->
                                    UpgradeReadyRow(
                                        upgrade = u,
                                        onBuy = { onBuy(u.id) },
                                    )
                                    if (index != readyList.lastIndex) {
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

                if (coming.isNotEmpty()) {
                    Column(Modifier.padding(horizontal = FsShell.ScreenPadH)) {
                        FsSectionHead(title = UiStrings.t("upgrades.comingUp"))
                        Surface(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(FsShell.CardRadius),
                            color = p.card,
                            shadowElevation = 4.dp,
                        ) {
                            Column {
                                coming.forEachIndexed { index, u ->
                                    UpgradeComingRow(upgrade = u)
                                    if (index != coming.lastIndex) {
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

                if (owned.isNotEmpty()) {
                    Row(
                        Modifier
                            .padding(horizontal = FsShell.ScreenPadH)
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(FsShell.CardRadius))
                            .clip(RoundedCornerShape(FsShell.CardRadius))
                            .background(p.card)
                            .clickable { showOwned = !showOwned }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(p.leafSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            FsStrokeIcon(FsIcons.Check, tint = p.leaf, size = 22.dp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                UiStrings.t("upgrades.ownedCount", mapOf("count" to owned.size.toString())),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = p.ink,
                            )
                            Text(
                                owned.joinToString { it.name },
                                style = MaterialTheme.typography.bodySmall,
                                color = p.muted,
                                maxLines = if (showOwned) 8 else 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 3.dp),
                            )
                        }
                        FsStrokeIcon(FsIcons.Chevron, tint = p.muted, size = 18.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun UpgradeFeaturedCard(
    upgrade: UpgradeView,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    Column(
        modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(FsShell.CardRadius))
            .clip(RoundedCornerShape(FsShell.CardRadius))
            .background(
                Brush.linearGradient(
                    listOf(Color.White, Color(0xFFFDF3DF)),
                ),
            )
            .padding(18.dp),
    ) {
        Text(
            UiStrings.t("upgrades.recommended").uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            ),
            color = p.action,
        )
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(
                    upgrade.name,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp),
                    color = p.ink,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    upgrade.description,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
                    color = p.muted,
                    modifier = Modifier.padding(top = 6.dp),
                )
                if (upgrade.id.contains("bag_capacity")) {
                    Row(
                        Modifier
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.coralSoft)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FsStrokeIcon(FsIcons.Bag, tint = p.coral, size = 14.dp)
                        Text(
                            UiStrings.t("upgrades.bagFullHint"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = p.danger,
                            maxLines = 2,
                        )
                    }
                }
            }
            Box(
                Modifier
                    .size(96.dp)
                    .padding(start = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(p.rewardSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    FsStrokeIcon(upgradeIcon(upgrade.id), tint = p.rewardText, size = 34.dp)
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FsCoinIcon(mod = Modifier.size(22.dp))
                Text(
                    upgrade.cost.toString(),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
                    color = p.ink,
                )
            }
            Button(
                onClick = onBuy,
                enabled = upgrade.purchasable,
                modifier = Modifier.heightIn(min = 46.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = p.action,
                    contentColor = p.onAction,
                    disabledContainerColor = p.line2,
                    disabledContentColor = p.muted,
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 26.dp),
            ) {
                Text(
                    UiStrings.t("upgrades.buy"),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun UpgradeReadyRow(
    upgrade: UpgradeView,
    onBuy: () -> Unit,
) {
    val p = LocalHarborPalette.current
    val missing = parseMissingCoins(upgrade.reason)
    val short = missing != null && !upgrade.purchasable
    val progress = if (missing != null && upgrade.cost > 0L) {
        ((upgrade.cost - missing).toFloat() / upgrade.cost.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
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
                .background(upgradeThumbBg(upgrade.id, muted = short)),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(
                upgradeIcon(upgrade.id),
                tint = if (short) p.muted else upgradeThumbTint(upgrade.id),
                size = 22.dp,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                upgrade.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                upgrade.description,
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
            missing?.takeIf { short }?.let { need ->
                Row(
                    Modifier.padding(top = 7.dp),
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
                                .fillMaxWidth(progress)
                                .background(p.reward),
                        )
                    }
                    Text(
                        UiStrings.t("upgrades.needMore", mapOf("count" to need.toString())),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                        ),
                        color = p.rewardText,
                    )
                }
            }
        }
        Box(
            Modifier
                .height(36.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (short) p.line2 else p.action)
                .clickable(enabled = upgrade.purchasable, onClick = onBuy)
                .padding(horizontal = 12.dp)
                .semantics {
                    contentDescription = UiStrings.t("upgrade.cost", mapOf("cost" to upgrade.cost.toString()))
                },
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                FsCoinIcon(mod = Modifier.size(14.dp))
                Text(
                    upgrade.cost.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (short) p.muted else Color.White,
                )
            }
        }
    }
}

@Composable
private fun UpgradeComingRow(upgrade: UpgradeView) {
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
                .background(p.line2),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(FsIcons.Lock, tint = p.muted, size = 20.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                upgrade.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                upgrade.reason ?: upgrade.description,
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
        FsStrokeIcon(FsIcons.Chevron, tint = p.muted, size = 18.dp)
    }
}

private fun matchesFilter(id: String, filter: UpgradeFilter): Boolean = when (filter) {
    UpgradeFilter.All -> true
    UpgradeFilter.Fishing -> id.contains("rod_") || id.contains("timing_") || id.contains("tide_") ||
        id.contains("side_pier") || id.contains("bait_")
    UpgradeFilter.Kitchen -> id.contains("cutter_") || id.contains("smoker_") || id.contains("harbor_") ||
        id.contains("machine_oil") || id.contains("display_case") || id.contains("fryer") ||
        id.contains("packer") || id.contains("chiller") || id.contains("grill") || id.contains("wholesale")
    UpgradeFilter.Carry -> id.contains("bag_capacity") || id.contains("ice_box")
    UpgradeFilter.Staff -> id.contains("staff_") || id.contains("shift_lead")
}

private fun isCoinsShort(reason: String?): Boolean =
    reason?.contains("more coins", ignoreCase = true) == true

private fun parseMissingCoins(reason: String?): Long? {
    if (reason == null) return null
    val match = Regex("""Need (\d+) more coins""", RegexOption.IGNORE_CASE).find(reason) ?: return null
    return match.groupValues.getOrNull(1)?.toLongOrNull()
}

private fun upgradeIcon(id: String): FsIcons = when {
    id.contains("bag_capacity") || id.contains("ice_box") -> FsIcons.Box
    id.contains("timing") -> FsIcons.Target
    id.contains("rod") || id.contains("tide") || id.contains("pier") -> FsIcons.Anchor
    id.contains("staff") || id.contains("shift") -> FsIcons.Users
    id.contains("cutter") || id.contains("harbor") || id.contains("smoker") -> FsIcons.Store
    else -> FsIcons.Up
}

@Composable
private fun upgradeThumbBg(id: String, muted: Boolean): Color {
    val p = LocalHarborPalette.current
    if (muted) return p.line2
    return when {
        id.contains("timing") -> p.coralSoft
        id.contains("rod") || id.contains("tide") || id.contains("pier") -> p.seaSoft
        id.contains("bag") || id.contains("ice") -> p.rewardSoft
        id.contains("staff") -> p.leafSoft
        else -> p.tealSoft
    }
}

@Composable
private fun upgradeThumbTint(id: String): Color {
    val p = LocalHarborPalette.current
    return when {
        id.contains("timing") -> p.coral
        id.contains("rod") || id.contains("tide") || id.contains("pier") -> p.water
        id.contains("bag") || id.contains("ice") -> p.rewardText
        id.contains("staff") -> p.leaf
        else -> p.action
    }
}
