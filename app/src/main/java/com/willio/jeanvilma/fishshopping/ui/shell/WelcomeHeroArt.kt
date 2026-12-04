package com.willio.jeanvilma.fishshopping.ui.shell

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.willio.jeanvilma.fishshopping.ui.theme.FsDisplayFont

/**
 * Welcome hero matching designs/mobile/01-welcome.html SVG (390×480 art box).
 */
@Composable
fun WelcomeHeroArt(modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier.fillMaxSize()) {
        val sx = size.width / 390f
        val sy = size.height / 480f
        fun x(v: Float) = v * sx
        fun y(v: Float) = v * sy
        fun s(v: Float) = v * ((sx + sy) / 2f)

        drawRect(
            brush = Brush.verticalGradient(
                0f to Color(0xFFBFE4F3),
                0.62f to Color(0xFFFFE6C8),
            ),
            size = Size(size.width, y(300f)),
        )
        drawCircle(Color(0xFFFFD9A0).copy(alpha = 0.35f), radius = s(78f), center = Offset(x(285f), y(258f)))
        drawCircle(Color(0xFFFFC978), radius = s(46f), center = Offset(x(285f), y(258f)))

        val hill1 = Path().apply {
            moveTo(0f, y(268f))
            cubicTo(x(60f), y(240f), x(120f), y(250f), x(170f), y(262f))
            cubicTo(x(220f), y(274f), x(270f), y(246f), x(390f), y(262f))
            lineTo(x(390f), y(300f))
            lineTo(0f, y(300f))
            close()
        }
        drawPath(hill1, Color(0xFFA9D3C7))
        val hill2 = Path().apply {
            moveTo(x(180f), y(280f))
            cubicTo(x(240f), y(262f), x(300f), y(272f), x(390f), y(266f))
            lineTo(x(390f), y(300f))
            lineTo(x(180f), y(300f))
            close()
        }
        drawPath(hill2, Color(0xFF8CC2B5))

        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF7CC4DD), Color(0xFF3F9CC2))),
            topLeft = Offset(0f, y(290f)),
            size = Size(size.width, y(190f)),
        )
        listOf(
            Rect(x(250f), y(300f), x(320f), y(303f)),
            Rect(x(258f), y(312f), x(312f), y(315f)),
            Rect(x(265f), y(324f), x(305f), y(327f)),
            Rect(x(271f), y(338f), x(299f), y(341f)),
            Rect(x(276f), y(352f), x(294f), y(355f)),
        ).forEach {
            drawRoundRect(
                Color(0xFFFFE1AE).copy(alpha = 0.8f),
                it.topLeft,
                it.size,
                CornerRadius(s(1.5f)),
            )
        }

        drawWave(x(200f), y(330f), sx, Color.White.copy(alpha = 0.6f), s(2f))
        drawWave(x(330f), y(380f), sx, Color.White.copy(alpha = 0.6f), s(2f))
        drawWave(x(240f), y(420f), sx, Color.White.copy(alpha = 0.6f), s(2f))

        drawBird(x(90f), y(70f), sx, sy, Color(0xFF153449).copy(alpha = 0.55f))
        drawBird(x(250f), y(110f), sx, sy, Color(0xFF153449).copy(alpha = 0.55f), scale = 0.85f)
        drawBird(x(150f), y(140f), sx, sy, Color(0xFF153449).copy(alpha = 0.55f), scale = 0.7f)

        listOf(18f, 80f, 142f, 204f).forEach { px ->
            drawRect(Color(0xFF8D6237), Offset(x(px), y(340f)), Size(x(7f), y(140f)))
        }
        drawRoundRect(Color(0xFFB9864F), Offset(0f, y(328f)), Size(x(232f), y(16f)), CornerRadius(s(3f)))
        drawRect(Color(0xFF946535), Offset(0f, y(340f)), Size(x(232f), y(5f)))

        drawRoundRect(Color.White, Offset(x(44f), y(254f)), Size(x(160f), y(76f)), CornerRadius(s(6f)))
        drawRoundRect(Color(0xFFE7F2F6), Offset(x(58f), y(274f)), Size(x(132f), y(40f)), CornerRadius(s(5f)))
        drawFish(x(70f), y(276f), 0.30f * sx, Color(0xFF2F719C), Color(0xFF1D4F73))
        drawFish(x(110f), y(280f), 0.26f * sx, Color(0xFFE27752), Color(0xFFBF5634))
        drawFish(x(146f), y(277f), 0.28f * sx, Color(0xFFA7BDCB), Color(0xFF7D97A7))
        drawRoundRect(Color(0xFFF2E6D2), Offset(x(52f), y(312f)), Size(x(144f), y(10f)), CornerRadius(s(3f)))

        var ax = 34f
        var stripe = true
        while (ax < 214f) {
            val c = if (stripe) Color(0xFFE0684F) else Color.White
            drawRect(c, Offset(x(ax), y(232f)), Size(x(20f), y(24f)))
            val flap = Path().apply {
                moveTo(x(ax), y(255f))
                lineTo(x(ax + 20f), y(255f))
                lineTo(x(ax + 20f), y(259f))
                quadraticTo(x(ax + 10f), y(269f), x(ax), y(259f))
                close()
            }
            drawPath(flap, c)
            ax += 20f
            stripe = !stripe
        }
        drawRoundRect(Color(0xFFB3412E), Offset(x(30f), y(226f)), Size(x(188f), y(9f)), CornerRadius(s(4.5f)))

        drawRoundRect(Color(0xFF153449), Offset(x(74f), y(190f)), Size(x(100f), y(32f)), CornerRadius(s(10f)))
        drawRect(Color(0xFF153449), Offset(x(121f), y(221f)), Size(x(6f), y(6f)))
        val fishLabel = measurer.measure(
            text = "FISH",
            style = TextStyle(
                fontFamily = FsDisplayFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (16f * ((sx + sy) / 2f) / density).sp,
                letterSpacing = (2f * ((sx + sy) / 2f) / density).sp,
                color = Color(0xFFF2C66C),
            ),
        )
        drawText(
            fishLabel,
            topLeft = Offset(
                x(124f) - fishLabel.size.width / 2f,
                y(212f) - fishLabel.size.height * 0.75f,
            ),
        )

        drawRoundRect(Color(0xFFC8975F), Offset(x(208f), y(306f)), Size(x(22f), y(22f)), CornerRadius(s(3f)))
        drawLine(Color(0xFFA7763F), Offset(x(208f), y(314f)), Offset(x(230f), y(314f)), strokeWidth = s(1.6f))
        drawLine(Color(0xFFA7763F), Offset(x(208f), y(321f)), Offset(x(230f), y(321f)), strokeWidth = s(1.6f))

        val boatY = y(338f)
        val boatX = x(296f)
        val hull = Path().apply {
            moveTo(boatX, boatY + 18f * sy)
            lineTo(boatX + 70f * sx, boatY + 18f * sy)
            lineTo(boatX + 61f * sx, boatY + 33f * sy)
            lineTo(boatX + 9f * sx, boatY + 33f * sy)
            close()
        }
        drawPath(hull, Color.White)
        val tealBand = Path().apply {
            moveTo(boatX, boatY + 18f * sy)
            lineTo(boatX + 70f * sx, boatY + 18f * sy)
            lineTo(boatX + 67f * sx, boatY + 23f * sy)
            lineTo(boatX + 3f * sx, boatY + 23f * sy)
            close()
        }
        drawPath(tealBand, Color(0xFF008F95))
        val sail = Path().apply {
            moveTo(boatX + 34f * sx, boatY - 14f * sy)
            lineTo(boatX + 34f * sx, boatY + 18f * sy)
            lineTo(boatX + 56f * sx, boatY + 14f * sy)
            close()
        }
        drawPath(sail, Color(0xFFFFF7E8))
        drawPath(sail, Color(0xFF153449), style = Stroke(width = s(1.6f)))

        drawFish(x(244f), y(300f), 0.36f * sx, Color(0xFFE8AF4A), Color(0xFFB97F1D), rotation = -28f)
        drawCircle(Color.White.copy(alpha = 0.8f), radius = s(2.5f), center = Offset(x(236f), y(336f)))
        drawCircle(Color.White.copy(alpha = 0.8f), radius = s(1.8f), center = Offset(x(246f), y(342f)))
        drawCircle(Color.White.copy(alpha = 0.8f), radius = s(2f), center = Offset(x(272f), y(328f)))

        drawRect(
            brush = Brush.verticalGradient(
                0f to Color(0xFFF6F8F9).copy(alpha = 0f),
                1f to Color(0xFFF6F8F9),
            ),
            topLeft = Offset(0f, y(400f)),
            size = Size(size.width, y(80f)),
        )
    }
}

private fun DrawScope.drawWave(ox: Float, oy: Float, sx: Float, color: Color, stroke: Float) {
    val path = Path().apply {
        moveTo(ox, oy)
        quadraticTo(ox + 8f * sx, oy - 5f * sx, ox + 16f * sx, oy)
        quadraticTo(ox + 24f * sx, oy + 5f * sx, ox + 32f * sx, oy)
    }
    drawPath(path, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
}

private fun DrawScope.drawBird(ox: Float, oy: Float, sx: Float, sy: Float, color: Color, scale: Float = 1f) {
    val path = Path().apply {
        moveTo(ox, oy)
        quadraticTo(ox + 6f * sx * scale, oy - 6f * sy * scale, ox + 12f * sx * scale, oy)
        quadraticTo(ox + 18f * sx * scale, oy - 6f * sy * scale, ox + 24f * sx * scale, oy)
    }
    drawPath(path, color, style = Stroke(width = 2.2f * ((sx + sy) / 2f) * scale, cap = StrokeCap.Round))
}

private fun DrawScope.drawFish(
    ox: Float,
    oy: Float,
    scale: Float,
    body: Color,
    outline: Color,
    rotation: Float = 0f,
) {
    withTransform({
        translate(left = ox, top = oy)
        if (rotation != 0f) rotate(rotation, pivot = Offset.Zero)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        val tail = Path().apply {
            moveTo(78f, 30f)
            lineTo(99f, 13f)
            quadraticTo(94f, 30f, 99f, 47f)
            close()
        }
        drawPath(tail, outline)
        drawPath(
            Path().apply {
                moveTo(38f, 12f)
                quadraticTo(52f, -1f, 66f, 12f)
                close()
            },
            outline,
        )
        drawPath(
            Path().apply {
                moveTo(50f, 46f)
                quadraticTo(58f, 56f, 64f, 46f)
                close()
            },
            outline,
        )
        drawPath(
            Path().apply {
                moveTo(8f, 30f)
                cubicTo(22f, 6f, 66f, 4f, 84f, 30f)
                cubicTo(66f, 56f, 22f, 54f, 8f, 30f)
                close()
            },
            body,
        )
        drawPath(
            Path().apply {
                moveTo(14f, 34f)
                cubicTo(30f, 50f, 62f, 50f, 80f, 33f)
                cubicTo(60f, 41f, 34f, 42f, 14f, 34f)
                close()
            },
            Color.White.copy(alpha = 0.85f),
        )
        drawCircle(Color.White, radius = 5f, center = Offset(22f, 26f))
        drawCircle(Color(0xFF153449), radius = 2.6f, center = Offset(21f, 26f))
    }
}
