package dev.japt.framedate.ui.theme

import android.provider.Settings
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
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
 * Checks Android system reduced motion setting (design-system v1.4.1 §6).
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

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
                .padding(bottom = (fontSizeSp * 0.20f).dp)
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
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val dangerColor = japtDangerTextColor()
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = if (isError) dangerColor else JaptTokens.Crimson,
                    fontWeight = FontWeight.SemiBold
                )
            ) {
                append("$prefix // ")
            }
            withStyle(
                SpanStyle(
                    color = if (isError) dangerColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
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
 * Hairline 2dp progress bar (design-system v1.4.1 §2): square StrokeCap.Butt,
 * track in outlineVariant, indicator in primary monochrome.
 */
@Composable
fun JaptHairlineProgress(
    modifier: Modifier = Modifier,
    progress: (() -> Float)? = null
) {
    if (progress != null) {
        LinearProgressIndicator(
            progress = progress,
            modifier = modifier
                .fillMaxWidth()
                .height(2.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    } else {
        LinearProgressIndicator(
            modifier = modifier
                .fillMaxWidth()
                .height(2.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.outlineVariant,
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp
        )
    }
}

/**
 * Flat Swiss Skeleton loader replacing generic CircularProgressIndicator (design-system v1.4.1 §2).
 * Uses mechanical 1400ms alternate pulse, or static Surface 1 + 1dp border under reduced motion.
 */
@Composable
fun JaptGallerySkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 6
) {
    val reducedMotion = rememberReducedMotion()
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val baseColor = if (isDark) JaptTokens.SkeletonBaseDark else JaptTokens.SkeletonBaseLight
    val highlightColor = if (isDark) JaptTokens.SkeletonHighlightDark else JaptTokens.SkeletonHighlightLight

    val blockColor = if (reducedMotion) {
        baseColor
    } else {
        val transition = rememberInfiniteTransition(label = "japt_skeleton")
        val animated by transition.animateColor(
            initialValue = baseColor,
            targetValue = highlightColor,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = JaptTokens.DurationSkeletonMs,
                    easing = JaptTokens.MechanicalEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "japt_skeleton_color"
        )
        animated
    }

    val shape = RoundedCornerShape(JaptTokens.CardRadius)
    val badgeShape = RoundedCornerShape(JaptTokens.BadgeRadius)
    val borderColor = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        JaptPrefixLabel(prefix = "STATE", label = "CARGANDO BIBLIOTECA")
        JaptHairlineProgress()
        Spacer(Modifier.height(4.dp))
        repeat(rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(JaptTokens.BorderWidth, borderColor, shape)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(shape)
                        .background(blockColor)
                        .border(JaptTokens.BorderWidth, borderColor, shape)
                )
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(14.dp)
                            .clip(badgeShape)
                            .background(blockColor)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(10.dp)
                            .clip(badgeShape)
                            .background(blockColor)
                    )
                }
            }
        }
    }
}

/**
 * Official JP Eje Compartido mark (DESIGN.md §5), rendered natively in Canvas so strokes
 * automatically adapt to Dark (#F4F4F5) and Light (#0C0C0E) modes, with optional 3-phase
 * mechanical entrance animation respecting system reduced motion:
 * 01 // SPINE (0-550ms) -> 02 // J+P (520-1100ms) -> 03 // AI CORE (1100-1650ms).
 */
@Composable
fun JaptMarkIcon(
    size: Dp = 28.dp,
    animated: Boolean = false,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val shouldAnimate = animated && !reducedMotion
    val strokeColor = MaterialTheme.colorScheme.onBackground
    val spineProgress = remember(shouldAnimate) { Animatable(if (shouldAnimate) 0f else 1f) }
    val jProgress = remember(shouldAnimate) { Animatable(if (shouldAnimate) 0f else 1f) }
    val pProgress = remember(shouldAnimate) { Animatable(if (shouldAnimate) 0f else 1f) }
    val coreProgress = remember(shouldAnimate) { Animatable(if (shouldAnimate) 0f else 1f) }

    LaunchedEffect(shouldAnimate) {
        if (!shouldAnimate) return@LaunchedEffect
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
