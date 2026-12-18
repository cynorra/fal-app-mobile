package com.cynora.luna.core.ui.modern

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cynora.luna.core.ui.theme.LunaColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MysticIconType {
    TAROT,
    ORACLE,
    DREAM,
    ZODIAC,
    BIRTH_CHART,
    DAILY_CARD,
    COMPATIBILITY,
    ANGEL_NUMBERS,
    LUCKY,
    AFFIRMATION,
    COFFEE,
    MOON,
    BELL
}

/**
 * Fine-line celestial vector icons drawn on Canvas — replaces stock Android emojis
 * for a cohesive 2027+ luxury astrology aesthetic.
 */
@Composable
fun MysticIcon(
    type: MysticIconType,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LunaColors.Gold
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = (w * 0.075f).coerceAtLeast(1.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val thinStroke = Stroke(width = (w * 0.05f).coerceAtLeast(1.1f), cap = StrokeCap.Round)

        when (type) {
            MysticIconType.TAROT -> {
                // Two fanned minimal cards with a four-point star
                rotate(-10f, pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = tint.copy(alpha = 0.45f),
                        topLeft = Offset(w * 0.16f, h * 0.16f),
                        size = Size(w * 0.46f, h * 0.68f),
                        cornerRadius = CornerRadius(w * 0.08f),
                        style = thinStroke
                    )
                }
                rotate(8f, pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(w * 0.36f, h * 0.14f),
                        size = Size(w * 0.48f, h * 0.72f),
                        cornerRadius = CornerRadius(w * 0.08f),
                        style = stroke
                    )
                    drawFourPointStar(Offset(w * 0.60f, h * 0.50f), w * 0.11f, tint)
                }
            }

            MysticIconType.ORACLE -> {
                // Crystal orb on a delicate crescent stand
                drawCircle(color = tint, radius = w * 0.30f, center = Offset(cx, h * 0.44f), style = stroke)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(tint.copy(alpha = 0.4f), Color.Transparent),
                        center = Offset(cx - w * 0.08f, h * 0.36f),
                        radius = w * 0.24f
                    ),
                    radius = w * 0.26f,
                    center = Offset(cx, h * 0.44f)
                )
                drawFourPointStar(Offset(cx, h * 0.44f), w * 0.10f, Color.White.copy(alpha = 0.9f))
                drawLine(tint, Offset(w * 0.28f, h * 0.84f), Offset(w * 0.72f, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawArc(
                    color = tint,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.50f),
                    size = Size(w * 0.52f, h * 0.34f),
                    style = thinStroke
                )
            }

            MysticIconType.DREAM -> {
                // Crescent moon with drifting stars
                val moonPath = Path().apply {
                    addArc(Rect(w * 0.18f, h * 0.16f, w * 0.82f, h * 0.84f), 40f, 260f)
                }
                drawPath(moonPath, color = tint, style = stroke)
                drawFourPointStar(Offset(w * 0.68f, h * 0.30f), w * 0.11f, tint)
                drawCircle(tint.copy(alpha = 0.75f), radius = w * 0.04f, center = Offset(w * 0.78f, h * 0.52f))
                drawCircle(tint.copy(alpha = 0.55f), radius = w * 0.03f, center = Offset(w * 0.56f, h * 0.48f))
            }

            MysticIconType.ZODIAC -> {
                // Constellation triangle + orbit ring
                drawCircle(tint.copy(alpha = 0.35f), radius = w * 0.38f, center = Offset(cx, cy), style = thinStroke)
                val p1 = Offset(cx, h * 0.18f)
                val p2 = Offset(w * 0.78f, h * 0.68f)
                val p3 = Offset(w * 0.22f, h * 0.68f)
                drawLine(tint, p1, p2, strokeWidth = stroke.width)
                drawLine(tint, p2, p3, strokeWidth = stroke.width)
                drawLine(tint, p3, p1, strokeWidth = stroke.width)
                listOf(p1, p2, p3).forEach { drawCircle(Color.White, radius = w * 0.055f, center = it) }
            }

            MysticIconType.BIRTH_CHART -> {
                // Mini natal wheel with crosshairs
                drawCircle(tint, radius = w * 0.38f, center = Offset(cx, cy), style = stroke)
                drawCircle(tint.copy(alpha = 0.5f), radius = w * 0.19f, center = Offset(cx, cy), style = thinStroke)
                for (i in 0 until 6) {
                    val a = i * (PI / 3.0)
                    val x1 = cx + (w * 0.19f * cos(a)).toFloat()
                    val y1 = cy + (w * 0.19f * sin(a)).toFloat()
                    val x2 = cx + (w * 0.38f * cos(a)).toFloat()
                    val y2 = cy + (w * 0.38f * sin(a)).toFloat()
                    drawLine(tint.copy(alpha = 0.6f), Offset(x1, y1), Offset(x2, y2), strokeWidth = thinStroke.width)
                }
                drawCircle(tint, radius = w * 0.06f, center = Offset(cx, cy))
            }

            MysticIconType.DAILY_CARD -> {
                // Single radiant tarot card with halo
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.24f, h * 0.12f),
                    size = Size(w * 0.52f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.10f),
                    style = stroke
                )
                drawFourPointStar(Offset(cx, cy), w * 0.16f, tint)
            }

            MysticIconType.COMPATIBILITY -> {
                // Two interlocking celestial rings
                drawCircle(tint, radius = w * 0.24f, center = Offset(w * 0.38f, cy), style = stroke)
                drawCircle(LunaColors.RoseAccent, radius = w * 0.24f, center = Offset(w * 0.62f, cy), style = stroke)
                drawFourPointStar(Offset(cx, cy), w * 0.08f, Color.White)
            }

            MysticIconType.ANGEL_NUMBERS -> {
                // Sacred triple pillars / alignment rays
                drawLine(tint, Offset(w * 0.28f, h * 0.26f), Offset(w * 0.28f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(cx, h * 0.16f), Offset(cx, h * 0.84f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.72f, h * 0.26f), Offset(w * 0.72f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawCircle(Color.White, radius = w * 0.045f, center = Offset(cx, h * 0.12f))
            }

            MysticIconType.LUCKY -> {
                // Radiant eight-point compass star
                drawFourPointStar(Offset(cx, cy), w * 0.36f, tint)
                rotate(45f, pivot = Offset(cx, cy)) {
                    drawFourPointStar(Offset(cx, cy), w * 0.22f, tint.copy(alpha = 0.65f))
                }
            }

            MysticIconType.AFFIRMATION -> {
                // Glowing lotus / aura wave
                drawArc(tint, 200f, 140f, false, Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.56f), style = stroke)
                drawArc(tint.copy(alpha = 0.55f), 210f, 120f, false, Offset(w * 0.26f, h * 0.42f), Size(w * 0.48f, h * 0.36f), style = thinStroke)
                drawFourPointStar(Offset(cx, h * 0.28f), w * 0.11f, tint)
            }

            MysticIconType.COFFEE -> {
                // Minimalist mystic cup with rising steam
                drawArc(tint, 0f, 180f, false, Offset(w * 0.20f, h * 0.34f), Size(w * 0.50f, h * 0.44f), style = stroke)
                drawLine(tint, Offset(w * 0.20f, h * 0.56f), Offset(w * 0.70f, h * 0.56f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawArc(tint, -80f, 180f, false, Offset(w * 0.62f, h * 0.44f), Size(w * 0.22f, h * 0.22f), style = thinStroke)
                drawLine(tint.copy(alpha = 0.7f), Offset(w * 0.36f, h * 0.22f), Offset(w * 0.36f, h * 0.38f), strokeWidth = thinStroke.width, cap = StrokeCap.Round)
                drawLine(tint.copy(alpha = 0.7f), Offset(w * 0.52f, h * 0.16f), Offset(w * 0.52f, h * 0.36f), strokeWidth = thinStroke.width, cap = StrokeCap.Round)
            }

            MysticIconType.MOON -> {
                drawCircle(tint.copy(alpha = 0.2f), radius = w * 0.36f, center = Offset(cx, cy))
                drawCircle(tint, radius = w * 0.32f, center = Offset(cx, cy), style = stroke)
                drawArc(
                    color = tint,
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.32f, cy - w * 0.32f),
                    size = Size(w * 0.64f, w * 0.64f)
                )
            }

            MysticIconType.BELL -> {
                drawArc(tint, 180f, 180f, false, Offset(w * 0.24f, h * 0.18f), Size(w * 0.52f, h * 0.52f), style = stroke)
                drawLine(tint, Offset(w * 0.24f, h * 0.44f), Offset(w * 0.18f, h * 0.72f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.76f, h * 0.44f), Offset(w * 0.82f, h * 0.72f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(tint, Offset(w * 0.18f, h * 0.72f), Offset(w * 0.82f, h * 0.72f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawCircle(tint, radius = w * 0.06f, center = Offset(cx, h * 0.84f))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticBezierTo(center.x, center.y, center.x + radius, center.y)
        quadraticBezierTo(center.x, center.y, center.x, center.y + radius)
        quadraticBezierTo(center.x, center.y, center.x - radius, center.y)
        quadraticBezierTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}

/**
 * Animated luminous moon phase visual with subtle breathing halo and orbital ring.
 */
@Composable
fun CelestialMoonPhase(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    illumination: Float = 0.72f
) {
    val transition = rememberInfiniteTransition(label = "moonPhase")
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(28000, easing = LinearEasing)),
        label = "moonOrbit"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Reverse),
        label = "moonGlow"
    )

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.30f

        // Outer soft lunar halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LunaColors.Gold.copy(alpha = 0.28f * glowPulse),
                    LunaColors.MysticPurple.copy(alpha = 0.14f * glowPulse),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = this.size.minDimension * 0.50f
            ),
            radius = this.size.minDimension * 0.50f,
            center = Offset(cx, cy)
        )

        // Delicate orbital ring with tiny satellite star
        drawCircle(
            color = LunaColors.Gold.copy(alpha = 0.22f),
            radius = r * 1.38f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        val rad = orbitAngle * (PI / 180.0)
        val satX = cx + (r * 1.38f * cos(rad)).toFloat()
        val satY = cy + (r * 1.38f * sin(rad)).toFloat()
        drawCircle(LunaColors.GoldLight, radius = 2.4.dp.toPx(), center = Offset(satX, satY))

        // Luminous moon body
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF8E1), LunaColors.Gold, Color(0xFF8D6E3F)),
                center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                radius = r * 1.4f
            ),
            radius = r,
            center = Offset(cx, cy)
        )

        // Shadow mask representing current phase
        val shadowOffset = r * (0.25f + illumination * 1.15f)
        drawCircle(
            color = Color(0xFF0E0C1D).copy(alpha = 0.82f),
            radius = r * 0.92f,
            center = Offset(cx + shadowOffset, cy - r * 0.08f)
        )

        // Crisp rim highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 0.8.dp.toPx())
        )
    }
}

/**
 * Interactive-look Natal Chart Zodiac Wheel drawn on Canvas with 12 houses,
 * aspect geometry, and highlighted Sun / Moon / Rising markers.
 */
@Composable
fun NatalChartWheel(
    sunSignIndex: Int,
    moonSignIndex: Int,
    risingSignIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp
) {
    val transition = rememberInfiniteTransition(label = "natalWheel")
    val slowSpin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(90000, easing = LinearEasing)),
        label = "wheelSpin"
    )

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.46f
        val midR = outerR * 0.78f
        val innerR = outerR * 0.50f

        // Subtle cosmic aura behind the wheel
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LunaColors.MysticPurple.copy(alpha = 0.18f),
                    LunaColors.Gold.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = outerR * 1.08f
            ),
            radius = outerR * 1.08f,
            center = Offset(cx, cy)
        )

        // Concentric rings
        drawCircle(LunaColors.Gold.copy(alpha = 0.55f), outerR, Offset(cx, cy), style = Stroke(1.3.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.22f), midR, Offset(cx, cy), style = Stroke(0.9.dp.toPx()))
        drawCircle(LunaColors.MysticPurple.copy(alpha = 0.35f), innerR, Offset(cx, cy), style = Stroke(0.9.dp.toPx()))

        // 12 zodiac house spokes
        for (i in 0 until 12) {
            val angleRad = (i * 30.0 - 90.0) * PI / 180.0
            val sx = cx + (innerR * cos(angleRad)).toFloat()
            val sy = cy + (innerR * sin(angleRad)).toFloat()
            val ex = cx + (outerR * cos(angleRad)).toFloat()
            val ey = cy + (outerR * sin(angleRad)).toFloat()
            drawLine(
                color = Color.White.copy(alpha = if (i % 3 == 0) 0.30f else 0.12f),
                start = Offset(sx, sy),
                end = Offset(ex, ey),
                strokeWidth = if (i % 3 == 0) 1.2.dp.toPx() else 0.7.dp.toPx()
            )
        }

        fun signOffset(index: Int, radius: Float): Offset {
            val deg = (index % 12) * 30.0 + 15.0 - 90.0
            val rad = deg * PI / 180.0
            return Offset(cx + (radius * cos(rad)).toFloat(), cy + (radius * sin(rad)).toFloat())
        }

        val sunPt = signOffset(sunSignIndex, innerR)
        val moonPt = signOffset(moonSignIndex, innerR)
        val risingPt = signOffset(risingSignIndex, innerR)

        // Aspect geometry lines connecting Big 3
        drawLine(LunaColors.Gold.copy(alpha = 0.65f), sunPt, moonPt, strokeWidth = 1.4.dp.toPx())
        drawLine(LunaColors.MysticPurple.copy(alpha = 0.65f), moonPt, risingPt, strokeWidth = 1.4.dp.toPx())
        drawLine(LunaColors.Moonlight.copy(alpha = 0.55f), risingPt, sunPt, strokeWidth = 1.2.dp.toPx())

        // Rotating subtle star marker in center
        rotate(slowSpin, pivot = Offset(cx, cy)) {
            drawFourPointStar(Offset(cx, cy), innerR * 0.24f, LunaColors.Gold.copy(alpha = 0.75f))
        }

        // Highlighted Big 3 planetary nodes on the wheel
        val sunMarker = signOffset(sunSignIndex, (midR + outerR) / 2f)
        val moonMarker = signOffset(moonSignIndex, (midR + outerR) / 2f)
        val risingMarker = signOffset(risingSignIndex, (midR + outerR) / 2f)

        drawCircle(LunaColors.Gold.copy(alpha = 0.28f), 10.dp.toPx(), sunMarker)
        drawCircle(LunaColors.Gold, 5.dp.toPx(), sunMarker)

        drawCircle(LunaColors.Moonlight.copy(alpha = 0.25f), 9.dp.toPx(), moonMarker)
        drawCircle(LunaColors.Moonlight, 4.5.dp.toPx(), moonMarker)

        drawCircle(LunaColors.MysticPurple.copy(alpha = 0.28f), 9.dp.toPx(), risingMarker)
        drawCircle(LunaColors.MysticPurple, 4.5.dp.toPx(), risingMarker)
    }
}

/**
 * Interactive 7-card fanned tarot deck. Tapping any card lifts it out of the fan
 * and invokes [onCardPicked] with the chosen card index.
 */
@Composable
fun TarotFanDeck(
    onCardPicked: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var selectedIdx by remember { mutableIntStateOf(-1) }
    val cardCount = 7
    val centerIdx = (cardCount - 1) / 2f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        for (i in 0 until cardCount) {
            val delta = i - centerIdx
            val isPicked = selectedIdx == i
            val lift by animateDpAsState(
                targetValue = if (isPicked) (-26).dp else (kotlin.math.abs(delta) * 5).dp,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "cardLift_$i"
            )
            val rot by animateFloatAsState(
                targetValue = if (isPicked) 0f else delta * 9.5f,
                animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
                label = "cardRot_$i"
            )
            val xShift = (delta * 30).dp

            Box(
                modifier = Modifier
                    .offset(x = xShift, y = lift)
                    .width(74.dp)
                    .height(122.dp)
                    .graphicsLayer {
                        rotationZ = rot
                        shadowElevation = if (isPicked) 18f else 6f
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF231942), Color(0xFF0E0A1F))
                        )
                    )
                    .border(
                        width = if (isPicked) 1.6.dp else 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                LunaColors.Gold.copy(alpha = if (isPicked) 0.95f else 0.55f),
                                LunaColors.MysticPurple.copy(alpha = 0.45f),
                                LunaColors.Gold.copy(alpha = 0.35f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = enabled) {
                        selectedIdx = i
                        onCardPicked(i)
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pad = 6.dp.toPx()
                    drawRoundRect(
                        color = LunaColors.Gold.copy(alpha = 0.25f),
                        topLeft = Offset(pad, pad),
                        size = Size(size.width - pad * 2, size.height - pad * 2),
                        cornerRadius = CornerRadius(7.dp.toPx()),
                        style = Stroke(0.8.dp.toPx())
                    )
                    drawFourPointStar(Offset(size.width / 2f, size.height / 2f), 11.dp.toPx(), LunaColors.Gold.copy(alpha = 0.75f))
                }
            }
        }
    }
}

/**
 * Metallic holographic gold/violet shimmer sweep overlay for revealed 3D tarot & daily cards.
 */
@Composable
fun FoilCardOverlay(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "foilShimmer")
    val shift by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing)),
        label = "foilShift"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val startX = size.width * shift
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    LunaColors.Gold.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.18f),
                    LunaColors.MysticPurple.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                start = Offset(startX, 0f),
                end = Offset(startX + size.width * 0.45f, size.height)
            )
        )
    }
}

