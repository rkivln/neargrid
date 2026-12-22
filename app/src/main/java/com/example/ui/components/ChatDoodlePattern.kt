package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

private enum class DoodleMotif {
    SPEECH_BUBBLE,
    PAPER_PLANE,
    HEART,
    SMILE,
    CAMERA,
    ENVELOPE,
    STAR,
    MOON,
    MUSIC_NOTE,
    COFFEE_MUG,
    HEADPHONES,
    PHONE,
    BELL,
    LOCATION_PIN,
    DOUBLE_BUBBLE,
    LIGHTNING,
    CHECK_CIRCLE,
    SPARKLE
}

private data class DoodlePlacement(
    val motif: DoodleMotif,
    val xDp: Float,
    val yDp: Float,
    val sizeDp: Float,
    val rotationDeg: Float
)

/**
 * Hand-balanced 260dp x 260dp seamless tile containing classic WhatsApp-style
 * messaging motifs. Alternating rows are half-shifted horizontally when tiled
 * so the pattern feels organic across phones, foldables, and mini-previews.
 */
private val DOODLE_TILE_PLACEMENTS = listOf(
    DoodlePlacement(DoodleMotif.SPEECH_BUBBLE, 34f, 34f, 22f, -14f),
    DoodlePlacement(DoodleMotif.STAR, 84f, 26f, 15f, 18f),
    DoodlePlacement(DoodleMotif.PAPER_PLANE, 134f, 38f, 23f, -18f),
    DoodlePlacement(DoodleMotif.HEART, 188f, 28f, 17f, 15f),
    DoodlePlacement(DoodleMotif.MUSIC_NOTE, 232f, 44f, 18f, -12f),

    DoodlePlacement(DoodleMotif.COFFEE_MUG, 54f, 82f, 20f, 10f),
    DoodlePlacement(DoodleMotif.ENVELOPE, 110f, 84f, 22f, -9f),
    DoodlePlacement(DoodleMotif.SMILE, 166f, 86f, 20f, 16f),
    DoodlePlacement(DoodleMotif.CAMERA, 222f, 94f, 21f, -16f),

    DoodlePlacement(DoodleMotif.LOCATION_PIN, 28f, 132f, 19f, -12f),
    DoodlePlacement(DoodleMotif.DOUBLE_BUBBLE, 84f, 138f, 24f, 11f),
    DoodlePlacement(DoodleMotif.SPARKLE, 138f, 130f, 16f, 8f),
    DoodlePlacement(DoodleMotif.HEADPHONES, 188f, 140f, 22f, -15f),
    DoodlePlacement(DoodleMotif.CHECK_CIRCLE, 236f, 148f, 17f, 14f),

    DoodlePlacement(DoodleMotif.MOON, 50f, 186f, 19f, -20f),
    DoodlePlacement(DoodleMotif.PHONE, 104f, 194f, 20f, 18f),
    DoodlePlacement(DoodleMotif.BELL, 158f, 190f, 19f, -11f),
    DoodlePlacement(DoodleMotif.LIGHTNING, 214f, 196f, 18f, 15f),

    DoodlePlacement(DoodleMotif.HEART, 32f, 234f, 14f, -18f),
    DoodlePlacement(DoodleMotif.SPEECH_BUBBLE, 126f, 238f, 18f, 12f),
    DoodlePlacement(DoodleMotif.STAR, 238f, 236f, 14f, -14f)
)

private val MICRO_DOTS_DP = listOf(
    18f to 74f,
    78f to 58f,
    158f to 58f,
    208f to 62f,
    60f to 114f,
    126f to 110f,
    204f to 118f,
    38f to 162f,
    136f to 164f,
    176f to 168f,
    244f to 180f,
    80f to 222f,
    178f to 222f,
    210f to 248f
)

private val MICRO_CROSSES_DP = listOf(
    112f to 18f,
    248f to 20f,
    22f to 102f,
    144f to 64f,
    116f to 160f,
    244f to 122f,
    18f to 208f,
    152f to 232f,
    194f to 226f
)

/**
 * Draws a subtle, seamlessly tiling classic WhatsApp-style doodle outline layer
 * directly onto a [DrawScope] with zero bitmap allocations per frame.
 */
fun DrawScope.drawClassicChatDoodles(
    lineColor: Color = Color.White.copy(alpha = 0.058f),
    accentColor: Color = Color.White.copy(alpha = 0.044f)
) {
    val tilePx = 260.dp.toPx()
    if (tilePx <= 0f || size.width <= 0f || size.height <= 0f) return

    val stroke = Stroke(
        width = 1.35.dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val fineStroke = Stroke(
        width = 1.05.dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    val rows = ceil(size.height / tilePx).toInt() + 1
    val cols = ceil(size.width / tilePx).toInt() + 2
    val dotRadius = 1.55.dp.toPx()
    val crossHalf = 2.6.dp.toPx()

    for (row in 0 until rows) {
        val offsetY = row * tilePx
        // Brick/half-drop horizontal shift prevents obvious vertical alignment
        val rowShiftX = if (row % 2 == 1) -tilePx * 0.45f else 0f
        for (col in 0 until cols) {
            val offsetX = col * tilePx + rowShiftX
            if (offsetX > size.width + tilePx || offsetX + tilePx < -tilePx) continue

            translate(left = offsetX, top = offsetY) {
                for (item in DOODLE_TILE_PLACEMENTS) {
                    val cx = item.xDp.dp.toPx()
                    val cy = item.yDp.dp.toPx()
                    val s = item.sizeDp.dp.toPx()
                    rotate(degrees = item.rotationDeg, pivot = Offset(cx, cy)) {
                        drawDoodleMotif(
                            motif = item.motif,
                            center = Offset(cx, cy),
                            s = s,
                            color = lineColor,
                            stroke = stroke
                        )
                    }
                }

                for ((dx, dy) in MICRO_DOTS_DP) {
                    drawCircle(
                        color = accentColor,
                        radius = dotRadius,
                        center = Offset(dx.dp.toPx(), dy.dp.toPx())
                    )
                }

                for ((cxDp, cyDp) in MICRO_CROSSES_DP) {
                    val cx = cxDp.dp.toPx()
                    val cy = cyDp.dp.toPx()
                    drawLine(accentColor, Offset(cx - crossHalf, cy), Offset(cx + crossHalf, cy), fineStroke.width, StrokeCap.Round)
                    drawLine(accentColor, Offset(cx, cy - crossHalf), Offset(cx, cy + crossHalf), fineStroke.width, StrokeCap.Round)
                }
            }
        }
    }
}

private fun DrawScope.drawDoodleMotif(
    motif: DoodleMotif,
    center: Offset,
    s: Float,
    color: Color,
    stroke: Stroke
) {
    val r = s * 0.5f
    val x = center.x
    val y = center.y

    when (motif) {
        DoodleMotif.SPEECH_BUBBLE -> {
            val path = Path().apply {
                moveTo(x - r * 0.78f, y - r * 0.58f)
                lineTo(x + r * 0.78f, y - r * 0.58f)
                quadraticTo(x + r * 0.96f, y - r * 0.58f, x + r * 0.96f, y - r * 0.34f)
                lineTo(x + r * 0.96f, y + r * 0.24f)
                quadraticTo(x + r * 0.96f, y + r * 0.48f, x + r * 0.72f, y + r * 0.48f)
                lineTo(x - r * 0.14f, y + r * 0.48f)
                lineTo(x - r * 0.58f, y + r * 0.84f)
                lineTo(x - r * 0.50f, y + r * 0.48f)
                lineTo(x - r * 0.72f, y + r * 0.48f)
                quadraticTo(x - r * 0.96f, y + r * 0.48f, x - r * 0.96f, y + r * 0.24f)
                lineTo(x - r * 0.96f, y - r * 0.34f)
                quadraticTo(x - r * 0.96f, y - r * 0.58f, x - r * 0.78f, y - r * 0.58f)
                close()
            }
            drawPath(path, color, style = stroke)
            drawLine(color, Offset(x - r * 0.45f, y - r * 0.18f), Offset(x + r * 0.45f, y - r * 0.18f), stroke.width, StrokeCap.Round)
            drawLine(color, Offset(x - r * 0.45f, y + r * 0.12f), Offset(x + r * 0.16f, y + r * 0.12f), stroke.width, StrokeCap.Round)
        }

        DoodleMotif.DOUBLE_BUBBLE -> {
            val back = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        rect = Rect(x - r * 0.2f, y - r * 0.76f, x + r * 0.96f, y + r * 0.06f),
                        cornerRadius = CornerRadius(r * 0.26f)
                    )
                )
            }
            drawPath(back, color, style = stroke)
            val front = Path().apply {
                moveTo(x - r * 0.78f, y - r * 0.22f)
                lineTo(x + r * 0.32f, y - r * 0.22f)
                quadraticTo(x + r * 0.52f, y - r * 0.22f, x + r * 0.52f, y - r * 0.02f)
                lineTo(x + r * 0.52f, y + r * 0.36f)
                quadraticTo(x + r * 0.52f, y + r * 0.56f, x + r * 0.32f, y + r * 0.56f)
                lineTo(x - r * 0.22f, y + r * 0.56f)
                lineTo(x - r * 0.58f, y + r * 0.86f)
                lineTo(x - r * 0.52f, y + r * 0.56f)
                lineTo(x - r * 0.78f, y + r * 0.56f)
                quadraticTo(x - r * 0.96f, y + r * 0.56f, x - r * 0.96f, y + r * 0.36f)
                lineTo(x - r * 0.96f, y - r * 0.02f)
                quadraticTo(x - r * 0.96f, y - r * 0.22f, x - r * 0.78f, y - r * 0.22f)
                close()
            }
            drawPath(front, color, style = stroke)
        }

        DoodleMotif.PAPER_PLANE -> {
            val plane = Path().apply {
                moveTo(x + r * 0.95f, y - r * 0.65f)
                lineTo(x - r * 0.92f, y + r * 0.02f)
                lineTo(x - r * 0.20f, y + r * 0.30f)
                lineTo(x + r * 0.22f, y + r * 0.86f)
                lineTo(x + r * 0.95f, y - r * 0.65f)
                close()
            }
            drawPath(plane, color, style = stroke)
            drawLine(color, Offset(x + r * 0.95f, y - r * 0.65f), Offset(x - r * 0.20f, y + r * 0.30f), stroke.width, StrokeCap.Round)
        }

        DoodleMotif.HEART -> {
            val heart = Path().apply {
                moveTo(x, y + r * 0.76f)
                cubicTo(x - r * 1.1f, y + r * 0.14f, x - r * 0.95f, y - r * 0.78f, x, y - r * 0.28f)
                cubicTo(x + r * 0.95f, y - r * 0.78f, x + r * 1.1f, y + r * 0.14f, x, y + r * 0.76f)
                close()
            }
            drawPath(heart, color, style = stroke)
        }

        DoodleMotif.SMILE -> {
            drawCircle(color, radius = r * 0.84f, center = center, style = stroke)
            drawCircle(color, radius = r * 0.09f, center = Offset(x - r * 0.30f, y - r * 0.20f))
            drawCircle(color, radius = r * 0.09f, center = Offset(x + r * 0.30f, y - r * 0.20f))
            drawArc(
                color = color,
                startAngle = 22f,
                sweepAngle = 136f,
                useCenter = false,
                topLeft = Offset(x - r * 0.44f, y - r * 0.26f),
                size = Size(r * 0.88f, r * 0.70f),
                style = stroke
            )
        }

        DoodleMotif.CAMERA -> {
            val body = Path().apply {
                moveTo(x - r * 0.88f, y - r * 0.34f)
                lineTo(x - r * 0.40f, y - r * 0.34f)
                lineTo(x - r * 0.24f, y - r * 0.62f)
                lineTo(x + r * 0.24f, y - r * 0.62f)
                lineTo(x + r * 0.40f, y - r * 0.34f)
                lineTo(x + r * 0.88f, y - r * 0.34f)
                quadraticTo(x + r * 0.98f, y - r * 0.34f, x + r * 0.98f, y - r * 0.18f)
                lineTo(x + r * 0.98f, y + r * 0.56f)
                quadraticTo(x + r * 0.98f, y + r * 0.72f, x + r * 0.82f, y + r * 0.72f)
                lineTo(x - r * 0.82f, y + r * 0.72f)
                quadraticTo(x - r * 0.98f, y + r * 0.72f, x - r * 0.98f, y + r * 0.56f)
                lineTo(x - r * 0.98f, y - r * 0.18f)
                quadraticTo(x - r * 0.98f, y - r * 0.34f, x - r * 0.88f, y - r * 0.34f)
                close()
            }
            drawPath(body, color, style = stroke)
            drawCircle(color, radius = r * 0.34f, center = Offset(x, y + r * 0.20f), style = stroke)
        }

        DoodleMotif.ENVELOPE -> {
            drawRoundRect(
                color = color,
                topLeft = Offset(x - r * 0.90f, y - r * 0.58f),
                size = Size(r * 1.80f, r * 1.16f),
                cornerRadius = CornerRadius(r * 0.18f),
                style = stroke
            )
            val flap = Path().apply {
                moveTo(x - r * 0.86f, y - r * 0.52f)
                lineTo(x, y + r * 0.12f)
                lineTo(x + r * 0.86f, y - r * 0.52f)
            }
            drawPath(flap, color, style = stroke)
        }

        DoodleMotif.STAR -> {
            val path = Path()
            val outer = r * 0.92f
            val inner = r * 0.40f
            for (i in 0 until 10) {
                val angle = -PI / 2.0 + i * (PI / 5.0)
                val rad = if (i % 2 == 0) outer else inner
                val px = x + (cos(angle) * rad).toFloat()
                val py = y + (sin(angle) * rad).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color, style = stroke)
        }

        DoodleMotif.MOON -> {
            val moon = Path().apply {
                moveTo(x + r * 0.36f, y - r * 0.78f)
                cubicTo(x - r * 0.88f, y - r * 0.78f, x - r * 0.96f, y + r * 0.72f, x + r * 0.26f, y + r * 0.76f)
                cubicTo(x - r * 0.24f, y + r * 0.42f, x - r * 0.22f, y - r * 0.38f, x + r * 0.36f, y - r * 0.78f)
                close()
            }
            drawPath(moon, color, style = stroke)
        }

        DoodleMotif.MUSIC_NOTE -> {
            drawCircle(color, radius = r * 0.28f, center = Offset(x - r * 0.36f, y + r * 0.56f), style = stroke)
            drawCircle(color, radius = r * 0.28f, center = Offset(x + r * 0.44f, y + r * 0.36f), style = stroke)
            val stem = Path().apply {
                moveTo(x - r * 0.08f, y + r * 0.52f)
                lineTo(x - r * 0.08f, y - r * 0.62f)
                lineTo(x + r * 0.72f, y - r * 0.80f)
                lineTo(x + r * 0.72f, y + r * 0.32f)
            }
            drawPath(stem, color, style = stroke)
            drawLine(color, Offset(x - r * 0.08f, y - r * 0.34f), Offset(x + r * 0.72f, y - r * 0.52f), stroke.width, StrokeCap.Round)
        }

        DoodleMotif.COFFEE_MUG -> {
            val mug = Path().apply {
                moveTo(x - r * 0.62f, y - r * 0.24f)
                lineTo(x + r * 0.44f, y - r * 0.24f)
                lineTo(x + r * 0.38f, y + r * 0.54f)
                quadraticTo(x + r * 0.34f, y + r * 0.76f, x - r * 0.09f, y + r * 0.76f)
                quadraticTo(x - r * 0.52f, y + r * 0.76f, x - r * 0.56f, y + r * 0.54f)
                close()
            }
            drawPath(mug, color, style = stroke)
            drawArc(
                color = color,
                startAngle = -85f,
                sweepAngle = 175f,
                useCenter = false,
                topLeft = Offset(x + r * 0.24f, y - r * 0.08f),
                size = Size(r * 0.58f, r * 0.52f),
                style = stroke
            )
            // Steam curls
            drawLine(color, Offset(x - r * 0.28f, y - r * 0.46f), Offset(x - r * 0.22f, y - r * 0.78f), stroke.width, StrokeCap.Round)
            drawLine(color, Offset(x + r * 0.12f, y - r * 0.46f), Offset(x + r * 0.18f, y - r * 0.78f), stroke.width, StrokeCap.Round)
        }

        DoodleMotif.HEADPHONES -> {
            drawArc(
                color = color,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(x - r * 0.78f, y - r * 0.78f),
                size = Size(r * 1.56f, r * 1.46f),
                style = stroke
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(x - r * 0.90f, y - r * 0.02f),
                size = Size(r * 0.36f, r * 0.72f),
                cornerRadius = CornerRadius(r * 0.16f),
                style = stroke
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(x + r * 0.54f, y - r * 0.02f),
                size = Size(r * 0.36f, r * 0.72f),
                cornerRadius = CornerRadius(r * 0.16f),
                style = stroke
            )
        }

        DoodleMotif.PHONE -> {
            val handset = Path().apply {
                moveTo(x - r * 0.68f, y - r * 0.58f)
                quadraticTo(x - r * 0.42f, y - r * 0.90f, x - r * 0.18f, y - r * 0.60f)
                lineTo(x - r * 0.06f, y - r * 0.34f)
                quadraticTo(x - r * 0.24f, y - r * 0.16f, x - r * 0.04f, y + r * 0.04f)
                lineTo(x + r * 0.08f, y + r * 0.16f)
                quadraticTo(x + r * 0.24f, y + r * 0.30f, x + r * 0.40f, y + r * 0.14f)
                lineTo(x + r * 0.66f, y + r * 0.28f)
                quadraticTo(x + r * 0.92f, y + r * 0.48f, x + r * 0.62f, y + r * 0.74f)
                cubicTo(x + r * 0.12f, y + r * 1.00f, x - r * 0.92f, y - r * 0.04f, x - r * 0.68f, y - r * 0.58f)
                close()
            }
            drawPath(handset, color, style = stroke)
        }

        DoodleMotif.BELL -> {
            val bell = Path().apply {
                moveTo(x - r * 0.74f, y + r * 0.44f)
                lineTo(x - r * 0.58f, y + r * 0.18f)
                lineTo(x - r * 0.58f, y - r * 0.18f)
                cubicTo(x - r * 0.58f, y - r * 0.86f, x + r * 0.58f, y - r * 0.86f, x + r * 0.58f, y - r * 0.18f)
                lineTo(x + r * 0.58f, y + r * 0.18f)
                lineTo(x + r * 0.74f, y + r * 0.44f)
                close()
            }
            drawPath(bell, color, style = stroke)
            drawArc(
                color = color,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(x - r * 0.22f, y + r * 0.34f),
                size = Size(r * 0.44f, r * 0.36f),
                style = stroke
            )
        }

        DoodleMotif.LOCATION_PIN -> {
            val pin = Path().apply {
                moveTo(x, y + r * 0.88f)
                cubicTo(x - r * 0.88f, y + r * 0.12f, x - r * 0.76f, y - r * 0.86f, x, y - r * 0.86f)
                cubicTo(x + r * 0.76f, y - r * 0.86f, x + r * 0.88f, y + r * 0.12f, x, y + r * 0.88f)
                close()
            }
            drawPath(pin, color, style = stroke)
            drawCircle(color, radius = r * 0.24f, center = Offset(x, y - r * 0.22f), style = stroke)
        }

        DoodleMotif.LIGHTNING -> {
            val bolt = Path().apply {
                moveTo(x + r * 0.16f, y - r * 0.90f)
                lineTo(x - r * 0.56f, y + r * 0.08f)
                lineTo(x + r * 0.04f, y + r * 0.08f)
                lineTo(x - r * 0.18f, y + r * 0.90f)
                lineTo(x + r * 0.58f, y - r * 0.14f)
                lineTo(x - r * 0.02f, y - r * 0.14f)
                close()
            }
            drawPath(bolt, color, style = stroke)
        }

        DoodleMotif.CHECK_CIRCLE -> {
            drawCircle(color, radius = r * 0.78f, center = center, style = stroke)
            val check = Path().apply {
                moveTo(x - r * 0.36f, y + r * 0.02f)
                lineTo(x - r * 0.10f, y + r * 0.30f)
                lineTo(x + r * 0.40f, y - r * 0.26f)
            }
            drawPath(check, color, style = stroke)
        }

        DoodleMotif.SPARKLE -> {
            val sparkle = Path().apply {
                moveTo(x, y - r * 0.86f)
                quadraticTo(x + r * 0.12f, y - r * 0.12f, x + r * 0.86f, y)
                quadraticTo(x + r * 0.12f, y + r * 0.12f, x, y + r * 0.86f)
                quadraticTo(x - r * 0.12f, y + r * 0.12f, x - r * 0.86f, y)
                quadraticTo(x - r * 0.12f, y - r * 0.12f, x, y - r * 0.86f)
                close()
            }
            drawPath(sparkle, color, style = stroke)
        }
    }
}
