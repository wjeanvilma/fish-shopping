package com.willio.jeanvilma.fishshopping.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Brand palette mirrors shared/tokens/design-tokens.json and designs/mobile/assets/styles.css.
 * Light vals remain the default imports; [HarborPalette] supplies theme-aware sets.
 */

// Light (default brand)
val Ink = Color(0xFF153449)
val Ink2 = Color(0xFF2C4A5E)
val Action = Color(0xFF008F95)
val ActionPress = Color(0xFF00777C)
val Reward = Color(0xFFE8AF4A)
val RewardSoft = Color(0xFFFDF3DF)
val TealSoft = Color(0xFFE2F3F3)
val PanelSurface = Color(0xFFFBF7EF)
val PanelMuted = Color(0xFFEFE8DA)
val Canvas = Color(0xFFF6F8F9)
val CardWhite = Color(0xFFFFFFFF)
val Line = Color(0xFFE5ECEF)
val Line2 = Color(0xFFEEF2F4)
val OnAction = Color(0xFFFFFFFF)
val Danger = Color(0xFFB3412E)
val Coral = Color(0xFFE0684F)
val CoralSoft = Color(0xFFFCEBE6)
val Water = Color(0xFF2E7FA8)
val SeaSoft = Color(0xFFE3F1F8)
val Muted = Color(0xFF627683)
val Sky = Color(0xFF9FD3EA)
val RewardText = Color(0xFF8A5A10)
val Leaf = Color(0xFF3E9B63)
val LeafSoft = Color(0xFFE5F4EA)
val LeafInk = Color(0xFF2C7A4B)

// Dark
val InkDark = Color(0xFFE8F1F6)
val Ink2Dark = Color(0xFFC5D4DE)
val ActionDark = Color(0xFF2BB8BE)
val ActionPressDark = Color(0xFF1FA0A6)
val RewardDark = Color(0xFFF0C15A)
val RewardSoftDark = Color(0xFF3A3020)
val TealSoftDark = Color(0xFF1A3336)
val PanelSurfaceDark = Color(0xFF1A2A35)
val PanelMutedDark = Color(0xFF243744)
val CanvasDark = Color(0xFF121E26)
val CardWhiteDark = Color(0xFF1A2A35)
val LineDark = Color(0xFF2C3E4A)
val Line2Dark = Color(0xFF243744)
val OnActionDark = Color(0xFF082226)
val DangerDark = Color(0xFFE57368)
val CoralDark = Color(0xFFE57368)
val CoralSoftDark = Color(0xFF3A2420)
val WaterDark = Color(0xFF3A8FBA)
val SeaSoftDark = Color(0xFF1A2F3A)
val MutedDark = Color(0xFF9BB0BC)
val SkyDark = Color(0xFF0E1A22)
val RewardTextDark = Color(0xFFF0C15A)
val LeafDark = Color(0xFF5BC484)
val LeafSoftDark = Color(0xFF1A3024)
val LeafInkDark = Color(0xFF8FDBA8)

data class HarborPalette(
    val ink: Color,
    val ink2: Color,
    val action: Color,
    val actionPress: Color,
    val reward: Color,
    val rewardSoft: Color,
    val tealSoft: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val canvas: Color,
    val card: Color,
    val line: Color,
    val line2: Color,
    val onAction: Color,
    val danger: Color,
    val coral: Color,
    val coralSoft: Color,
    val water: Color,
    val seaSoft: Color,
    val muted: Color,
    val sky: Color,
    val rewardText: Color,
    val leaf: Color,
    val leafSoft: Color,
    val leafInk: Color,
) {
    companion object {
        val Light = HarborPalette(
            ink = Ink,
            ink2 = Ink2,
            action = Action,
            actionPress = ActionPress,
            reward = Reward,
            rewardSoft = RewardSoft,
            tealSoft = TealSoft,
            surface = PanelSurface,
            surfaceMuted = PanelMuted,
            canvas = Canvas,
            card = CardWhite,
            line = Line,
            line2 = Line2,
            onAction = OnAction,
            danger = Danger,
            coral = Coral,
            coralSoft = CoralSoft,
            water = Water,
            seaSoft = SeaSoft,
            muted = Muted,
            sky = Sky,
            rewardText = RewardText,
            leaf = Leaf,
            leafSoft = LeafSoft,
            leafInk = LeafInk,
        )
        val Dark = HarborPalette(
            ink = InkDark,
            ink2 = Ink2Dark,
            action = ActionDark,
            actionPress = ActionPressDark,
            reward = RewardDark,
            rewardSoft = RewardSoftDark,
            tealSoft = TealSoftDark,
            surface = PanelSurfaceDark,
            surfaceMuted = PanelMutedDark,
            canvas = CanvasDark,
            card = CardWhiteDark,
            line = LineDark,
            line2 = Line2Dark,
            onAction = OnActionDark,
            danger = DangerDark,
            coral = CoralDark,
            coralSoft = CoralSoftDark,
            water = WaterDark,
            seaSoft = SeaSoftDark,
            muted = MutedDark,
            sky = SkyDark,
            rewardText = RewardTextDark,
            leaf = LeafDark,
            leafSoft = LeafSoftDark,
            leafInk = LeafInkDark,
        )
    }
}
