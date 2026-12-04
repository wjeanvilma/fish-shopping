package com.willio.jeanvilma.fishshopping.ui.hud

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.HarborMapEntryView
import com.willio.jeanvilma.fishshopping.core.sim.QuestView
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette
import kotlin.math.roundToInt

/** Soft layout anchors for the illustrated map (fractions of map size). */
private data class MapAnchor(val x: Float, val y: Float)

private val MapAnchors = listOf(
    MapAnchor(0.24f, 0.72f), // current / starter
    MapAnchor(0.64f, 0.48f), // next focus
    MapAnchor(0.30f, 0.24f),
    MapAnchor(0.78f, 0.16f),
    MapAnchor(0.48f, 0.62f),
    MapAnchor(0.82f, 0.58f),
    MapAnchor(0.16f, 0.42f),
    MapAnchor(0.55f, 0.30f),
)

/** Phase 9 — full Harbor map shell matching designs/mobile/png/09-map.png. */
@Composable
internal fun HarborMapPanel(
    harbors: List<HarborMapEntryView>,
    fullHarborUnlock: Boolean,
    coins: Long = 0L,
    quests: List<QuestView> = emptyList(),
    onTravel: (String) -> Unit,
    onUnlockAll: () -> Unit,
    onRestoreUnlock: () -> Unit,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
    onOpenGoals: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    val openCount = harbors.count { it.unlocked || it.current }
    val defaultSelected = harbors.firstOrNull { !it.current && !it.unlocked }
        ?: harbors.firstOrNull { !it.current }
        ?: harbors.firstOrNull()
    var selectedId by remember(harbors) {
        mutableStateOf(defaultSelected?.harborId ?: harbors.firstOrNull()?.harborId)
    }
    val selected = harbors.firstOrNull { it.harborId == selectedId } ?: defaultSelected
    val activeQuest = remember(quests) {
        quests.firstOrNull { it.status == "active" }
            ?: quests.firstOrNull { it.status != "completed" }
    }

    Surface(
        modifier
            .fillMaxSize()
            .testTag(ComposeUiTags.MAP_PANEL)
            .a11yPane("map.title")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("map.title"),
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
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                HarborMapCanvas(
                    harbors = harbors,
                    selectedId = selectedId,
                    openCount = openCount,
                    onSelect = { selectedId = it },
                )

                selected?.let { harbor ->
                    HarborDetailSheet(
                        harbor = harbor,
                        quest = activeQuest,
                        onOpenGoals = onOpenGoals,
                        onTravel = { onTravel(harbor.harborId) },
                    )
                }

                Text(
                    UiStrings.t("map.blurb"),
                    style = MaterialTheme.typography.bodySmall,
                    color = p.muted,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (fullHarborUnlock) {
                        Text(
                            UiStrings.t("map.allUnlocked"),
                            color = p.action,
                            modifier = Modifier.align(Alignment.CenterVertically).weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        Button(
                            onClick = onUnlockAll,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) { Text(UiStrings.t("map.unlockAll")) }
                    }
                    OutlinedButton(
                        onClick = onRestoreUnlock,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text(UiStrings.t("common.restore")) }
                }
            }
        }
    }
}

@Composable
private fun HarborMapCanvas(
    harbors: List<HarborMapEntryView>,
    selectedId: String?,
    openCount: Int,
    onSelect: (String) -> Unit,
) {
    val p = LocalHarborPalette.current
    val water = Color(0xFFCDE9F3)
    val sand = Color(0xFFF1E1BF)
    val green = Color(0xFFB9DBA8)
    val route = Color(0xFF2E7FA8)
    val mutedRoute = Color(0xFF8FA6B2)

    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(320.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(water),
    ) {
        val w = maxWidth
        val h = maxHeight
        val points = harbors.take(MapAnchors.size).mapIndexed { index, harbor ->
            val anchor = MapAnchors[index]
            Triple(harbor, w * anchor.x, h * anchor.y)
        }

        Canvas(Modifier.fillMaxSize()) {
            // Soft wave ticks
            listOf(
                Offset(size.width * 0.12f, size.height * 0.12f),
                Offset(size.width * 0.72f, size.height * 0.48f),
                Offset(size.width * 0.18f, size.height * 0.70f),
                Offset(size.width * 0.82f, size.height * 0.84f),
            ).forEach { origin ->
                drawPath(
                    Path().apply {
                        moveTo(origin.x, origin.y)
                        quadraticTo(origin.x + 10f, origin.y - 6f, origin.x + 20f, origin.y)
                        quadraticTo(origin.x + 30f, origin.y + 6f, origin.x + 40f, origin.y)
                    },
                    Color.White.copy(alpha = 0.7f),
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round),
                )
            }

            // Islands under the first four pins
            points.take(4).forEach { (_, x, y) ->
                val cx = x.toPx()
                val cy = y.toPx() - 18f
                drawPath(
                    Path().apply {
                        moveTo(cx - 36f, cy + 10f)
                        cubicTo(cx - 48f, cy - 18f, cx - 8f, cy - 36f, cx + 18f, cy - 28f)
                        cubicTo(cx + 48f, cy - 18f, cx + 52f, cy + 8f, cx + 30f, cy + 28f)
                        cubicTo(cx + 8f, cy + 44f, cx - 28f, cy + 36f, cx - 36f, cy + 10f)
                        close()
                    },
                    sand,
                )
                drawPath(
                    Path().apply {
                        moveTo(cx - 24f, cy + 8f)
                        cubicTo(cx - 32f, cy - 10f, cx - 2f, cy - 24f, cx + 16f, cy - 18f)
                        cubicTo(cx + 38f, cy - 10f, cx + 40f, cy + 8f, cx + 22f, cy + 22f)
                        cubicTo(cx + 4f, cy + 34f, cx - 16f, cy + 28f, cx - 24f, cy + 8f)
                        close()
                    },
                    green,
                )
            }

            // Dashed routes from first pin to others
            if (points.size >= 2) {
                val origin = Offset(points[0].second.toPx(), points[0].third.toPx())
                points.drop(1).forEachIndexed { i, (_, x, y) ->
                    drawLine(
                        color = if (i == 0) route else mutedRoute,
                        start = origin,
                        end = Offset(x.toPx(), y.toPx()),
                        strokeWidth = if (i == 0) 5f else 4f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 14f), 0f),
                    )
                }
                // Boat along first route
                val mid = Offset(
                    (origin.x + points[1].second.toPx()) / 2f,
                    (origin.y + points[1].third.toPx()) / 2f,
                )
                drawPath(
                    Path().apply {
                        moveTo(mid.x - 12f, mid.y + 6f)
                        lineTo(mid.x + 12f, mid.y + 6f)
                        lineTo(mid.x + 8f, mid.y + 14f)
                        lineTo(mid.x - 8f, mid.y + 14f)
                        close()
                    },
                    Color.White,
                )
                drawPath(
                    Path().apply {
                        moveTo(mid.x, mid.y - 10f)
                        lineTo(mid.x, mid.y + 6f)
                        moveTo(mid.x, mid.y - 8f)
                        lineTo(mid.x + 10f, mid.y + 4f)
                        lineTo(mid.x, mid.y + 4f)
                        close()
                    },
                    Color(0xFFE8AF4A),
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round),
                )
            }

            // Compass
            val compass = Offset(size.width - 34f, size.height - 34f)
            drawCircle(Color.White.copy(alpha = 0.85f), radius = 22f, center = compass)
            drawPath(
                Path().apply {
                    moveTo(compass.x, compass.y - 14f)
                    lineTo(compass.x + 5f, compass.y)
                    lineTo(compass.x, compass.y + 14f)
                    lineTo(compass.x - 5f, compass.y)
                    close()
                },
                Color(0xFFE0684F),
            )
            drawPath(
                Path().apply {
                    moveTo(compass.x, compass.y)
                    lineTo(compass.x + 5f, compass.y)
                    lineTo(compass.x, compass.y + 14f)
                    lineTo(compass.x - 5f, compass.y)
                    close()
                },
                Color(0xFF153449).copy(alpha = 0.85f),
            )
        }

        Box(
            Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 7.dp),
        ) {
            Text(
                UiStrings.t(
                    "map.openCount",
                    mapOf(
                        "open" to openCount.toString(),
                        "total" to harbors.size.coerceAtLeast(1).toString(),
                    ),
                ),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                color = p.ink,
            )
        }

        Text(
            "N",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 28.dp, bottom = 58.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = p.ink,
        )

        points.forEach { (harbor, x, y) ->
            val selected = harbor.harborId == selectedId
            Column(
                Modifier
                    .offset(x = x - 46.dp, y = y - 46.dp)
                    .width(92.dp)
                    .clickable { onSelect(harbor.harborId) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HarborPin(harbor = harbor, selected = selected)
                Spacer(Modifier.height(4.dp))
                HarborLabel(harbor = harbor)
            }
        }
    }
}

@Composable
private fun HarborPin(harbor: HarborMapEntryView, selected: Boolean) {
    val p = LocalHarborPalette.current
    when {
        harbor.current -> {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(p.action.copy(alpha = 0.16f)),
                )
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 2.dp))
                        .background(p.action),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(Color.White))
                }
            }
        }
        selected || harbor.unlocked -> {
            Box(
                Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp, bottomStart = 15.dp, bottomEnd = 2.dp))
                    .background(p.ink),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(p.reward))
            }
        }
        else -> {
            Box(
                Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFAEBFC8)),
            )
        }
    }
}

@Composable
private fun HarborLabel(harbor: HarborMapEntryView) {
    val p = LocalHarborPalette.current
    val bg = if (harbor.current) p.action else Color.White
    val fg = if (harbor.current) Color.White else if (harbor.unlocked) p.ink else p.muted
    Row(
        Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (!harbor.unlocked && !harbor.current) {
            FsStrokeIcon(FsIcons.Lock, tint = fg, size = 12.dp)
        }
        Text(
            harbor.name,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HarborDetailSheet(
    harbor: HarborMapEntryView,
    quest: QuestView?,
    onOpenGoals: () -> Unit,
    onTravel: () -> Unit,
) {
    val p = LocalHarborPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 24.dp, bottomEnd = 24.dp))
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(p.card)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .width(42.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(p.line2),
        )
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                harbor.name,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
                modifier = Modifier.weight(1f).semantics { heading() },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.line2)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (!harbor.unlocked && !harbor.current) {
                        FsStrokeIcon(FsIcons.Lock, tint = p.muted, size = 14.dp)
                    }
                    Text(
                        when {
                            harbor.current -> UiStrings.t("map.youAreHere")
                            harbor.unlocked -> UiStrings.t("map.ready")
                            else -> UiStrings.t("map.locked")
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = p.ink2,
                    )
                }
            }
        }

        Text(
            harbor.specializationDescription
                ?: harbor.specializationName
                ?: harbor.reason
                ?: UiStrings.t("map.blurb"),
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
            color = p.muted,
        )

        if (!harbor.unlocked && !harbor.current && quest != null) {
            val target = quest.goalAtLeast.coerceAtLeast(1L)
            val fill = (quest.progress.toFloat() / target.toFloat()).coerceIn(0f, 1f)
            val remaining = (target - quest.progress).coerceAtLeast(0L)
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(p.line.copy(alpha = 0.45f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        quest.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = p.ink,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        UiStrings.t(
                            "map.questProgress",
                            mapOf(
                                "progress" to quest.progress.toString(),
                                "target" to target.toString(),
                            ),
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = p.actionPress,
                    )
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fill)
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.action),
                    )
                }
                Text(
                    UiStrings.t("map.earnMore", mapOf("amount" to remaining.toString())),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = p.muted,
                )
            }
        } else if (harbor.unlocked || harbor.current) {
            Text(
                UiStrings.t("map.routeOpen"),
                style = MaterialTheme.typography.bodyMedium,
                color = p.muted,
            )
        } else {
            harbor.reason?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = p.danger)
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.tealSoft)
                    .clickable(onClick = onOpenGoals),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FsStrokeIcon(FsIcons.Target, tint = p.ink, size = 18.dp)
                    Text(
                        UiStrings.t("map.viewQuest"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = p.ink,
                    )
                }
            }
            Box(
                Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (harbor.travelEnabled) p.action else p.line2)
                    .clickable(enabled = harbor.travelEnabled, onClick = onTravel),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FsStrokeIcon(
                        FsIcons.Boat,
                        tint = if (harbor.travelEnabled) Color.White else p.muted,
                        size = 18.dp,
                    )
                    Text(
                        if (harbor.current) UiStrings.t("map.here") else UiStrings.t("map.travel"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (harbor.travelEnabled) Color.White else p.muted,
                    )
                }
            }
        }
    }
}

internal fun mapOpenCountLabel(open: Int, total: Int): String =
    UiStrings.t(
        "map.openCount",
        mapOf(
            "open" to open.toString(),
            "total" to total.coerceAtLeast(1).toString(),
        ),
    )

internal fun mapQuestRemaining(progress: Long, target: Long): Long =
    (target.coerceAtLeast(1L) - progress).coerceAtLeast(0L)

internal fun mapQuestPercent(progress: Long, target: Long): Int =
    ((progress.toDouble() / target.coerceAtLeast(1L).toDouble()) * 100.0)
        .roundToInt()
        .coerceIn(0, 100)
