package dev.japt.framedate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.japt.framedate.ui.theme.JaptMarkIcon
import dev.japt.framedate.ui.theme.JaptPrefixLabel
import dev.japt.framedate.ui.theme.JaptTokens
import dev.japt.framedate.ui.theme.JaptWordmark
import dev.japt.framedate.ui.theme.JetBrainsMonoFamily
import dev.japt.framedate.ui.theme.japtGridBorder
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val prefix: String,
    val tag: String,
    val icon: ImageVector,
    val title: String,
    val body: String,
    val highlights: List<String>
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            prefix = "01",
            tag = "BATCH ENGINE",
            icon = Icons.Default.EditCalendar,
            title = "Corrige fechas en lote",
            body = "Arregla fotos y videos que llegan con el año o la hora mal antes de subirlos a Google Photos.",
            highlights = listOf(
                "Desplaza fechas (+1 año, -6 h) conservando el orden",
                "Sincroniza con una foto de tu celular o lee el nombre",
                "Compatible con JPG, PNG, WebP, DNG, HEIC, MP4 y MOV"
            )
        ),
        OnboardingPage(
            prefix = "02",
            tag = "0% LOSS · OFFLINE",
            icon = Icons.Default.VerifiedUser,
            title = "0% pérdida · 100% offline",
            body = "FrameDate solo modifica los metadatos internos sin recomprimir tus fotos ni re-encodar videos.",
            highlights = listOf(
                "Todo se procesa en tu teléfono, sin servidores ni anuncios",
                "Elige entre sobrescribir originales o guardar copias",
                "Incluye Deshacer último lote (Undo) y limpiador de privacidad"
            )
        ),
        OnboardingPage(
            prefix = "03",
            tag = "PERMISOS",
            icon = Icons.Default.FolderOpen,
            title = "Acceso a tus carpetas",
            body = "Concede acceso a tu galería para navegar tus carpetas con rutas reales y editar lotes en un toque.",
            highlights = listOf(
                "Nunca subimos ni compartimos tus archivos",
                "También puedes usar '+ Abrir' para carpetas puntuales",
                "Comparte directo desde Galería o WhatsApp hacia FrameDate"
            )
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pages.lastIndex

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JaptMarkIcon(size = 30.dp, animated = true)
                    JaptWordmark(text = "FRAMEDATE", fontSizeSp = 20f)
                }
                if (!isLastPage) {
                    TextButton(onClick = onFinish) {
                        Text(
                            text = "SALTAR",
                            fontFamily = JetBrainsMonoFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Swiss mechanical progress bars (active bar in surgical crimson)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(3.dp)
                                .width(if (active) 32.dp else 12.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(
                                    if (active) JaptTokens.Crimson
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    shape = RoundedCornerShape(JaptTokens.ControlRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = if (isLastPage) "Empezar" else "Siguiente",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isLastPage) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                JaptPrefixLabel(prefix = "BY JAPT.", label = "JAPT.DEV")
            }
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { pageIdx ->
            OnboardingPageContent(page = pages[pageIdx])
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(JaptTokens.CardRadius),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = japtGridBorder(),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        JaptPrefixLabel(prefix = page.prefix, label = page.tag)

        Spacer(Modifier.height(8.dp))

        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = page.body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        Surface(
            shape = RoundedCornerShape(JaptTokens.CardRadius),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = japtGridBorder(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                page.highlights.forEach { bullet ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(6.dp)
                                .background(JaptTokens.Crimson)
                        )
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
