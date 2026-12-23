# Progress — FrameDate

## v1.0.0 – v1.7.0 (Completados y etiquetados)
- [x] Motores EXIF + MP4 ISO BMFF, Material You + One UI AMOLED, Ajustes persistentes, FilenameDateParser, Share intents, Privacidad, Undo, Presets, Reference Photo Sync, Inspector + Artist/Copyright, GPS Geocoder, Health Analyzer (`Revisar`), SAF recursivo, README con 6 capturas reales.

## v2.0.0-rc1 — Play Store Readiness (Etiquetado)
- [x] Migración completa de package y `applicationId` a **`dev.japt.framedate`**.
- [x] R8 + `isShrinkResources = true` + ProGuard + firma externa (`keystore.properties.example`) + `bundleRelease` (**4.4 MB `.aab`**) + `lintVitalRelease` PASS.
- [x] Manifest limpio, soporte Android 14+ acceso parcial, chequeo de espacio en caché, icono `<monochrome>`, `strings.xml` (EN/ES), sección *Acerca de* y `docs/privacy-policy.md`.
- [x] Verificado en Galaxy S25 Ultra (`0 errores` en `logcat`, 25/25 unit tests PASS) y etiquetado como **`v2.0.0-rc1`**.

## v2.0.0 — Producción & Play Store Release (Etiquetado)
- [x] EXIF Timezone (`OffsetTimeOriginal`), plantillas de renombrado, reporte CSV, Inspector completo (`MetadataDetailScreen`), `GalleryBackPolicy`, chip `Revisar (N)` autoexplicativo + guía en Ajustes y soporte amplio de formatos (51/51 unit tests PASS).
- [x] Rediseño completo **JAPT Swiss Industrial (`design-system v1.4.1`)**: fuentes Space Grotesk / Inter / JetBrains Mono (`tnum`), Carbon Matte `#0C0C0E` + `#DC2626`, tokens WCAG AA/1.4.11, Skeleton/Hairline progress, Error Boundary, Reduced Motion y `dynamicColor = false`.
- [x] Splash Screen nativo Android 12+ (`core-splashscreen:1.0.1`) + ícono adaptativo final (**FrameDate Viewfinder + Chronometer + Rombo Carmesí**) + `<monochrome>` + Play Store 512px & Feature Graphic.
- [x] GitHub Page (`https://japt-dev.github.io/framedate/`) + Privacy Policy (`privacy.html`) + 5 capturas limpias del Galaxy S25 Ultra.
- [x] Auditoría `$android-dev`: `FrameDateApplication` (`ImageLoaderFactory` singleton), `allowBackup="false"`, filtro `content://`, concurrencia estructurada, `Geocoder` API 33+, 0 `!!`, `@Immutable`, refactor modular de `GalleryScreen` y `BatchEditorScreen`.
- [x] Pipelines CI/CD (`.github/workflows/ci.yml`, `release.yml`) + suite E2E instrumentada (`9/9 PASS` en Galaxy S25 Ultra Android 17) + `bundleRelease` + `lintVitalRelease` PASS.
