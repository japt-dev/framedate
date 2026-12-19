# Active Context — FrameDate

## Estado Actual
- **FrameDate `v2.0.0-rc1`** (`dev.japt.framedate`, `versionCode = 9`) con identidad completa **JAPT Swiss Industrial** (`DESIGN.md`), **51/51 unit tests PASS**, lista para generar `.aab` firmado y publicar en Google Play Store.
- **Identidad visual y marca (JAPT Swiss Industrial):**
  - `DESIGN.md` en la raíz con tokens oficiales y `## 7. App Overrides — FrameDate`.
  - Fuentes reales empaquetadas en `app/src/main/res/font/`: `space_grotesk_bold.ttf`, `inter_regular.ttf`, `jetbrains_mono_medium.ttf`.
  - Paleta Carbon Matte (`#0C0C0E`, `#141417`, `#1C1C20`), bordes `1.dp` `#27272A`, CTAs monocromáticos `#F4F4F5`, acento carmesí quirúrgico `#DC2626`, geometría estricta `4.dp` / `2.dp` en las 5 pantallas (Material You opcional vía toggle en Ajustes).
  - `JaptComponents.kt`: `JaptWordmark`, `JaptPrefixLabel` y `JaptMarkIcon` en Compose `Canvas` (auto Dark/Light + animación mecánica en 3 fases).
  - Splash Screen nativo Android 12+ (`androidx.core:core-splashscreen:1.0.1`) sincronizado con el nuevo ícono **FrameDate Viewfinder + Chronometer + Rombo Carmesí** (`ic_splash_japt_dark.xml` / `ic_splash_japt_light.xml`).
  - Ícono adaptativo final integrado (`ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, `ic_launcher_background.xml` con micro-grid suizo `#27272A`).
  - Assets de Play Store guardados y enlazados en `README.md`: `docs/assets/play-store-icon-512.png` (512×512) y `docs/assets/feature-graphic.png` (1024×500).
- **Funciones y mejoras core:** Zona horaria EXIF (`OffsetTimeOriginal`), patrones de renombrado (`FilenameTemplateFormatter`), reporte CSV (`BatchReportFormatter`), Inspector de pantalla completa (`MetadataDetailScreen`), modo 1 archivo en Editor, `GalleryBackPolicy`, chip `Revisar (N)` + guía *"Cómo usar"* en Ajustes, soporte amplio de formatos (`DNG`, `3GP`, `GIF`, `AVIF`, `BMP`, `TIFF`, `MKV`, `WebM`, `AVI`) con aviso preventivo de copias.
- **Repositorio público OSS:** `https://github.com/japt-dev/framedate` (MIT License).
- **Video demo Play Console (fresh install):** `/home/japt/Videos/framedate-play-console-demo.mp4`.

## Siguiente Paso (Publicación en Play Console)
1. Publicar `docs/privacy-policy.md` en `https://japt.dev/framedate/privacy`.
2. Generar `upload-keystore.jks`, crear `keystore.properties` (ignorado en Git) y ejecutar:
   `JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew -I gradle/no-cleanup.init.gradle.kts bundleRelease --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
3. Subir `.aab`, `docs/assets/play-store-icon-512.png`, `docs/assets/feature-graphic.png` y capturas a Google Play Console.
4. (Opcional) Reinstalar el APK debug en el Galaxy S25 Ultra cuando esté reconectado por ADB para ver en vivo el nuevo ícono adaptativo y Splash Screen.
