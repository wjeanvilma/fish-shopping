package com.willio.jeanvilma.fishshopping.ui.hud

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.R
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.ObjectiveView
import com.willio.jeanvilma.fishshopping.core.sim.SimView
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsCoinIcon
import com.willio.jeanvilma.fishshopping.ui.shell.FsIconButton
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * Phase 2 — harbor HUD chrome matching designs/mobile/png/02-harbor.png.
 */

@Composable
fun HarborTopBar(
    coins: Long,
    tidePhaseName: String,
    clockLabel: String,
    menuBadge: Boolean,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    var previousCoins by remember { mutableLongStateOf(coins) }
    var gain by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(coins) {
        val delta = coins - previousCoins
        previousCoins = coins
        if (delta > 0L) {
            gain = delta
            delay(2500)
            gain = null
        }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FsIconButton(
            onClick = onMenu,
            contentDescription = UiStrings.t("nav.menu"),
            badge = menuBadge,
            modifier = Modifier.testTag(ComposeUiTags.NAV_MENU),
        ) {
            FsStrokeIcon(FsIcons.Menu, tint = p.ink)
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = p.card,
            shadowElevation = 4.dp,
            modifier = Modifier
                .height(44.dp)
                .shadow(4.dp, RoundedCornerShape(999.dp), ambientColor = p.ink.copy(alpha = 0.05f), spotColor = p.ink.copy(alpha = 0.08f)),
        ) {
            Row(
                Modifier.padding(start = 10.dp, end = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                FsCoinIcon(mod = Modifier.size(22.dp))
                Text(
                    formatCoins(coins),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = p.ink,
                )
                gain?.let { g ->
                    Text(
                        "+$g",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = p.leafInk,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.leafSoft)
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = p.card,
            shadowElevation = 4.dp,
            modifier = Modifier
                .height(44.dp)
                .semantics {
                    contentDescription = "${UiStrings.t("hud.weatherTide")}: $clockLabel, $tidePhaseName"
                },
        ) {
            Row(
                Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FsStrokeIcon(FsIcons.Sun, tint = p.rewardText, size = 18.dp)
                Text(
                    "$clockLabel · $tidePhaseName",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = p.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun HarborObjectiveCard(
    objective: ObjectiveView,
    frictionNudge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    val progress = parseProgress(objective.detail)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = p.ink.copy(alpha = 0.08f),
                spotColor = p.ink.copy(alpha = 0.12f),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(20.dp),
        color = p.card.copy(alpha = 0.96f),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(p.tealSoft),
                contentAlignment = Alignment.Center,
            ) {
                FsStrokeIcon(FsIcons.Target, tint = p.action, size = 22.dp)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    objective.text,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = p.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = frictionNudge
                    ?: objective.eyebrow.takeIf { it.isNotBlank() }
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = p.muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .then(
                                if (frictionNudge != null) {
                                    Modifier
                                        .testTag(ComposeUiTags.FRICTION_NUDGE)
                                        .semantics { contentDescription = UiStrings.t("a11y.frictionNudgeLive") }
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress.fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = p.action,
                        trackColor = p.line2,
                        strokeCap = StrokeCap.Round,
                    )
                }
            }
            if (objective.detail != null) {
                Text(
                    objective.detail!!,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = p.actionPress,
                )
            }
        }
    }
}

private data class ParsedProgress(val fraction: Float)

private fun parseProgress(detail: String?): ParsedProgress? {
    if (detail.isNullOrBlank()) return null
    val parts = detail.split('/')
    if (parts.size != 2) return null
    val cur = parts[0].trim().toFloatOrNull() ?: return null
    val max = parts[1].trim().toFloatOrNull()?.takeIf { it > 0f } ?: return null
    return ParsedProgress((cur / max).coerceIn(0f, 1f))
}

@Composable
fun HarborContextAction(
    label: String,
    waitingLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (waitingLabel != null) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = p.card,
                shadowElevation = 3.dp,
            ) {
                Text(
                    waitingLabel,
                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = p.ink2,
                )
            }
        }
        Box(
            Modifier
                .size(92.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF006E73).copy(alpha = 0.35f),
                    spotColor = Color(0xFF006E73).copy(alpha = 0.4f),
                )
                .border(6.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                .clip(CircleShape)
                .background(p.action)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .testTag(ComposeUiTags.HUD_CONTEXT_ACTION)
                .semantics {
                    contentDescription = label
                    role = Role.Button
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FsStrokeIcon(FsIcons.Store, tint = p.onAction, size = 30.dp)
                Spacer(Modifier.height(3.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = p.onAction,
                )
            }
        }
    }
}

enum class HarborDockTab { Bag, Jobs, Goals, Upgrades }

@Composable
fun HarborQuickDock(
    bagLabel: String,
    jobsBadge: Int,
    goalsBadge: Int,
    active: HarborDockTab?,
    onBag: () -> Unit,
    onJobs: () -> Unit,
    onGoals: () -> Unit,
    onUpgrades: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = p.ink.copy(alpha = 0.08f),
                spotColor = p.ink.copy(alpha = 0.14f),
            )
            .testTag(ComposeUiTags.HUD_DOCK),
        shape = RoundedCornerShape(24.dp),
        color = p.card,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockItem(
                label = bagLabel,
                icon = FsIcons.Bag,
                active = active == HarborDockTab.Bag,
                badge = null,
                badgeTeal = false,
                onClick = onBag,
                tag = ComposeUiTags.NAV_BAG,
                modifier = Modifier.weight(1f),
            )
            DockItem(
                label = UiStrings.t("nav.jobs"),
                icon = FsIcons.Jobs,
                active = active == HarborDockTab.Jobs,
                badge = jobsBadge.takeIf { it > 0 },
                badgeTeal = true,
                onClick = onJobs,
                tag = ComposeUiTags.NAV_JOBS,
                modifier = Modifier.weight(1f),
            )
            DockItem(
                label = UiStrings.t("nav.goals"),
                icon = FsIcons.Target,
                active = active == HarborDockTab.Goals,
                badge = goalsBadge.takeIf { it > 0 },
                badgeTeal = false,
                onClick = onGoals,
                tag = ComposeUiTags.NAV_GOALS,
                modifier = Modifier.weight(1f),
            )
            DockItem(
                label = UiStrings.t("nav.upgrades"),
                icon = FsIcons.Up,
                active = active == HarborDockTab.Upgrades,
                badge = null,
                badgeTeal = false,
                onClick = onUpgrades,
                tag = ComposeUiTags.NAV_UPGRADES,
                modifier = Modifier.weight(1f),
                highlightDisc = true,
            )
        }
    }
}

@Composable
private fun DockItem(
    label: String,
    icon: FsIcons,
    active: Boolean,
    badge: Int?,
    badgeTeal: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    highlightDisc: Boolean = false,
) {
    val p = LocalHarborPalette.current
    val ink = if (active || highlightDisc) p.actionPress else p.ink2
    Box(
        modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(tag)
            .semantics {
                contentDescription = label
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .width(36.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (highlightDisc || active) p.action else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    FsStrokeIcon(
                        icon,
                        tint = if (highlightDisc || active) p.onAction else ink,
                        size = 22.dp,
                    )
                }
                if (badge != null) {
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .offset(x = 14.dp, y = 2.dp)
                            .height(20.dp)
                            .widthIn(min = 20.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (badgeTeal) p.action else p.coral)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            badge.coerceAtMost(99).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
            }
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Phase 3 — left drawer matching designs/mobile/png/03-menu.png. */
@Composable
fun HarborMenuSheet(
    stallName: String,
    harborName: String,
    day: Int,
    coins: Long,
    reputationLabel: String,
    speciesDiscovered: Int,
    bagUsed: Int,
    bagCap: Int,
    upgradesBadge: Int,
    jobsActive: Int,
    goalsBadge: Int,
    speciesTotal: Int,
    onDismiss: () -> Unit,
    onMap: () -> Unit,
    onBag: () -> Unit,
    onUpgrades: () -> Unit,
    onJobs: () -> Unit,
    onGoals: () -> Unit,
    onStaff: () -> Unit,
    onLedger: () -> Unit,
    onSpeciesBook: () -> Unit,
    onSettings: () -> Unit,
    onSaveExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OverlayScrim(
        onDismiss = onDismiss,
        contentAlignment = Alignment.CenterStart,
        scrimColor = Color(0xFF0E1B24).copy(alpha = 0.42f),
    ) {
        HarborMenuDrawer(
            stallName = stallName,
            harborName = harborName,
            day = day,
            coins = coins,
            reputationLabel = reputationLabel,
            speciesDiscovered = speciesDiscovered,
            bagUsed = bagUsed,
            bagCap = bagCap,
            upgradesBadge = upgradesBadge,
            jobsActive = jobsActive,
            goalsBadge = goalsBadge,
            speciesTotal = speciesTotal,
            onDismiss = onDismiss,
            onMap = onMap,
            onBag = onBag,
            onUpgrades = onUpgrades,
            onJobs = onJobs,
            onGoals = onGoals,
            onStaff = onStaff,
            onLedger = onLedger,
            onSpeciesBook = onSpeciesBook,
            onSettings = onSettings,
            onSaveExit = onSaveExit,
            modifier = modifier,
        )
    }
}

@Composable
fun HarborMenuDrawer(
    stallName: String,
    harborName: String,
    day: Int,
    coins: Long,
    reputationLabel: String,
    speciesDiscovered: Int,
    bagUsed: Int,
    bagCap: Int,
    upgradesBadge: Int,
    jobsActive: Int,
    goalsBadge: Int,
    speciesTotal: Int,
    onDismiss: () -> Unit,
    onMap: () -> Unit,
    onBag: () -> Unit,
    onUpgrades: () -> Unit,
    onJobs: () -> Unit,
    onGoals: () -> Unit,
    onStaff: () -> Unit,
    onLedger: () -> Unit,
    onSpeciesBook: () -> Unit,
    onSettings: () -> Unit,
    onSaveExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    val drawerShape = RoundedCornerShape(topEnd = 30.dp, bottomEnd = 30.dp)
    Surface(
        modifier
            .fillMaxHeight()
            .heightIn(min = 520.dp)
            .fillMaxWidth(0.83f)
            .widthIn(max = 322.dp)
            .shadow(
                elevation = 18.dp,
                shape = drawerShape,
                ambientColor = Color(0xFF0E1B24).copy(alpha = 0.18f),
                spotColor = Color(0xFF0E1B24).copy(alpha = 0.22f),
            )
            .then(rememberSheetClicks())
            .testTag(ComposeUiTags.HUD_TOOLBAR)
            .a11yPane("nav.menu"),
        shape = drawerShape,
        color = Color(0xFFFBFCFC),
        shadowElevation = 0.dp,
    ) {
        Column(
            Modifier
                .fillMaxHeight()
                .padding(top = 18.dp, bottom = 18.dp),
        ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_brand_mark),
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Fit,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            stallName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                lineHeight = 22.sp,
                            ),
                            color = p.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            UiStrings.t(
                                "menu.dayMeta",
                                mapOf("harbor" to harborName, "day" to day.toString()),
                            ),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                            ),
                            color = p.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                    FsIconButton(
                        onClick = onDismiss,
                        contentDescription = UiStrings.t("common.close"),
                        modifier = Modifier.size(40.dp),
                    ) {
                        FsStrokeIcon(FsIcons.Close, tint = p.ink, size = 20.dp)
                    }
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MenuStatCard(
                        modifier = Modifier.weight(1f),
                        label = UiStrings.t("hud.coins"),
                        value = coins.toString(),
                        leading = { FsCoinIcon(mod = Modifier.size(15.dp)) },
                    )
                    MenuStatCard(
                        modifier = Modifier.weight(1f),
                        label = UiStrings.t("menu.reputation"),
                        value = reputationLabel,
                        valueColor = p.rewardText,
                        leading = { FsStrokeIcon(FsIcons.Star, tint = p.reward, size = 15.dp) },
                    )
                    MenuStatCard(
                        modifier = Modifier.weight(1f),
                        label = UiStrings.t("menu.species"),
                        value = speciesDiscovered.toString(),
                        leading = { FsStrokeIcon(FsIcons.Fish, tint = p.ink2, size = 15.dp) },
                    )
                }

                Column(
                    Modifier
                        .weight(1f, fill = true)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    MenuGroupLabel(UiStrings.t("menu.play"))
                    MenuNavRow(
                        icon = FsIcons.Anchor,
                        label = UiStrings.t("menu.harbor"),
                        selected = true,
                        tag = "menu.harbor",
                        onClick = onDismiss,
                    )
                    MenuNavRow(
                        icon = FsIcons.Map,
                        label = UiStrings.t("menu.harborMap"),
                        tag = ComposeUiTags.NAV_MAP,
                        onClick = { onDismiss(); onMap() },
                    )
                    MenuNavRow(
                        icon = FsIcons.Bag,
                        label = UiStrings.t("menu.bagBait"),
                        trailingText = UiStrings.t(
                            "menu.fill",
                            mapOf("used" to bagUsed.toString(), "total" to bagCap.toString()),
                        ),
                        tag = ComposeUiTags.NAV_BAG,
                        onClick = { onDismiss(); onBag() },
                    )

                    MenuGroupLabel(UiStrings.t("menu.business"))
                    MenuNavRow(
                        icon = FsIcons.Up,
                        label = UiStrings.t("nav.upgrades"),
                        badge = upgradesBadge.takeIf { it > 0 },
                        badgeTeal = true,
                        tag = ComposeUiTags.NAV_UPGRADES,
                        onClick = { onDismiss(); onUpgrades() },
                    )
                    MenuNavRow(
                        icon = FsIcons.Jobs,
                        label = UiStrings.t("menu.jobsBoard"),
                        trailingText = if (jobsActive > 0) {
                            UiStrings.t("menu.jobsActive", mapOf("count" to jobsActive.toString()))
                        } else {
                            null
                        },
                        tag = ComposeUiTags.NAV_JOBS,
                        onClick = { onDismiss(); onJobs() },
                    )
                    MenuNavRow(
                        icon = FsIcons.Target,
                        label = UiStrings.t("nav.goals"),
                        badge = goalsBadge.takeIf { it > 0 },
                        badgeTeal = false,
                        tag = ComposeUiTags.NAV_GOALS,
                        onClick = { onDismiss(); onGoals() },
                    )
                    MenuNavRow(
                        icon = FsIcons.Users,
                        label = UiStrings.t("nav.staff"),
                        tag = ComposeUiTags.NAV_STAFF,
                        onClick = { onDismiss(); onStaff() },
                    )
                    MenuNavRow(
                        icon = FsIcons.Chart,
                        label = UiStrings.t("menu.ledger"),
                        tag = ComposeUiTags.NAV_DASH,
                        onClick = { onDismiss(); onLedger() },
                    )

                    MenuGroupLabel(UiStrings.t("menu.collection"))
                    MenuNavRow(
                        icon = FsIcons.Book,
                        label = UiStrings.t("menu.speciesBook"),
                        trailingText = UiStrings.t(
                            "menu.fill",
                            mapOf(
                                "used" to speciesDiscovered.toString(),
                                "total" to speciesTotal.toString(),
                            ),
                        ),
                        tag = ComposeUiTags.SPECIES_BOOK,
                        onClick = { onDismiss(); onSpeciesBook() },
                    )
                }

                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(p.line),
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MenuFootButton(
                        modifier = Modifier.weight(1f),
                        icon = FsIcons.Sliders,
                        label = UiStrings.t("nav.settings"),
                        tag = ComposeUiTags.PAUSE_SETTINGS,
                        onClick = { onDismiss(); onSettings() },
                    )
                    MenuFootButton(
                        modifier = Modifier.weight(1f),
                        icon = FsIcons.Logout,
                        label = UiStrings.t("menu.saveExit"),
                        tag = ComposeUiTags.PAUSE_TITLE,
                        onClick = { onDismiss(); onSaveExit() },
                    )
                }
            }
        }
}

@Composable
private fun MenuGroupLabel(label: String) {
    val p = LocalHarborPalette.current
    Text(
        label.uppercase(Locale.getDefault()),
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            letterSpacing = 0.7.sp,
        ),
        color = Color(0xFF8A9AA4),
    )
}

@Composable
private fun MenuStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = LocalHarborPalette.current.ink,
    leading: @Composable () -> Unit,
) {
    val p = LocalHarborPalette.current
    Column(
        modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor = p.ink.copy(alpha = 0.05f),
                spotColor = p.ink.copy(alpha = 0.08f),
            )
            .clip(RoundedCornerShape(14.dp))
            .background(p.card)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            leading()
            Text(
                value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
            ),
            color = p.muted,
            modifier = Modifier.padding(top = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MenuNavRow(
    icon: FsIcons,
    label: String,
    tag: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    trailingText: String? = null,
    badge: Int? = null,
    badgeTeal: Boolean = false,
) {
    val p = LocalHarborPalette.current
    val fg = if (selected) p.actionPress else p.ink2
    val iconTint = if (selected) p.action else p.muted
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.textButtonColors(
            containerColor = if (selected) p.tealSoft else Color.Transparent,
            contentColor = fg,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            FsStrokeIcon(icon, tint = iconTint, size = 22.dp)
            Text(
                label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            when {
                badge != null -> {
                    Box(
                        Modifier
                            .height(20.dp)
                            .widthIn(min = 20.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (badgeTeal) p.action else p.coral)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            badge.coerceAtMost(99).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
                trailingText != null -> {
                    Text(
                        trailingText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                        ),
                        color = p.muted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuFootButton(
    icon: FsIcons,
    label: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    TextButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 44.dp)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, p.line),
        colors = ButtonDefaults.textButtonColors(
            containerColor = p.card,
            contentColor = p.ink2,
        ),
        contentPadding = PaddingValues(horizontal = 10.dp),
    ) {
        FsStrokeIcon(icon, tint = p.muted, size = 18.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

fun harborDayNumber(tick: Long, dayLengthTicks: Int = 4800): Int =
    (tick / dayLengthTicks.coerceAtLeast(1).toLong()).toInt().coerceAtLeast(0) + 1

fun harborReputationStars(reputationScorePermille: Int): String {
    val stars = (reputationScorePermille / 200.0).coerceIn(0.0, 5.0)
    return String.format(Locale.US, "%.1f", stars)
}

fun harborWaitingCount(view: SimView): Int = view.customersWaiting

/** Map day progress (0..1000) onto harbor clock hours for the PNG weather pill. */
fun harborClockLabel(dayProgressPermille: Int): String {
    val spanMinutes = 16 * 60 // 05:00 → 21:00
    val minutes = 5 * 60 + ((dayProgressPermille.coerceIn(0, 1000) * spanMinutes) / 1000)
    val h = minutes / 60
    val m = minutes % 60
    return "%d:%02d".format(h, m)
}

fun harborContextActionLabel(view: SimView): String? = when {
    view.fishingCanReel -> when {
        view.fishingTimingTier == "perfect" -> "Perfect!"
        view.fishingTimingTier == "good" -> "Good!"
        view.castPhase == "strike" -> "Strike"
        else -> "Reel"
    }
    view.context != null -> UiStrings.t("hud.serve")
    else -> null
}
