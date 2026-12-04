package com.willio.jeanvilma.fishshopping.ui.hud

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.SpeciesBookEntryView
import com.willio.jeanvilma.fishshopping.core.sim.SpeciesBookView
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsCoinIcon
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette
import kotlin.math.roundToInt

/** Next remaining screen — Species book full shell (Collection destination). */
@Composable
internal fun SpeciesBookPanel(
    book: SpeciesBookView,
    coins: Long = 0L,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    var filter by remember { mutableStateOf("all") }
    var selectedId by remember { mutableStateOf<String?>(null) }
    val selected = book.entries.firstOrNull { it.speciesId == selectedId }
    val pct = if (book.total <= 0) 0 else ((book.discovered.toFloat() / book.total.toFloat()) * 100f).roundToInt()

    Surface(
        modifier
            .fillMaxSize()
            .testTag(ComposeUiTags.SPECIES_BOOK)
            .a11yPane(if (selected != null) "codex.detail" else "menu.speciesBook")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = if (selected != null) selected.name else UiStrings.t("menu.speciesBook"),
                coins = coins,
                onBack = {
                    if (selected != null) selectedId = null else onClose()
                },
                onMenu = onMenu,
            )
            if (selected != null) {
                SpeciesDetailBody(entry = selected, onBack = { selectedId = null })
            } else {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = FsShell.ScreenPadH)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CodexProgressCard(
                        discovered = book.discovered,
                        total = book.total,
                        pct = pct,
                    )

                    CodexFilterRow(
                        filter = filter,
                        families = book.families,
                        onSelect = { filter = it },
                    )

                    if (book.empty) {
                        Text(
                            UiStrings.t("codex.empty"),
                            style = MaterialTheme.typography.bodyLarge,
                            color = p.muted,
                        )
                    } else {
                        val filtered = book.entries.filter { entry ->
                            when (filter) {
                                "all" -> true
                                "logged" -> entry.discovered
                                "hidden" -> !entry.discovered
                                else -> entry.family == filter
                            }
                        }
                        Surface(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(FsShell.CardRadius),
                            color = p.card,
                            shadowElevation = 4.dp,
                        ) {
                            Column {
                                filtered.forEachIndexed { index, entry ->
                                    SpeciesListRow(
                                        entry = entry,
                                        onOpen = { selectedId = entry.speciesId },
                                    )
                                    if (index != filtered.lastIndex) {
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
    }
}

@Composable
private fun CodexProgressCard(
    discovered: Int,
    total: Int,
    pct: Int,
) {
    val p = LocalHarborPalette.current
    val fill = if (total <= 0) 0f else (discovered.toFloat() / total.toFloat()).coerceIn(0f, 1f)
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
            UiStrings.t("codex.progressTitle").uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
            ),
            color = Color.White.copy(alpha = 0.82f),
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                UiStrings.t(
                    "codex.discoveredCount",
                    mapOf(
                        "discovered" to discovered.toString(),
                        "total" to total.toString(),
                    ),
                ),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            Text(
                UiStrings.t("codex.progressMeta", mapOf("pct" to pct.toString())),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
        }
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
    }
}

@Composable
private fun CodexFilterRow(
    filter: String,
    families: List<String>,
    onSelect: (String) -> Unit,
) {
    val p = LocalHarborPalette.current
    val chips = buildList {
        add("all" to UiStrings.t("codex.filterAll"))
        add("logged" to UiStrings.t("codex.filterLogged"))
        add("hidden" to UiStrings.t("codex.filterHidden"))
        families.forEach { add(it to it.replaceFirstChar { c -> c.uppercase() }) }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        chips.forEach { (id, label) ->
            val selected = filter == id
            Box(
                Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) p.action else p.card)
                    .clickable { onSelect(id) }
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
    }
}

@Composable
private fun SpeciesListRow(
    entry: SpeciesBookEntryView,
    onOpen: () -> Unit,
) {
    val p = LocalHarborPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(speciesThumbBg(entry)),
            contentAlignment = Alignment.Center,
        ) {
            if (entry.discovered) {
                FsStrokeIcon(FsIcons.Fish, tint = speciesThumbTint(entry), size = 22.dp)
            } else {
                FsStrokeIcon(FsIcons.Lock, tint = p.muted, size = 20.dp)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                entry.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (entry.discovered) p.ink else p.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (entry.discovered) {
                    UiStrings.t(
                        "codex.caughtLine",
                        mapOf(
                            "catches" to entry.catches.toString(),
                            "rarity" to entry.rarityBand,
                        ),
                    )
                } else {
                    UiStrings.t("codex.notDiscoveredFamily", mapOf("family" to entry.family))
                },
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 3.dp),
            )
            if (entry.discovered) {
                entry.lore?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = p.ink2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            } else {
                entry.habitatHint?.let {
                    Text(
                        UiStrings.t("bag.hintLine", mapOf("hint" to it)),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
        Text(
            if (entry.discovered) UiStrings.t("codex.open") else "—",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (entry.discovered) p.action else p.muted,
        )
    }
}

@Composable
private fun SpeciesDetailBody(
    entry: SpeciesBookEntryView,
    onBack: () -> Unit,
) {
    val p = LocalHarborPalette.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FsShell.ScreenPadH)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(FsShell.CardRadius))
                .clip(RoundedCornerShape(FsShell.CardRadius))
                .background(p.card)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(speciesThumbBg(entry)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (entry.discovered) {
                        FsStrokeIcon(FsIcons.Fish, tint = speciesThumbTint(entry), size = 34.dp)
                    } else {
                        FsStrokeIcon(FsIcons.Lock, tint = p.muted, size = 28.dp)
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        entry.name,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = p.ink,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        buildString {
                            append(entry.family)
                            append(" · ")
                            append(entry.rarityBand)
                            if (entry.discovered) {
                                append(" · ")
                                append(formatCoins(entry.baseValue))
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.muted,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            if (entry.discovered) {
                entry.lore?.let {
                    Text(it, style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp), color = p.ink2)
                }
                entry.journalTip?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = p.action)
                }
                Text(
                    UiStrings.t("codex.mastery", mapOf("level" to entry.masteryLevel.toString())),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = p.ink,
                )
                Text(
                    entry.masteryXpToNext?.let {
                        UiStrings.t(
                            "codex.masteryXp",
                            mapOf(
                                "xp" to entry.masteryXp.toString(),
                                "toNext" to it.toString(),
                            ),
                        )
                    } ?: UiStrings.t("codex.masteryMax", mapOf("xp" to entry.masteryXp.toString())),
                    style = MaterialTheme.typography.bodySmall,
                    color = p.muted,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        "${entry.catches} caught",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = p.ink,
                    )
                    if (entry.catchValueEstimate > 0) {
                        Text("·", color = p.muted)
                        Text(
                            UiStrings.t(
                                "codex.dockValue",
                                mapOf("coins" to formatCoins(entry.catchValueEstimate)),
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = p.ink2,
                        )
                    }
                    entry.trophyBestSizePermille?.let { size ->
                        Text("·", color = p.muted)
                        Text(
                            UiStrings.t(
                                "codex.bestTrophy",
                                mapOf(
                                    "size" to size.toString(),
                                    "coins" to formatCoins(entry.trophyBestValueCoins ?: 0L),
                                ),
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = p.ink2,
                        )
                    }
                }
                if (entry.harborNames.isNotEmpty()) {
                    Text(
                        UiStrings.t("codex.harbors", mapOf("names" to entry.harborNames.joinToString(" · "))),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                    )
                }
                if (entry.recipeNames.isNotEmpty()) {
                    Text(
                        UiStrings.t("codex.recipes", mapOf("names" to entry.recipeNames.joinToString(" · "))),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted,
                    )
                }
                if (entry.baseSpeciesId != null) {
                    Text(
                        UiStrings.t("codex.rareForm"),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = p.action,
                    )
                }
            } else {
                Text(
                    UiStrings.t("codex.notDiscovered"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = p.muted,
                )
                entry.habitatHint?.let {
                    Text(
                        UiStrings.t("bag.hintLine", mapOf("hint" to it)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.ink2,
                    )
                }
            }
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start).heightIn(min = 48.dp),
        ) {
            Text(UiStrings.t("common.back"), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun speciesThumbBg(entry: SpeciesBookEntryView): Color {
    val p = LocalHarborPalette.current
    if (!entry.discovered) return p.line2
    return when (entry.rarityBand.lowercase()) {
        "legendary", "epic" -> p.rewardSoft
        "rare" -> p.coralSoft
        "uncommon" -> p.tealSoft
        else -> p.seaSoft
    }
}

@Composable
private fun speciesThumbTint(entry: SpeciesBookEntryView): Color {
    val p = LocalHarborPalette.current
    return when (entry.rarityBand.lowercase()) {
        "legendary", "epic" -> p.rewardText
        "rare" -> p.coral
        "uncommon" -> p.action
        else -> p.water
    }
}

internal fun speciesBookPercent(discovered: Int, total: Int): Int =
    if (total <= 0) 0 else ((discovered.toFloat() / total.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
