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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.core.sim.WarehouseLineView
import com.willio.jeanvilma.fishshopping.core.sim.WarehouseView
import com.willio.jeanvilma.fishshopping.ui.ComposeUiTags
import com.willio.jeanvilma.fishshopping.ui.shell.FsAppBar
import com.willio.jeanvilma.fishshopping.ui.shell.FsIcons
import com.willio.jeanvilma.fishshopping.ui.shell.FsShell
import com.willio.jeanvilma.fishshopping.ui.shell.FsStrokeIcon
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette
import kotlin.math.roundToInt

/** Next remaining screen — Warehouse full shell. */
@Composable
internal fun WarehousePanel(
    warehouse: WarehouseView,
    coins: Long = 0L,
    onClose: () -> Unit,
    onMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    val fill = if (warehouse.quantity <= 0) {
        0f
    } else {
        (warehouse.available.toFloat() / warehouse.quantity.toFloat()).coerceIn(0f, 1f)
    }

    Surface(
        modifier
            .fillMaxSize()
            .testTag(ComposeUiTags.WAREHOUSE_PANEL)
            .a11yPane("warehouse.title")
            .then(rememberSheetClicks()),
        color = p.canvas,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            FsAppBar(
                title = UiStrings.t("warehouse.title"),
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
                Column(
                    Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.verticalGradient(listOf(p.action, p.actionPress)))
                        .padding(20.dp)
                        .semantics { contentDescription = UiStrings.t("a11y.warehouseSection") },
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        UiStrings.t("warehouse.summaryTitle").uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.0.sp,
                        ),
                        color = Color.White.copy(alpha = 0.82f),
                    )
                    Text(
                        UiStrings.t(
                            "warehouse.availableReserved",
                            mapOf(
                                "available" to warehouse.available.toString(),
                                "reserved" to warehouse.reserved.toString(),
                                "total" to warehouse.quantity.toString(),
                            ),
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        UiStrings.t("warehouse.skus", mapOf("count" to warehouse.lines.size.toString())),
                        style = MaterialTheme.typography.bodyMedium,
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryChip(UiStrings.t("warehouse.availableLabel"), warehouse.available.toString())
                        SummaryChip(UiStrings.t("warehouse.reservedLabel"), warehouse.reserved.toString())
                        SummaryChip(UiStrings.t("warehouse.totalLabel"), warehouse.quantity.toString())
                    }
                }

                if (!warehouse.reconcileOk) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(p.coralSoft)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FsStrokeIcon(FsIcons.Alert, tint = p.danger, size = 20.dp)
                        Text(
                            warehouse.reconcileError?.let {
                                UiStrings.t("warehouse.mismatchWithError", mapOf("error" to it))
                            } ?: UiStrings.t("warehouse.mismatch"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.ink,
                        )
                    }
                }

                if (warehouse.empty) {
                    Text(
                        UiStrings.t("warehouse.empty"),
                        style = MaterialTheme.typography.bodyLarge,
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
                            warehouse.lines.forEachIndexed { index, line ->
                                WarehouseLineRow(line)
                                if (index != warehouse.lines.lastIndex) {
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

@Composable
private fun SummaryChip(label: String, value: String) {
    Column(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.16f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}

@Composable
private fun WarehouseLineRow(line: WarehouseLineView) {
    val p = LocalHarborPalette.current
    val share = if (line.quantity <= 0) 0f else (line.available.toFloat() / line.quantity.toFloat()).coerceIn(0f, 1f)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(p.tealSoft),
            contentAlignment = Alignment.Center,
        ) {
            FsStrokeIcon(FsIcons.Box, tint = p.action, size = 22.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(
                line.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                UiStrings.t(
                    "warehouse.lineMeta",
                    mapOf(
                        "available" to line.available.toString(),
                        "reserved" to line.reserved.toString(),
                        "total" to line.quantity.toString(),
                    ),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                modifier = Modifier.padding(top = 3.dp),
            )
            Box(
                Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.line2),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(share)
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (line.reconcileOk) p.action else p.danger),
                )
            }
            if (!line.reconcileOk) {
                Text(
                    UiStrings.t("warehouse.mismatch"),
                    style = MaterialTheme.typography.bodySmall,
                    color = p.danger,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            line.locations.forEach { loc ->
                Text(
                    if (loc.reserved > 0) {
                        UiStrings.t(
                            "warehouse.locationReserved",
                            mapOf(
                                "label" to loc.label,
                                "available" to loc.available.toString(),
                                "reserved" to loc.reserved.toString(),
                            ),
                        )
                    } else {
                        UiStrings.t(
                            "warehouse.locationLine",
                            mapOf(
                                "label" to loc.label,
                                "available" to loc.available.toString(),
                            ),
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = p.ink2,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
        Text(
            line.available.toString(),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = p.ink,
        )
    }
}

internal fun warehouseAvailableShare(available: Int, total: Int): Int =
    if (total <= 0) 0 else ((available.toFloat() / total.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
