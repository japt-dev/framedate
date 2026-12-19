package dev.japt.framedate.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.japt.framedate.R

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
 * Official JP Eje Compartido mark (ic_japt_mark).
 */
@Composable
fun JaptMarkIcon(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.ic_japt_mark),
        contentDescription = "JAPT.",
        modifier = modifier.size(size)
    )
}
