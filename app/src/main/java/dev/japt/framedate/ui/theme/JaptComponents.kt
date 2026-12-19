package dev.japt.framedate.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Wordmark "FRAMEDATE." (or "JAPT.") in Space Grotesk Bold with surgical #DC2626 square period.
 */
@Composable
fun JaptWordmark(
    text: String,
    modifier: Modifier = Modifier,
    fontSizeSp: Float = 26f
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = text,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp.sp,
            letterSpacing = (-0.5).sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Box(
            modifier = Modifier
                .size((fontSizeSp * 0.22f).dp)
                .background(JaptTokens.Crimson)
        )
    }
}

/**
 * Technical prefix like "01 // FECHA Y HORA" in JetBrains Mono with surgical crimson "//".
 */
@Composable
fun JaptPrefixLabel(
    prefix: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = JaptTokens.Crimson, fontWeight = FontWeight.SemiBold)) {
                append("$prefix // ")
            }
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                append(label.uppercase())
            }
        },
        fontFamily = JetBrainsMonoFamily,
        fontSize = 11.sp,
        letterSpacing = 0.8.sp,
        modifier = modifier
    )
}

/**
 * Official JP Eje Compartido mark (DESIGN.md §4), rendered natively in Canvas so strokes
 * automatically adapt to Dark (#F4F4F5) and Light (#0C0C0E) modes, with optional 3-phase
 * mechanical entrance animation:
 * 01 // SPINE (0-550ms) -> 02 // J+P (520-1100ms) -> 03 // AI CORE (1100-1650ms).
 */
@Composable
fun JaptMarkIcon(
    size: Dp = 28.dp,
    animated: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strokeColor = MaterialTheme.colorScheme.onBackground
    val spineProgress = remember(animated) { Animatable(if (animated) 0f else 1f) }
    val jProgress = remember(animated) { Animatable(if (animated) 0f else 1f) }
    val pProgress = remember(animated) { Animatable(if (animated) 0f else 1f) }
    val coreProgress = remember(animated) { Animatable(if (animated) 0f else 1f) }

    LaunchedEffect(animated) {
        if (!animated) return@LaunchedEffect
        val easing = JaptTokens.MechanicalEasing
        launch {
            spineProgress.animateTo(1f, animationSpec = tween(550, easing = easing))
        }
        launch {
            delay(520)
            jProgress.animateTo(1f, animationSpec = tween(550, easing = easing))
        }
        launch {
            delay(520)
            pProgress.animateTo(1f, animationSpec = tween(580, easing = easing))
        }
        launch {
            delay(1100)
            coreProgress.animateTo(1f, animationSpec = tween(550, easing = easing))
        }
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "JAPT." }
    ) {
        val sx = this.size.width / 100f
        val sy = this.size.height / 100f
        val strokeStyle = Stroke(
            width = 9f * sx,
            cap = StrokeCap.Butt,
            join = StrokeJoin.Miter
        )

        fun drawPartialPath(fullPath: Path, progress: Float) {
            if (progress <= 0f) return
            if (progress >= 0.999f) {
                drawPath(path = fullPath, color = strokeColor, style = strokeStyle)
                return
            }
            val measure = PathMeasure()
            measure.setPath(fullPath, false)
            val segment = Path()
            measure.getSegment(0f, measure.length * progress, segment, true)
            drawPath(path = segment, color = strokeColor, style = strokeStyle)
        }

        val spinePath = Path().apply {
            moveTo(50f * sx, 18f * sy)
            lineTo(50f * sx, 82f * sy)
        }
        val jPath = Path().apply {
            moveTo(50f * sx, 82f * sy)
            lineTo(24f * sx, 82f * sy)
            lineTo(24f * sx, 64f * sy)
        }
        val pPath = Path().apply {
            moveTo(50f * sx, 18f * sy)
            lineTo(76f * sx, 18f * sy)
            lineTo(76f * sx, 52f * sy)
            lineTo(50f * sx, 52f * sy)
        }

        drawPartialPath(spinePath, spineProgress.value)
        drawPartialPath(jPath, jProgress.value)
        drawPartialPath(pPath, pProgress.value)

        val coreP = coreProgress.value
        if (coreP > 0f) {
            val coreScale = 0.45f + 0.55f * coreP
            val corePath = Path().apply {
                moveTo(50f * sx, 43.58f * sy)
                lineTo(58.42f * sx, 52f * sy)
                lineTo(50f * sx, 60.42f * sy)
                lineTo(41.58f * sx, 52f * sy)
                close()
            }
            scale(scale = coreScale, pivot = Offset(50f * sx, 52f * sy)) {
                drawPath(
                    path = corePath,
                    color = JaptTokens.Crimson.copy(alpha = coreP.coerceIn(0f, 1f))
                )
            }
        }
    }
}
