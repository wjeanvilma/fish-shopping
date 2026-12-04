package com.willio.jeanvilma.fishshopping.ui.shell

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.willio.jeanvilma.fishshopping.core.i18n.UiStrings
import com.willio.jeanvilma.fishshopping.ui.theme.LocalHarborPalette

/** Mobile PNG shell metrics from designs/mobile/assets/styles.css */
object FsShell {
    val CardRadius = 22.dp
    val CardRadiusMd = 16.dp
    val CardRadiusSm = 12.dp
    val ThumbRadius = 14.dp
    val IconBtn = 44.dp
    val ButtonLg = 54.dp
    val ScreenPadH = 18.dp
    val ContentPadH = 22.dp
}

@Composable
fun FsCard(
    modifier: Modifier = Modifier,
    padded: Boolean = true,
    content: @Composable () -> Unit,
) {
    val p = LocalHarborPalette.current
    Surface(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(FsShell.CardRadius),
                ambientColor = p.ink.copy(alpha = 0.06f),
                spotColor = p.ink.copy(alpha = 0.08f),
            ),
        shape = RoundedCornerShape(FsShell.CardRadius),
        color = p.card,
    ) {
        Box(if (padded) Modifier.padding(16.dp) else Modifier) {
            content()
        }
    }
}

@Composable
fun FsIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    badge: Boolean = false,
    content: @Composable () -> Unit,
) {
    val p = LocalHarborPalette.current
    Box(
        modifier = modifier
            .size(FsShell.IconBtn)
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                ambientColor = p.ink.copy(alpha = 0.05f),
                spotColor = p.ink.copy(alpha = 0.08f),
            )
            .clip(CircleShape)
            .background(p.card)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 10.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(p.coral)
                    .border(2.dp, p.card, CircleShape),
            )
        }
    }
}

enum class FsButtonStyle { Primary, Gold, Soft, Ghost, Disabled }

@Composable
fun FsButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: FsButtonStyle = FsButtonStyle.Primary,
    enabled: Boolean = true,
    large: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    val p = LocalHarborPalette.current
    val resolved = if (!enabled || style == FsButtonStyle.Disabled) FsButtonStyle.Disabled else style
    val (bg, fg, elevation, border) = when (resolved) {
        FsButtonStyle.Primary -> Quad(p.action, p.onAction, 6.dp, null)
        FsButtonStyle.Gold -> Quad(p.reward, Color(0xFF3F2A05), 6.dp, null)
        FsButtonStyle.Soft -> Quad(p.tealSoft, p.actionPress, 0.dp, null)
        FsButtonStyle.Ghost -> Quad(p.card, p.ink, 0.dp, p.line)
        FsButtonStyle.Disabled -> Quad(p.line2, Color(0xFF98A8B2), 0.dp, null)
    }
    val height = if (large) FsShell.ButtonLg else 40.dp
    Button(
        onClick = onClick,
        enabled = enabled && resolved != FsButtonStyle.Disabled,
        modifier = modifier
            .heightIn(min = height)
            .then(if (large) Modifier.fillMaxWidth() else Modifier),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
            disabledContainerColor = p.line2,
            disabledContentColor = Color(0xFF98A8B2),
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = elevation,
            pressedElevation = elevation / 2,
            disabledElevation = 0.dp,
        ),
        border = border?.let { androidx.compose.foundation.BorderStroke(1.5.dp, it) },
        contentPadding = PaddingValues(horizontal = if (large) 24.dp else 16.dp),
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(7.dp))
        }
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = if (large) MaterialTheme.typography.bodyLarge.fontSize else MaterialTheme.typography.labelLarge.fontSize,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private data class Quad(
    val bg: Color,
    val fg: Color,
    val elevation: Dp,
    val border: Color?,
)

@Composable
fun FsChip(
    label: String,
    modifier: Modifier = Modifier,
    tone: FsChipTone = FsChipTone.Leaf,
    leading: (@Composable () -> Unit)? = null,
) {
    val p = LocalHarborPalette.current
    val (bg, fg) = when (tone) {
        FsChipTone.Teal -> p.tealSoft to p.actionPress
        FsChipTone.Gold -> p.rewardSoft to p.rewardText
        FsChipTone.Coral -> p.coralSoft to p.danger
        FsChipTone.Leaf -> p.leafSoft to p.leafInk
        FsChipTone.Mute -> p.line2 to p.muted
    }
    Row(
        modifier = modifier
            .height(24.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        leading?.invoke()
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
    }
}

enum class FsChipTone { Teal, Gold, Coral, Leaf, Mute }

@Composable
fun FsCoinIcon(mod: Modifier = Modifier) {
    Canvas(modifier = mod.size(15.dp)) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Color(0xFFE8AF4A), radius = r * 0.92f, center = c)
        drawCircle(Color(0xFFC88E2C), radius = r * 0.92f, center = c, style = Stroke(width = r * 0.12f))
        drawCircle(Color(0xFFF2C66C), radius = r * 0.62f, center = c)
        val fish = Path().apply {
            moveTo(c.x - r * 0.37f, c.y + r * 0.02f)
            cubicTo(
                c.x - r * 0.1f, c.y - r * 0.36f,
                c.x + r * 0.3f, c.y - r * 0.28f,
                c.x + r * 0.45f, c.y - r * 0.14f,
            )
            lineTo(c.x + r * 0.45f, c.y + r * 0.34f)
            cubicTo(
                c.x + r * 0.3f, c.y + r * 0.18f,
                c.x - r * 0.1f, c.y + r * 0.28f,
                c.x - r * 0.37f, c.y + r * 0.02f,
            )
            close()
        }
        drawPath(fish, Color(0xFF8A5A10))
    }
}

@Composable
fun FsAppBar(
    title: String,
    coins: Long?,
    onBack: () -> Unit,
    onMenu: () -> Unit,
    menuBadge: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .padding(bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FsIconButton(onClick = onBack, contentDescription = "Back") {
            FsStrokeIcon(FsIcons.Back, tint = p.ink)
        }
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                color = p.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (coins != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(top = 3.dp),
                ) {
                    FsCoinIcon(mod = Modifier.size(14.dp))
                    Text(
                        UiStrings.t("hud.coinsAmount", mapOf("amount" to coins.toString())),
                        style = MaterialTheme.typography.labelMedium,
                        color = p.rewardText,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        FsIconButton(onClick = onMenu, contentDescription = "Menu", badge = menuBadge) {
            FsStrokeIcon(FsIcons.Menu, tint = p.ink)
        }
    }
}

enum class FsIcons {
    Menu, Back, Close, Play, Sliders, Cloud, Anchor,
    Bag, Jobs, Target, Up, Store, Sun,
    Map, Users, Chart, Book, Star, Fish, Logout,
    Spark, Check, Chevron, Box, Lock, Clock, Alert, Refresh, Flame, Gift, Boat, Trend,
}

@Composable
fun FsStrokeIcon(
    icon: FsIcons,
    modifier: Modifier = Modifier,
    tint: Color = LocalHarborPalette.current.ink,
    size: Dp = 22.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = Stroke(
            width = size.toPx() * 0.09f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val s = this.size.minDimension
        fun p(x: Float, y: Float) = Offset(x / 24f * s, y / 24f * s)
        when (icon) {
            FsIcons.Menu -> {
                drawLine(tint, p(4f, 7f), p(20f, 7f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(4f, 12f), p(20f, 12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(4f, 17f), p(15f, 17f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            FsIcons.Back -> {
                val path = Path().apply {
                    moveTo(p(15f, 5f).x, p(15f, 5f).y)
                    lineTo(p(8f, 12f).x, p(8f, 12f).y)
                    lineTo(p(15f, 19f).x, p(15f, 19f).y)
                }
                drawPath(path, tint, style = stroke)
            }
            FsIcons.Close -> {
                drawLine(tint, p(6f, 6f), p(18f, 18f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(18f, 6f), p(6f, 18f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            FsIcons.Play -> {
                val path = Path().apply {
                    moveTo(p(8f, 5f).x, p(8f, 5f).y)
                    lineTo(p(19f, 12f).x, p(19f, 12f).y)
                    lineTo(p(8f, 19f).x, p(8f, 19f).y)
                    close()
                }
                drawPath(path, tint)
            }
            FsIcons.Sliders -> {
                drawLine(tint, p(4f, 6f), p(13f, 6f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(17f, 6f), p(20f, 6f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawCircle(tint, radius = s * 0.085f, center = p(15f, 6f), style = stroke)
                drawLine(tint, p(4f, 12f), p(7f, 12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(11f, 12f), p(20f, 12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawCircle(tint, radius = s * 0.085f, center = p(9f, 12f), style = stroke)
                drawLine(tint, p(4f, 18f), p(15f, 18f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(19f, 18f), p(20f, 18f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawCircle(tint, radius = s * 0.085f, center = p(17f, 18f), style = stroke)
            }
            FsIcons.Cloud -> {
                val path = Path().apply {
                    moveTo(p(7f, 18.5f).x, p(7f, 18.5f).y)
                    cubicTo(p(3.5f, 18.5f).x, p(3.5f, 18.5f).y, p(2.5f, 14f).x, p(2.5f, 14f).y, p(6.4f, 12.8f).x, p(6.4f, 12.8f).y)
                    cubicTo(p(7f, 8f).x, p(7f, 8f).y, p(13f, 7f).x, p(13f, 7f).y, p(15.5f, 10.5f).x, p(15.5f, 10.5f).y)
                    cubicTo(p(19f, 10f).x, p(19f, 10f).y, p(21f, 13f).x, p(21f, 13f).y, p(17.5f, 18.5f).x, p(17.5f, 18.5f).y)
                    close()
                }
                drawPath(path, tint, style = stroke)
            }
            FsIcons.Anchor -> {
                drawCircle(tint, radius = s * 0.085f, center = p(12f, 5f), style = stroke)
                drawLine(tint, p(12f, 7f), p(12f, 21f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(5f, 13f), p(3f, 13f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(19f, 13f), p(21f, 13f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                val arms = Path().apply {
                    moveTo(p(5f, 13f).x, p(5f, 13f).y)
                    quadraticTo(p(12f, 22f).x, p(12f, 22f).y, p(19f, 13f).x, p(19f, 13f).y)
                }
                drawPath(arms, tint, style = stroke)
                drawLine(tint, p(8.5f, 10f), p(15.5f, 10f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            FsIcons.Bag -> {
                val bag = Path().apply {
                    moveTo(p(5.5f, 8f).x, p(5.5f, 8f).y)
                    lineTo(p(18.5f, 8f).x, p(18.5f, 8f).y)
                    lineTo(p(17.3f, 20.2f).x, p(17.3f, 20.2f).y)
                    quadraticTo(p(17.3f, 21f).x, p(17.3f, 21f).y, p(16.3f, 21f).x, p(16.3f, 21f).y)
                    lineTo(p(7.7f, 21f).x, p(7.7f, 21f).y)
                    quadraticTo(p(6.7f, 21f).x, p(6.7f, 21f).y, p(6.7f, 20.2f).x, p(6.7f, 20.2f).y)
                    close()
                }
                drawPath(bag, tint, style = stroke)
                drawPath(
                    Path().apply {
                        moveTo(p(9f, 10f).x, p(9f, 10f).y)
                        lineTo(p(9f, 6.5f).x, p(9f, 6.5f).y)
                        quadraticTo(p(12f, 3.5f).x, p(12f, 3.5f).y, p(15f, 6.5f).x, p(15f, 6.5f).y)
                        lineTo(p(15f, 10f).x, p(15f, 10f).y)
                    },
                    tint,
                    style = stroke,
                )
            }
            FsIcons.Jobs -> {
                drawRoundRect(
                    tint,
                    topLeft = p(5f, 4.5f),
                    size = androidx.compose.ui.geometry.Size(p(19f, 21f).x - p(5f, 4.5f).x, p(21f, 21f).y - p(4.5f, 4.5f).y),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.1f),
                    style = stroke,
                )
                drawLine(tint, p(9f, 3.5f), p(15f, 3.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(9f, 3.5f), p(9f, 6.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(15f, 3.5f), p(15f, 6.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(8.8f, 12f), p(15.2f, 12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(8.8f, 16f), p(12.8f, 16f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            FsIcons.Target -> {
                drawCircle(tint, radius = s * 0.375f, center = p(12f, 12f), style = stroke)
                drawCircle(tint, radius = s * 0.21f, center = p(12f, 12f), style = stroke)
                drawCircle(tint, radius = s * 0.05f, center = p(12f, 12f))
            }
            FsIcons.Up -> {
                drawCircle(tint, radius = s * 0.375f, center = p(12f, 12f), style = stroke)
                drawLine(tint, p(12f, 16.5f), p(12f, 7.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                val chev = Path().apply {
                    moveTo(p(8.3f, 11.2f).x, p(8.3f, 11.2f).y)
                    lineTo(p(12f, 7.5f).x, p(12f, 7.5f).y)
                    lineTo(p(15.7f, 11.2f).x, p(15.7f, 11.2f).y)
                }
                drawPath(chev, tint, style = stroke)
            }
            FsIcons.Store -> {
                drawPath(
                    Path().apply {
                        moveTo(p(3.5f, 9.5f).x, p(3.5f, 9.5f).y)
                        lineTo(p(5.5f, 4f).x, p(5.5f, 4f).y)
                        lineTo(p(18.5f, 4f).x, p(18.5f, 4f).y)
                        lineTo(p(20.5f, 9.5f).x, p(20.5f, 9.5f).y)
                    },
                    tint,
                    style = stroke,
                )
                drawLine(tint, p(3.5f, 9.5f), p(20.5f, 9.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(4.5f, 9.5f), p(4.5f, 20f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(19.5f, 9.5f), p(19.5f, 20f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(4.5f, 20f), p(19.5f, 20f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawPath(
                    Path().apply {
                        moveTo(p(9.5f, 20f).x, p(9.5f, 20f).y)
                        lineTo(p(9.5f, 14.5f).x, p(9.5f, 14.5f).y)
                        lineTo(p(14.5f, 14.5f).x, p(14.5f, 14.5f).y)
                        lineTo(p(14.5f, 20f).x, p(14.5f, 20f).y)
                    },
                    tint,
                    style = stroke,
                )
            }
            FsIcons.Sun -> {
                drawCircle(tint, radius = s * 0.17f, center = p(12f, 12f), style = stroke)
                listOf(
                    p(12f, 2.5f) to p(12f, 4.5f),
                    p(12f, 19.5f) to p(12f, 21.5f),
                    p(2.5f, 12f) to p(4.5f, 12f),
                    p(19.5f, 12f) to p(21.5f, 12f),
                    p(5.3f, 5.3f) to p(6.7f, 6.7f),
                    p(17.3f, 17.3f) to p(18.7f, 18.7f),
                    p(5.3f, 18.7f) to p(6.7f, 17.3f),
                    p(17.3f, 6.7f) to p(18.7f, 5.3f),
                ).forEach { (a, b) ->
                    drawLine(tint, a, b, strokeWidth = stroke.width, cap = StrokeCap.Round)
                }
            }
            FsIcons.Map -> {
                val fold = Path().apply {
                    moveTo(p(9f, 4f).x, p(9f, 4f).y)
                    lineTo(p(3.5f, 6f).x, p(3.5f, 6f).y)
                    lineTo(p(3.5f, 20f).x, p(3.5f, 20f).y)
                    lineTo(p(9f, 18f).x, p(9f, 18f).y)
                    lineTo(p(15f, 20f).x, p(15f, 20f).y)
                    lineTo(p(20.5f, 18f).x, p(20.5f, 18f).y)
                    lineTo(p(20.5f, 4f).x, p(20.5f, 4f).y)
                    lineTo(p(15f, 6f).x, p(15f, 6f).y)
                    close()
                }
                drawPath(fold, tint, style = stroke)
                drawLine(tint, p(9f, 4f), p(9f, 18f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(15f, 6f), p(15f, 20f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            FsIcons.Users -> {
                drawCircle(tint, radius = s * 0.145f, center = p(9f, 8f), style = stroke)
                drawPath(
                    Path().apply {
                        moveTo(p(2.5f, 20f).x, p(2.5f, 20f).y)
                        quadraticTo(p(2.5f, 14f).x, p(2.5f, 14f).y, p(9f, 13.8f).x, p(9f, 13.8f).y)
                        quadraticTo(p(15.5f, 14f).x, p(15.5f, 14f).y, p(15.5f, 20f).x, p(15.5f, 20f).y)
                    },
                    tint,
                    style = stroke,
                )
                drawPath(
                    Path().apply {
                        moveTo(p(15.5f, 4.6f).x, p(15.5f, 4.6f).y)
                        quadraticTo(p(18.5f, 4.6f).x, p(18.5f, 4.6f).y, p(18.5f, 8f).x, p(18.5f, 8f).y)
                        quadraticTo(p(18.5f, 11.4f).x, p(18.5f, 11.4f).y, p(15.5f, 11.4f).x, p(15.5f, 11.4f).y)
                    },
                    tint,
                    style = stroke,
                )
                drawPath(
                    Path().apply {
                        moveTo(p(18f, 14.2f).x, p(18f, 14.2f).y)
                        quadraticTo(p(21.5f, 15f).x, p(21.5f, 15f).y, p(21.5f, 20f).x, p(21.5f, 20f).y)
                    },
                    tint,
                    style = stroke,
                )
            }
            FsIcons.Chart -> {
                drawLine(tint, p(5f, 19f), p(5f, 12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(11f, 19f), p(11f, 6f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(17f, 19f), p(17f, 9f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(3f, 21f), p(21f, 21f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            FsIcons.Book -> {
                drawPath(
                    Path().apply {
                        moveTo(p(5f, 5.5f).x, p(5f, 5.5f).y)
                        quadraticTo(p(5f, 3f).x, p(5f, 3f).y, p(7.5f, 3f).x, p(7.5f, 3f).y)
                        lineTo(p(19f, 3f).x, p(19f, 3f).y)
                        lineTo(p(19f, 18f).x, p(19f, 18f).y)
                        lineTo(p(7.5f, 18f).x, p(7.5f, 18f).y)
                        quadraticTo(p(5f, 18f).x, p(5f, 18f).y, p(5f, 20.5f).x, p(5f, 20.5f).y)
                        close()
                    },
                    tint,
                    style = stroke,
                )
                drawLine(tint, p(19f, 18f), p(19f, 23f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(19f, 23f), p(7.5f, 23f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(9f, 7.5f), p(15f, 7.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            FsIcons.Star -> {
                val star = Path().apply {
                    moveTo(p(12f, 3.5f).x, p(12f, 3.5f).y)
                    lineTo(p(14.6f, 8.9f).x, p(14.6f, 8.9f).y)
                    lineTo(p(20.5f, 9.7f).x, p(20.5f, 9.7f).y)
                    lineTo(p(16.2f, 13.8f).x, p(16.2f, 13.8f).y)
                    lineTo(p(17.2f, 19.6f).x, p(17.2f, 19.6f).y)
                    lineTo(p(12f, 16.8f).x, p(12f, 16.8f).y)
                    lineTo(p(6.8f, 19.6f).x, p(6.8f, 19.6f).y)
                    lineTo(p(7.8f, 13.8f).x, p(7.8f, 13.8f).y)
                    lineTo(p(3.5f, 9.7f).x, p(3.5f, 9.7f).y)
                    lineTo(p(9.4f, 8.9f).x, p(9.4f, 8.9f).y)
                    close()
                }
                drawPath(star, tint, style = stroke)
            }
            FsIcons.Fish -> {
                drawPath(
                    Path().apply {
                        moveTo(p(3f, 8.5f).x, p(3f, 8.5f).y)
                        lineTo(p(6f, 12f).x, p(6f, 12f).y)
                        lineTo(p(3f, 15.5f).x, p(3f, 15.5f).y)
                    },
                    tint,
                    style = stroke,
                )
                drawPath(
                    Path().apply {
                        moveTo(p(6f, 12f).x, p(6f, 12f).y)
                        cubicTo(
                            p(8f, 8.6f).x, p(8f, 8.6f).y,
                            p(11f, 7f).x, p(11f, 7f).y,
                            p(14f, 7f).x, p(14f, 7f).y,
                        )
                        cubicTo(
                            p(17.4f, 7f).x, p(17.4f, 7f).y,
                            p(20f, 9.4f).x, p(20f, 9.4f).y,
                            p(21f, 12f).x, p(21f, 12f).y,
                        )
                        cubicTo(
                            p(20f, 14.6f).x, p(20f, 14.6f).y,
                            p(17.4f, 17f).x, p(17.4f, 17f).y,
                            p(14f, 17f).x, p(14f, 17f).y,
                        )
                        cubicTo(
                            p(11f, 17f).x, p(11f, 17f).y,
                            p(8f, 15.4f).x, p(8f, 15.4f).y,
                            p(6f, 12f).x, p(6f, 12f).y,
                        )
                    },
                    tint,
                    style = stroke,
                )
                drawCircle(tint, radius = s * 0.04f, center = p(16.6f, 11.2f))
            }
            FsIcons.Logout -> {
                drawPath(
                    Path().apply {
                        moveTo(p(14f, 4f).x, p(14f, 4f).y)
                        lineTo(p(18.5f, 4f).x, p(18.5f, 4f).y)
                        quadraticTo(p(20f, 4f).x, p(20f, 4f).y, p(20f, 5.5f).x, p(20f, 5.5f).y)
                        lineTo(p(20f, 18.5f).x, p(20f, 18.5f).y)
                        quadraticTo(p(20f, 20f).x, p(20f, 20f).y, p(18.5f, 20f).x, p(18.5f, 20f).y)
                        lineTo(p(14f, 20f).x, p(14f, 20f).y)
                    },
                    tint,
                    style = stroke,
                )
                drawLine(tint, p(5.5f, 12f), p(15f, 12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                val arrow = Path().apply {
                    moveTo(p(9.5f, 8f).x, p(9.5f, 8f).y)
                    lineTo(p(5.5f, 12f).x, p(5.5f, 12f).y)
                    lineTo(p(9.5f, 16f).x, p(9.5f, 16f).y)
                }
                drawPath(arrow, tint, style = stroke)
            }
            FsIcons.Spark -> {
                val spark = Path().apply {
                    moveTo(p(12f, 3.5f).x, p(12f, 3.5f).y)
                    lineTo(p(13.8f, 8.5f).x, p(13.8f, 8.5f).y)
                    lineTo(p(18.8f, 10.3f).x, p(18.8f, 10.3f).y)
                    lineTo(p(13.8f, 12.1f).x, p(13.8f, 12.1f).y)
                    lineTo(p(12f, 17.1f).x, p(12f, 17.1f).y)
                    lineTo(p(10.2f, 12.1f).x, p(10.2f, 12.1f).y)
                    lineTo(p(5.2f, 10.3f).x, p(5.2f, 10.3f).y)
                    lineTo(p(10.2f, 8.5f).x, p(10.2f, 8.5f).y)
                    close()
                }
                drawPath(spark, tint, style = stroke)
            }
            FsIcons.Check -> {
                val check = Path().apply {
                    moveTo(p(5f, 12.5f).x, p(5f, 12.5f).y)
                    lineTo(p(9.5f, 17f).x, p(9.5f, 17f).y)
                    lineTo(p(19f, 7.5f).x, p(19f, 7.5f).y)
                }
                drawPath(check, tint, style = stroke)
            }
            FsIcons.Chevron -> {
                val chev = Path().apply {
                    moveTo(p(9f, 6f).x, p(9f, 6f).y)
                    lineTo(p(15f, 12f).x, p(15f, 12f).y)
                    lineTo(p(9f, 18f).x, p(9f, 18f).y)
                }
                drawPath(chev, tint, style = stroke)
            }
            FsIcons.Box -> {
                val box = Path().apply {
                    moveTo(p(3.5f, 7.5f).x, p(3.5f, 7.5f).y)
                    lineTo(p(12f, 3f).x, p(12f, 3f).y)
                    lineTo(p(20.5f, 7.5f).x, p(20.5f, 7.5f).y)
                    lineTo(p(20.5f, 16.5f).x, p(20.5f, 16.5f).y)
                    lineTo(p(12f, 21f).x, p(12f, 21f).y)
                    lineTo(p(3.5f, 16.5f).x, p(3.5f, 16.5f).y)
                    close()
                }
                drawPath(box, tint, style = stroke)
                drawLine(tint, p(3.5f, 7.5f), p(12f, 12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(20.5f, 7.5f), p(12f, 12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(12f, 12f), p(12f, 21f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            FsIcons.Lock -> {
                drawRoundRect(
                    tint,
                    topLeft = p(5f, 10.5f),
                    size = androidx.compose.ui.geometry.Size(
                        p(19f, 20.5f).x - p(5f, 10.5f).x,
                        p(20.5f, 20.5f).y - p(10.5f, 10.5f).y,
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.1f),
                    style = stroke,
                )
                drawPath(
                    Path().apply {
                        moveTo(p(8.5f, 10.5f).x, p(8.5f, 10.5f).y)
                        lineTo(p(8.5f, 8f).x, p(8.5f, 8f).y)
                        quadraticTo(p(8.5f, 4.5f).x, p(8.5f, 4.5f).y, p(12f, 4.5f).x, p(12f, 4.5f).y)
                        quadraticTo(p(15.5f, 4.5f).x, p(15.5f, 4.5f).y, p(15.5f, 8f).x, p(15.5f, 8f).y)
                        lineTo(p(15.5f, 10.5f).x, p(15.5f, 10.5f).y)
                    },
                    tint,
                    style = stroke,
                )
            }
            FsIcons.Clock -> {
                drawCircle(tint, radius = s * 0.375f, center = p(12f, 12f), style = stroke)
                drawLine(tint, p(12f, 7.5f), p(12f, 12f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(12f, 12f), p(15f, 14f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            FsIcons.Alert -> {
                val tri = Path().apply {
                    moveTo(p(12f, 3.5f).x, p(12f, 3.5f).y)
                    lineTo(p(21.5f, 20f).x, p(21.5f, 20f).y)
                    lineTo(p(2.5f, 20f).x, p(2.5f, 20f).y)
                    close()
                }
                drawPath(tri, tint, style = stroke)
                drawLine(tint, p(12f, 10f), p(12f, 14.2f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawCircle(tint, radius = s * 0.035f, center = p(12f, 17.2f))
            }
            FsIcons.Refresh -> {
                drawPath(
                    Path().apply {
                        moveTo(p(20f, 11.5f).x, p(20f, 11.5f).y)
                        quadraticTo(p(20f, 4.5f).x, p(20f, 4.5f).y, p(12f, 4f).x, p(12f, 4f).y)
                        quadraticTo(p(4f, 4.5f).x, p(4f, 4.5f).y, p(4f, 12f).x, p(4f, 12f).y)
                        quadraticTo(p(4f, 19.5f).x, p(4f, 19.5f).y, p(12f, 20f).x, p(12f, 20f).y)
                        quadraticTo(p(17.5f, 20f).x, p(17.5f, 20f).y, p(17.7f, 17f).x, p(17.7f, 17f).y)
                    },
                    tint,
                    style = stroke,
                )
                drawPath(
                    Path().apply {
                        moveTo(p(20f, 5f).x, p(20f, 5f).y)
                        lineTo(p(20f, 11.5f).x, p(20f, 11.5f).y)
                        lineTo(p(13.5f, 11.5f).x, p(13.5f, 11.5f).y)
                    },
                    tint,
                    style = stroke,
                )
            }
            FsIcons.Flame -> {
                drawPath(
                    Path().apply {
                        moveTo(p(12f, 3f).x, p(12f, 3f).y)
                        cubicTo(p(12.8f, 6.2f).x, p(12.8f, 6.2f).y, p(17f, 8f).x, p(17f, 8f).y, p(17f, 13f).x, p(17f, 13f).y)
                        cubicTo(p(17f, 16.8f).x, p(17f, 16.8f).y, p(14.8f, 19.5f).x, p(14.8f, 19.5f).y, p(12f, 19.5f).x, p(12f, 19.5f).y)
                        cubicTo(p(9.2f, 19.5f).x, p(9.2f, 19.5f).y, p(7f, 16.8f).x, p(7f, 16.8f).y, p(7f, 13f).x, p(7f, 13f).y)
                        cubicTo(p(7f, 10.8f).x, p(7f, 10.8f).y, p(8.1f, 9.3f).x, p(8.1f, 9.3f).y, p(9.2f, 8.3f).x, p(9.2f, 8.3f).y)
                        cubicTo(p(9.3f, 10.3f).x, p(9.3f, 10.3f).y, p(10.2f, 11.5f).x, p(10.2f, 11.5f).y, p(11.3f, 11.5f).x, p(11.3f, 11.5f).y)
                        cubicTo(p(11f, 8.4f).x, p(11f, 8.4f).y, p(10.7f, 6.2f).x, p(10.7f, 6.2f).y, p(12f, 3f).x, p(12f, 3f).y)
                        close()
                    },
                    tint,
                    style = stroke,
                )
            }
            FsIcons.Gift -> {
                drawRoundRect(
                    tint,
                    topLeft = p(3.5f, 8f),
                    size = androidx.compose.ui.geometry.Size(
                        p(20.5f, 12f).x - p(3.5f, 8f).x,
                        p(12f, 12f).y - p(8f, 8f).y,
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.04f),
                    style = stroke,
                )
                drawLine(tint, p(5f, 12f), p(5f, 20.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(19f, 12f), p(19f, 20.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(5f, 20.5f), p(19f, 20.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, p(12f, 8f), p(12f, 20.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawPath(
                    Path().apply {
                        moveTo(p(12f, 8f).x, p(12f, 8f).y)
                        cubicTo(p(10.5f, 4.5f).x, p(10.5f, 4.5f).y, p(6.5f, 4f).x, p(6.5f, 4f).y, p(6.5f, 6.5f).x, p(6.5f, 6.5f).y)
                        cubicTo(p(6.5f, 8f).x, p(6.5f, 8f).y, p(9f, 8f).x, p(9f, 8f).y, p(12f, 8f).x, p(12f, 8f).y)
                        close()
                    },
                    tint,
                    style = stroke,
                )
                drawPath(
                    Path().apply {
                        moveTo(p(12f, 8f).x, p(12f, 8f).y)
                        cubicTo(p(13.5f, 4.5f).x, p(13.5f, 4.5f).y, p(17.5f, 4f).x, p(17.5f, 4f).y, p(17.5f, 6.5f).x, p(17.5f, 6.5f).y)
                        cubicTo(p(17.5f, 8f).x, p(17.5f, 8f).y, p(15f, 8f).x, p(15f, 8f).y, p(12f, 8f).x, p(12f, 8f).y)
                        close()
                    },
                    tint,
                    style = stroke,
                )
            }
            FsIcons.Boat -> {
                drawPath(
                    Path().apply {
                        moveTo(p(3f, 14.5f).x, p(3f, 14.5f).y)
                        lineTo(p(21f, 14.5f).x, p(21f, 14.5f).y)
                        lineTo(p(18.8f, 19.5f).x, p(18.8f, 19.5f).y)
                        lineTo(p(5.2f, 19.5f).x, p(5.2f, 19.5f).y)
                        close()
                    },
                    tint,
                    style = stroke,
                )
                drawLine(tint, p(12f, 3.5f), p(12f, 14.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawPath(
                    Path().apply {
                        moveTo(p(12f, 4.5f).x, p(12f, 4.5f).y)
                        lineTo(p(18f, 12.5f).x, p(18f, 12.5f).y)
                        lineTo(p(12f, 12.5f).x, p(12f, 12.5f).y)
                        close()
                    },
                    tint,
                    style = stroke,
                )
            }
            FsIcons.Trend -> {
                drawPath(
                    Path().apply {
                        moveTo(p(3f, 17f).x, p(3f, 17f).y)
                        lineTo(p(9f, 11f).x, p(9f, 11f).y)
                        lineTo(p(13f, 15f).x, p(13f, 15f).y)
                        lineTo(p(21f, 7f).x, p(21f, 7f).y)
                    },
                    tint,
                    style = stroke,
                )
                drawPath(
                    Path().apply {
                        moveTo(p(15f, 7f).x, p(15f, 7f).y)
                        lineTo(p(21f, 7f).x, p(21f, 7f).y)
                        lineTo(p(21f, 13f).x, p(21f, 13f).y)
                    },
                    tint,
                    style = stroke,
                )
            }
        }
    }
}

@Composable
fun FsSectionHead(
    title: String,
    meta: String? = null,
    modifier: Modifier = Modifier,
) {
    val p = LocalHarborPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontFamily = MaterialTheme.typography.headlineSmall.fontFamily, fontWeight = FontWeight.Bold), color = p.ink)
        if (meta != null) {
            Text(meta, style = MaterialTheme.typography.labelMedium, color = p.muted)
        }
    }
}

@Composable
fun FsRow(
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (RowScope.() -> Unit)? = null,
    title: String,
    subtitle: String? = null,
) {
    val p = LocalHarborPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
        trailing?.invoke(this)
    }
}
