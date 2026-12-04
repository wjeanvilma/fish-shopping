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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.BankView
import com.willio.jeanvilma.fishshopping.core.sim.CosmeticIapOfferView
import com.willio.jeanvilma.fishshopping.core.sim.CosmeticPresentation
import com.willio.jeanvilma.fishshopping.core.sim.DailyGoalView
import com.willio.jeanvilma.fishshopping.core.sim.DecorOfferView
import com.willio.jeanvilma.fishshopping.core.sim.EndgameChallengeView
import com.willio.jeanvilma.fishshopping.core.sim.EndgameTierView
import com.willio.jeanvilma.fishshopping.core.sim.PrestigeView
import com.willio.jeanvilma.fishshopping.core.sim.QuestView
import com.willio.jeanvilma.fishshopping.core.sim.SeasonalEventBannerView
import com.willio.jeanvilma.fishshopping.core.sim.TrophySetView
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsCoinIcon
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsSectionHead
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette
import java.util.Calendar
import kotlin.math.roundToInt

/** Phase 7 — full Goals shell matching designs/mobile/png/07-goals.png. */
@Composable
internal fun QuestLogPanel(
    quests: List<QuestView>,
    prestigeUnlocked: Boolean,
    prestigeLockedReason: String?,
    harborRating: Int,
    prestige: List<PrestigeView>,
    unlockedCosmetics: List<String>,
    seasonalEvent: SeasonalEventBannerView?,
    bank: BankView,
    coins: Long,
    decorOffers: List<DecorOfferView>,
    cosmeticIapOffers: List<CosmeticIapOfferView>,
    decorPatienceBonusTicks: Int,
    trophySets: List<TrophySetView>,
    trophiesCount: Int,
    speciesDiscovered: Int,
    speciesTotal: Int,
    onOpenSpeciesBook: () -> Unit,
    onPurchaseDecor: (String) -> Unit,
    onPurchaseIapCosmetic: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    equippedCosmeticId: String?,
    previewCosmeticId: String?,
    onEquipCosmetic: (String) -> Unit,
    onUnequipCosmetic: () -> Unit,
    onPreviewCosmetic: (String) -> Unit,
    onClearPreview: () -> Unit,
    onTakeLoan: (String?) -> Unit,
    onRepayLoan: () -> Unit,
    onSetCoinGoal: (Long) -> Unit,
    dailyLoginStreak: Int,
    dailyGoals: List<DailyGoalView>,
    onClaimDailyGoal: (String) -> Unit,
    weeklyGoals: List<DailyGoalView>,
    onClaimWeeklyGoal: (String) -> Unit,
    endgameUnlocked: Boolean,
    endgameLockedReason: String?,
    endgameMarkCount: Int,
    endgameCrestCount: Int,
    endgameTiers: List<EndgameTierView>,
    endgameChallenges: List<EndgameChallengeView>,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
    onOpenMap: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    val mainQuest = remember(quests) {
        quests.firstOrNull { it.status == "active" }
            ?: quests.firstOrNull { it.status != "completed" }
            ?: quests.firstOrNull()
    }
    val claimable = remember(dailyGoals) { dailyGoals.filter { it.claimEnabled } }
    val claimTotal = claimable.sumOf { it.rewardCoins }
    val streakBonus = (dailyLoginStreak.coerceAtLeast(0) * 10L)
    val resetMeta = UiStrings.t("goals.resetsIn", mapOf("time" to localMidnightResetLabel()))
    var moreOpen by remember { mutableStateOf(false) }

    Surface(
        modifier
            .fillMaxSize()
            .a11yPane("goals.title")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("goals.title"),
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
                    .padding(bottom = if (claimable.isNotEmpty()) 8.dp else 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                mainQuest?.let { quest ->
                    MainQuestCard(quest = quest, onOpenMap = onOpenMap)
                }

                FsSectionHead(
                    title = UiStrings.t("goals.daily"),
                    meta = resetMeta,
                )

                StreakCard(
                    streak = dailyLoginStreak,
                    bonus = streakBonus,
                )

                if (dailyGoals.isEmpty()) {
                    Text(
                        UiStrings.t("goals.syncClock"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.muted,
                    )
                } else {
                    Surface(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(FsShell.CardRadius),
                        color = p.card,
                        shadowElevation = 4.dp,
                    ) {
                        Column {
                            dailyGoals.forEachIndexed { index, goal ->
                                DailyGoalRow(
                                    goal = goal,
                                    onClaim = { onClaimDailyGoal(goal.objectiveId) },
                                )
                                if (index != dailyGoals.lastIndex) {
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
                        if (moreOpen) UiStrings.t("common.close") else UiStrings.t("goals.more"),
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (moreOpen) {
                    GoalsMoreSection(
                        weeklyGoals = weeklyGoals,
                        onClaimWeeklyGoal = onClaimWeeklyGoal,
                        endgameUnlocked = endgameUnlocked,
                        endgameLockedReason = endgameLockedReason,
                        endgameMarkCount = endgameMarkCount,
                        endgameCrestCount = endgameCrestCount,
                        endgameTiers = endgameTiers,
                        endgameChallenges = endgameChallenges,
                        seasonalEvent = seasonalEvent,
                        bank = bank,
                        coins = coins,
                        onTakeLoan = onTakeLoan,
                        onRepayLoan = onRepayLoan,
                        onSetCoinGoal = onSetCoinGoal,
                        speciesDiscovered = speciesDiscovered,
                        speciesTotal = speciesTotal,
                        onOpenSpeciesBook = onOpenSpeciesBook,
                        trophiesCount = trophiesCount,
                        trophySets = trophySets,
                        quests = quests,
                        prestigeUnlocked = prestigeUnlocked,
                        prestigeLockedReason = prestigeLockedReason,
                        harborRating = harborRating,
                        unlockedCosmetics = unlockedCosmetics,
                        prestige = prestige,
                        decorOffers = decorOffers,
                        decorPatienceBonusTicks = decorPatienceBonusTicks,
                        onPurchaseDecor = onPurchaseDecor,
                        cosmeticIapOffers = cosmeticIapOffers,
                        onPurchaseIapCosmetic = onPurchaseIapCosmetic,
                        onRestorePurchases = onRestorePurchases,
                        equippedCosmeticId = equippedCosmeticId,
                        previewCosmeticId = previewCosmeticId,
                        onEquipCosmetic = onEquipCosmetic,
                        onUnequipCosmetic = onUnequipCosmetic,
                        onPreviewCosmetic = onPreviewCosmetic,
                        onClearPreview = onClearPreview,
                    )
                }
            }

            if (claimable.isNotEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = FsShell.ScreenPadH, vertical = 12.dp),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(10.dp, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.reward)
                            .clickable {
                                claimable.forEach { onClaimDailyGoal(it.objectiveId) }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FsStrokeIcon(FsIcons.Gift, tint = p.rewardText, size = 22.dp)
                            Text(
                                UiStrings.t(
                                    "goals.claimAll",
                                    mapOf(
                                        "count" to claimable.size.toString(),
                                        "coins" to claimTotal.toString(),
                                    ),
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = p.rewardText,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainQuestCard(
    quest: QuestView,
    onOpenMap: () -> Unit,
) {
    val p = LocalHarborPalette.current
    val target = quest.goalAtLeast.coerceAtLeast(1L)
    val pct = ((quest.progress.toDouble() / target.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
    val fill = (quest.progress.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val mapUnlock = quest.rewardUnlockNames.firstOrNull {
        it.contains("cove", ignoreCase = true) ||
            it.contains("harbor", ignoreCase = true) ||
            it.contains("map", ignoreCase = true) ||
            it.contains("route", ignoreCase = true)
    }
    val otherUnlock = quest.rewardUnlockNames.firstOrNull { it != mapUnlock }

    Box(
        Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(p.action, p.actionPress),
                ),
            )
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                UiStrings.t("goals.mainQuest").uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                ),
                color = Color.White.copy(alpha = 0.82f),
            )
            Text(
                quest.name,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                quest.description,
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                color = Color.White.copy(alpha = 0.9f),
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(fill)
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(p.reward),
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    UiStrings.t(
                        "goals.progressCoins",
                        mapOf(
                            "progress" to quest.progress.toString(),
                            "target" to target.toString(),
                        ),
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.9f),
                )
                Text(
                    UiStrings.t("goals.percent", mapOf("pct" to pct.toString())),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (quest.rewardCoins > 0) {
                    RewardChip {
                        FsCoinIcon(mod = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(quest.rewardCoins.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                mapUnlock?.let { name ->
                    RewardChip {
                        FsStrokeIcon(FsIcons.Map, tint = Color.White, size = 14.dp)
                        Spacer(Modifier.width(4.dp))
                        Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                    }
                }
                otherUnlock?.let { name ->
                    RewardChip {
                        FsStrokeIcon(FsIcons.Up, tint = Color.White, size = 14.dp)
                        Spacer(Modifier.width(4.dp))
                        Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                    }
                }
            }
            Box(
                Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White)
                    .clickable(onClick = onOpenMap),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FsStrokeIcon(FsIcons.Map, tint = p.actionPress, size = 18.dp)
                    Text(
                        UiStrings.t("goals.seeOnMap"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = p.actionPress,
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardChip(content: @Composable () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = { content() },
    )
}

@Composable
private fun StreakCard(streak: Int, bonus: Long) {
    val p = LocalHarborPalette.current
    val days = streak.coerceIn(0, 7)
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(FsShell.CardRadius))
            .clip(RoundedCornerShape(FsShell.CardRadius))
            .background(p.card)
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
            FsStrokeIcon(FsIcons.Flame, tint = Color(0xFFD4552A), size = 24.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                if (streak > 0) {
                    UiStrings.t("goals.streakTitle", mapOf("days" to streak.toString()))
                } else {
                    UiStrings.t("a11y.dailyGoalsSection")
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
            )
            Text(
                if (streak > 0) {
                    UiStrings.t("goals.streakBonus", mapOf("bonus" to bonus.toString()))
                } else {
                    UiStrings.t("goals.syncClock")
                },
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                modifier = Modifier.padding(top = 3.dp),
            )
            Row(
                Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                repeat(7) { i ->
                    Box(
                        Modifier
                            .width(18.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (i < days) p.reward else p.line2),
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyGoalRow(
    goal: DailyGoalView,
    onClaim: () -> Unit,
) {
    val p = LocalHarborPalette.current
    val fill = (goal.progress.toFloat() / goal.target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val icon = dailyGoalIcon(goal)
    val thumb = dailyGoalThumb(goal)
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
                .background(thumb.first),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(icon, tint = thumb.second, size = 22.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                goal.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                goal.description,
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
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
                            .fillMaxWidth(fill)
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.reward),
                    )
                }
                Text(
                    UiStrings.t(
                        "goals.progress",
                        mapOf(
                            "progress" to goal.progress.toString(),
                            "target" to goal.target.toString(),
                        ),
                    ),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = p.ink2,
                )
            }
        }
        when {
            goal.claimed -> {
                Text(
                    UiStrings.t("common.claimed"),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = p.action,
                )
            }
            goal.claimEnabled -> {
                Box(
                    Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(p.reward)
                        .clickable(onClick = onClaim)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        UiStrings.t("goals.claimPlus", mapOf("amount" to goal.rewardCoins.toString())),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = p.rewardText,
                    )
                }
            }
            else -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FsCoinIcon(mod = Modifier.size(14.dp))
                    Text(
                        goal.rewardCoins.toString(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = p.ink,
                    )
                }
            }
        }
    }
}

@Composable
private fun dailyGoalIcon(goal: DailyGoalView): FsIcons {
    val hay = "${goal.objectiveId} ${goal.name} ${goal.description}".lowercase()
    return when {
        "fish" in hay || "catch" in hay || "haul" in hay -> FsIcons.Fish
        "stock" in hay || "counter" in hay || "store" in hay || "pad" in hay -> FsIcons.Store
        "sale" in hay || "customer" in hay || "rush" in hay -> FsIcons.Users
        "job" in hay || "contract" in hay || "deliver" in hay -> FsIcons.Jobs
        else -> FsIcons.Target
    }
}

@Composable
private fun dailyGoalThumb(goal: DailyGoalView): Pair<Color, Color> {
    val p = LocalHarborPalette.current
    val hay = "${goal.objectiveId} ${goal.name}".lowercase()
    return when {
        "fish" in hay || "haul" in hay || "catch" in hay -> p.seaSoft to p.water
        "stock" in hay || "pad" in hay || "store" in hay -> p.tealSoft to p.action
        "rush" in hay || "sale" in hay || "customer" in hay -> p.coralSoft to p.coral
        "job" in hay || "contract" in hay -> p.rewardSoft to p.rewardText
        else -> p.leafSoft to p.leafInk
    }
}

@Composable
private fun GoalsMoreSection(
    weeklyGoals: List<DailyGoalView>,
    onClaimWeeklyGoal: (String) -> Unit,
    endgameUnlocked: Boolean,
    endgameLockedReason: String?,
    endgameMarkCount: Int,
    endgameCrestCount: Int,
    endgameTiers: List<EndgameTierView>,
    endgameChallenges: List<EndgameChallengeView>,
    seasonalEvent: SeasonalEventBannerView?,
    bank: BankView,
    coins: Long,
    onTakeLoan: (String?) -> Unit,
    onRepayLoan: () -> Unit,
    onSetCoinGoal: (Long) -> Unit,
    speciesDiscovered: Int,
    speciesTotal: Int,
    onOpenSpeciesBook: () -> Unit,
    trophiesCount: Int,
    trophySets: List<TrophySetView>,
    quests: List<QuestView>,
    prestigeUnlocked: Boolean,
    prestigeLockedReason: String?,
    harborRating: Int,
    unlockedCosmetics: List<String>,
    prestige: List<PrestigeView>,
    decorOffers: List<DecorOfferView>,
    decorPatienceBonusTicks: Int,
    onPurchaseDecor: (String) -> Unit,
    cosmeticIapOffers: List<CosmeticIapOfferView>,
    onPurchaseIapCosmetic: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    equippedCosmeticId: String?,
    previewCosmeticId: String?,
    onEquipCosmetic: (String) -> Unit,
    onUnequipCosmetic: () -> Unit,
    onPreviewCosmetic: (String) -> Unit,
    onClearPreview: () -> Unit,
) {
    val p = LocalHarborPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .testTag(ComposeUiTags.GOALS_WEEKLY)
                .semantics {
                    contentDescription = UiStrings.t("a11y.weeklyGoalsSection")
                    liveRegion = LiveRegionMode.Polite
                },
        ) {
            Column(Modifier.weight(1f)) {
                Text(UiStrings.t("a11y.weeklyGoalsSection"), fontWeight = FontWeight.SemiBold, color = p.ink)
                Text(UiStrings.t("goals.weeklyEmpty"), style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            Text(if (weeklyGoals.isNotEmpty()) "${weeklyGoals.size}" else "—", style = Tabular, color = p.ink2)
        }
        weeklyGoals.forEach { g ->
            CompactGoalLine(g, onClaim = { onClaimWeeklyGoal(g.objectiveId) })
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .testTag(ComposeUiTags.GOALS_ENDGAME)
                .semantics { contentDescription = UiStrings.t("a11y.endgameSection") },
        ) {
            Column(Modifier.weight(1f)) {
                Text(UiStrings.t("a11y.endgameSection"), fontWeight = FontWeight.SemiBold, color = p.ink)
                if (!endgameUnlocked) {
                    Text(endgameLockedReason ?: UiStrings.t("endgame.locked"), style = MaterialTheme.typography.bodySmall, color = p.danger)
                } else {
                    Text(
                        "${UiStrings.t("endgame.marks")} $endgameMarkCount · ${UiStrings.t("endgame.crests")} $endgameCrestCount",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                    )
                }
            }
            Text(if (endgameUnlocked) "Open" else "Locked", style = Tabular, color = if (endgameUnlocked) p.action else p.muted)
        }
        if (endgameUnlocked) {
            endgameTiers.forEach { tier ->
                Text("${tier.name} · ${tier.status}", fontWeight = FontWeight.SemiBold, color = p.ink)
                Text(tier.description, style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            endgameChallenges.forEach { ch ->
                Text(
                    "${ch.name} · ${if (ch.status == "completed") "Done" else "${ch.progress}/${ch.goalAtLeast}"}",
                    fontWeight = FontWeight.SemiBold,
                    color = p.ink,
                )
            }
        }

        seasonalEvent?.let { event ->
            Text(event.name, fontWeight = FontWeight.SemiBold, color = p.ink)
            Text(event.description, style = MaterialTheme.typography.bodySmall, color = p.muted)
            Text(
                "${formatRushSeconds(event.ticksRemaining)}s left",
                style = MaterialTheme.typography.bodySmall,
                color = p.action,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .testTag(ComposeUiTags.NEST_LOANS)
                .semantics { contentDescription = UiStrings.t("a11y.bankSection") },
        ) {
            Column(Modifier.weight(1f)) {
                Text(UiStrings.t("bank.title"), fontWeight = FontWeight.SemiBold, color = p.ink)
                if (!bank.unlocked) {
                    Text(bank.lockedReason ?: "Locked", style = MaterialTheme.typography.bodySmall, color = p.danger)
                } else if (bank.loanOwed > 0L) {
                    Text(
                        buildString {
                            append("Owed ${formatCoins(bank.loanOwed)}")
                            if (bank.loanOverdue) append(" · overdue")
                            else append(" · due in ${formatRushSeconds(bank.loanDueTicksLeft)}s")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                    )
                    Button(
                        onClick = onRepayLoan,
                        enabled = bank.canRepayLoan,
                        modifier = Modifier.padding(top = 4.dp).heightIn(min = 48.dp),
                    ) { Text("Repay · up to ${formatCoins(minOf(coins, bank.loanOwed))}") }
                } else {
                    bank.loanProducts.forEach { product ->
                        Text(
                            "${product.name} · borrow ${formatCoins(product.principal)} · repay ${formatCoins(product.repayAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.muted,
                        )
                        Button(
                            onClick = { onTakeLoan(product.id) },
                            enabled = product.canTake,
                            modifier = Modifier.padding(top = 4.dp).heightIn(min = 48.dp),
                        ) { Text("Take ${product.name}") }
                    }
                }
            }
            Text(UiStrings.t("bank.section"), style = Tabular, color = p.action)
        }

        Column {
            Text(UiStrings.t("bank.coinGoal"), fontWeight = FontWeight.SemiBold, color = p.ink)
            Text(
                when {
                    bank.coinGoal <= 0L -> "Pick a savings target"
                    bank.coinGoalCelebrated -> "Reached ${formatCoins(bank.coinGoal)}"
                    else -> "${formatCoins(coins)} / ${formatCoins(bank.coinGoal)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
            )
            if (bank.coinGoal > 0L && !bank.coinGoalCelebrated) {
                LinearProgressIndicator(
                    progress = { (coins.toFloat() / bank.coinGoal.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                bank.goalPresets.forEach { amount ->
                    TextButton(onClick = { onSetCoinGoal(amount) }, modifier = Modifier.heightIn(min = 40.dp)) {
                        Text(formatCoins(amount), fontWeight = if (bank.coinGoal == amount) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
                if (bank.coinGoal > 0L) {
                    TextButton(onClick = { onSetCoinGoal(0L) }, modifier = Modifier.heightIn(min = 40.dp)) {
                        Text(UiStrings.t("common.clear"))
                    }
                }
            }
        }

        Text(UiStrings.t("panels.codex"), fontWeight = FontWeight.SemiBold, color = p.ink)
        Text("$speciesDiscovered/$speciesTotal discovered", style = MaterialTheme.typography.bodySmall, color = p.muted)
        Button(onClick = onOpenSpeciesBook, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(UiStrings.t("codex.openJournal"))
        }

        Text(UiStrings.t("trophy.title"), fontWeight = FontWeight.SemiBold, color = p.ink)
        Text("$trophiesCount species mounted", style = MaterialTheme.typography.bodySmall, color = p.muted)
        trophySets.forEach { set ->
            Text("${set.name} · ${if (set.completed) "Done" else "${set.mounted}/${set.total}"}", color = p.ink)
        }

        quests.forEach { q ->
            Text(
                "${q.name} · ${when (q.status) {
                    "completed" -> "Done"
                    "locked" -> "Locked"
                    else -> "${q.progress}/${q.goalAtLeast}"
                }}",
                fontWeight = FontWeight.SemiBold,
                color = p.ink,
            )
            Text(q.description, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }

        Text(UiStrings.t("prestige.title"), fontWeight = FontWeight.Bold, color = p.ink)
        if (!prestigeUnlocked) {
            Text(prestigeLockedReason ?: "Locked", style = MaterialTheme.typography.bodySmall, color = p.danger)
        } else {
            Text(
                "Harbor rating ${UiStrings.t("hud.star").repeat(harborRating.coerceIn(0, 5))}",
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
            )
            if (unlockedCosmetics.isNotEmpty()) {
                Text("Banners: ${unlockedCosmetics.joinToString(" · ")}", style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
            prestige.forEach { pr ->
                Text("${pr.name} · ${pr.status}", fontWeight = FontWeight.SemiBold, color = p.ink)
                val bits = prestigeRewardBits(pr)
                if (bits.isNotEmpty()) {
                    Text(UiStrings.t("goals.reward", mapOf("bits" to bits.joinToString(" · "))), style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
            }
        }

        Text(UiStrings.t("decor.title"), fontWeight = FontWeight.Bold, color = p.ink)
        Text(
            buildString {
                append("Placable cosmetics")
                if (decorPatienceBonusTicks > 0) append(" · +$decorPatienceBonusTicks customer patience")
            },
            style = MaterialTheme.typography.bodySmall,
            color = p.muted,
        )
        decorOffers.forEach { d ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(d.name, fontWeight = FontWeight.SemiBold, color = p.ink)
                    Text(d.description, style = MaterialTheme.typography.bodySmall, color = p.muted)
                }
                if (d.status == "owned") {
                    Text(UiStrings.t("common.owned"), style = Tabular, color = p.action)
                } else {
                    Button(onClick = { onPurchaseDecor(d.id) }, enabled = d.canAfford, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(UiStrings.t("common.buy"))
                    }
                }
            }
        }

        Text(UiStrings.t("cosmetics.title"), fontWeight = FontWeight.SemiBold, color = p.ink)
        TextButton(onClick = onRestorePurchases, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(UiStrings.t("settings.restorePurchases"))
        }
        cosmeticIapOffers.forEach { c ->
            val owned = c.status == "owned"
            val equipped = equippedCosmeticId == c.grantsCosmetic
            val previewing = previewCosmeticId == c.grantsCosmetic
            Text(c.title, fontWeight = FontWeight.SemiBold, color = p.ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { if (previewing) onClearPreview() else onPreviewCosmetic(c.grantsCosmetic) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(if (previewing) "Clear preview" else "Preview") }
                if (owned) {
                    Button(
                        onClick = { if (equipped) onUnequipCosmetic() else onEquipCosmetic(c.grantsCosmetic) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text(if (equipped) "Unequip" else "Equip") }
                } else {
                    Button(onClick = { onPurchaseIapCosmetic(c.sku) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(UiStrings.t("common.buy"))
                    }
                }
            }
        }
        unlockedCosmetics.filter { id -> cosmeticIapOffers.none { it.grantsCosmetic == id } }.forEach { id ->
            val equipped = equippedCosmeticId == id
            val previewing = previewCosmeticId == id
            Text(CosmeticPresentation.titleFor(id), fontWeight = FontWeight.SemiBold, color = p.ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { if (previewing) onClearPreview() else onPreviewCosmetic(id) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(if (previewing) "Clear preview" else "Preview") }
                Button(
                    onClick = { if (equipped) onUnequipCosmetic() else onEquipCosmetic(id) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(if (equipped) "Unequip" else "Equip") }
            }
        }
    }
}

@Composable
private fun CompactGoalLine(goal: DailyGoalView, onClaim: () -> Unit) {
    val p = LocalHarborPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(goal.name, fontWeight = FontWeight.SemiBold, color = p.ink)
            Text(goal.description, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
        when {
            goal.claimed -> Text(UiStrings.t("common.claimed"), style = Tabular, color = p.action)
            goal.claimEnabled -> Button(onClick = onClaim, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(UiStrings.t("common.claim"))
            }
            else -> Text("${goal.progress}/${goal.target}", style = Tabular, color = p.ink2)
        }
    }
}

internal fun localMidnightResetLabel(): String {
    val now = Calendar.getInstance()
    val midnight = (now.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val ms = (midnight.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
    val hours = ms / 3_600_000L
    val minutes = (ms % 3_600_000L) / 60_000L
    return "${hours}h ${minutes}m"
}
