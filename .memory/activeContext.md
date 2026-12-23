# Active Context — FrameDate

## Estado Actual
- **FrameDate `v2.0.0`** (`dev.japt.framedate`, `versionCode = 10`) con identidad completa **JAPT Swiss Industrial (`design-system v1.4.1`)**, **51/51 unit tests PASS**, **9/9 E2E instrumentadas PASS en Galaxy S25 Ultra (Android 17)**, **0 errores en `lintDebug`/`lintVitalRelease`**, lista para subir `.aab` firmado a Google Play Store.
- **Identidad visual y marca (JAPT Swiss Industrial — sincronizado a `japt-dev/design-system v1.4.1`):**
  - `DESIGN.md` en la raíz sincronizado con `design-system v1.4.1` y overrides de FrameDate.
  - Recursos XML espejados en `app/src/main/res/values/japt_colors.xml` y `values-night/japt_colors.xml`.
  - Tokens WCAG 2.1 AA + 1.4.11 (`DangerTextDark = #EF4444`, `DangerTextLight = #B91C1C`, `TextOnDanger = #FFFFFF`, `ControlBorder = #71717A`, `BgLightSurface2 = #E4E4E7`, `tnum` en `JetBrains Mono`), `dynamicColor = false` fijo (toggle de Material You retirado de Ajustes).
  - Estados de sistema `v1.4.1`: `JaptGallerySkeleton()` reemplaza `CircularProgressIndicator`, `JaptHairlineProgress()` (`2.dp`, `StrokeCap.Butt`), Error Boundary con borde `1.dp solid #DC2626` en `ResultsScreen`, y soporte `ANIMATOR_DURATION_SCALE == 0f` (Reduced Motion) en `JaptMarkIcon` y Skeleton.
  - Proyecto registrado en T3 Code como **FrameDate** (`mcp:27a722bb-f76b-44a9-97c8-5aed29c612f4`) con `framedate-viewfinder.svg` y scripts de test/build.
  - Fuentes reales empaquetadas en `app/src/main/res/font/`: `space_grotesk_bold.ttf`, `inter_regular.ttf`, `jetbrains_mono_medium.ttf`.
  - Paleta Carbon Matte (`#0C0C0E`, `#141417`, `#1C1C20`), bordes `1.dp` `#27272A`, CTAs monocromáticos `#F4F4F5`, acento carmesí quirúrgico `#DC2626`, geometría estricta `4.dp` / `2.dp` en las 5 pantallas (Material You opcional vía toggle en Ajustes).
  - `JaptComponents.kt`: `JaptWordmark`, `JaptPrefixLabel` y `JaptMarkIcon` en Compose `Canvas` (auto Dark/Light + animación mecánica en 3 fases).
  - Splash Screen nativo Android 12+ (`androidx.core:core-splashscreen:1.0.1`) sincronizado con el nuevo ícono **FrameDate Viewfinder + Chronometer + Rombo Carmesí** (`ic_splash_japt_dark.xml` / `ic_splash_japt_light.xml`).
  - Ícono adaptativo final integrado (`ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, `ic_launcher_background.xml` con micro-grid suizo `#27272A`).
  - Assets de Play Store guardados y enlazados en `README.md`: `docs/assets/play-store-icon-512.png` (512×512) y `docs/assets/feature-graphic.png` (1024×500).
- **Funciones y mejoras core:** Zona horaria EXIF (`OffsetTimeOriginal`), patrones de renombrado (`FilenameTemplateFormatter`), reporte CSV (`BatchReportFormatter`), Inspector de pantalla completa (`MetadataDetailScreen`), modo 1 archivo en Editor, `GalleryBackPolicy`, chip `Revisar (N)` + guía *"Cómo usar"* en Ajustes, soporte amplio de formatos (`DNG`, `3GP`, `GIF`, `AVIF`, `BMP`, `TIFF`, `MKV`, `WebM`, `AVI`) con aviso preventivo de copias.
- **Repositorio público OSS & GitHub Page:** `https://github.com/japt-dev/framedate` (MIT License) · `https://japt-dev.github.io/framedate/` · Privacy Policy `https://japt-dev.github.io/framedate/privacy.html`.
- **Auditoría de producción (`$android-dev`) y CI/CD:**
  - `FrameDateApplication` (`ImageLoaderFactory` singleton compartido con `VideoFrameDecoder`, memory cache 20% y disk cache 64 MB).
  - `AndroidManifest.xml` endurecido (`allowBackup="false"`), filtro `content://` en `ACTION_SEND` / `ACTION_SEND_MULTIPLE`.
  - Concurrencia estructurada en `FrameDateViewModel` y `MediaRepository` (`CancellationException` re-lanzada, cancelación de `refreshJob` / `enrichJob` / `inspectorJob`), `Geocoder` API 33+ con `GeocodeListener`.
  - 0 `!!` en código de producción, `@Immutable` en modelos/estado UI, `androidx-core-splashscreen` en `libs.versions.toml`, `lintDebug` 0 errores.
  - Workflows de GitHub Actions: `.github/workflows/ci.yml` (`testDebugUnitTest`, `lintDebug`, `assembleDebug`, `assembleDebugAndroidTest`) y `.github/workflows/release.yml` (`bundleRelease` / `assembleRelease` firmado vía secrets en tags `v*.*.*`).
  - Suite E2E instrumentada (`app/src/androidTest/`): 9/9 pruebas PASS en Galaxy S25 Ultra (Android 17) — 7 journeys Compose UI (`FrameDateUiE2ETest`) + 2 round-trips reales EXIF/MP4 (`MetadataEngineOnDeviceE2ETest`), usando `espresso-core:3.7.0` + `androidx.test.ext:junit:1.3.0`.
- **Video demo Play Console (fresh install):** `/home/japt/Videos/framedate-play-console-demo.mp4`.

## Siguiente Paso (Publicación en Play Console)
1. Publicar `docs/privacy-policy.md` en `https://japt.dev/framedate/privacy`.
2. Generar `upload-keystore.jks`, crear `keystore.properties` (ignorado en Git) y ejecutar:
   `JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew -I gradle/no-cleanup.init.gradle.kts bundleRelease --no-daemon -Dkotlin.compiler.execution.strategy=in-process`
3. Subir `.aab`, `docs/assets/play-store-icon-512.png`, `docs/assets/feature-graphic.png` y capturas a Google Play Console.
4. (Opcional) Reinstalar el APK debug en el Galaxy S25 Ultra cuando esté reconectado por ADB para ver en vivo el nuevo ícono adaptativo y Splash Screen.
