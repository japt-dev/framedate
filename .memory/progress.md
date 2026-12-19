# Progress — FrameDate

## v1.0.0 – v1.7.0 (Completados y etiquetados)
- [x] Motores EXIF + MP4 ISO BMFF, Material You + One UI AMOLED, Ajustes persistentes, FilenameDateParser, Share intents, Privacidad, Undo, Presets, Reference Photo Sync, Inspector + Artist/Copyright, GPS Geocoder, Health Analyzer (`Revisar`), SAF recursivo, README con 6 capturas reales.

## v2.0.0-rc1 — Play Store Readiness (Etiquetado)
- [x] Migración completa de package y `applicationId` a **`dev.japt.framedate`**.
- [x] R8 + `isShrinkResources = true` + ProGuard + firma externa (`keystore.properties.example`) + `bundleRelease` (**4.4 MB `.aab`**) + `lintVitalRelease` PASS.
- [x] Manifest limpio, soporte Android 14+ acceso parcial, chequeo de espacio en caché, icono `<monochrome>`, `strings.xml` (EN/ES), sección *Acerca de* y `docs/privacy-policy.md`.
- [x] Verificado en Galaxy S25 Ultra (`0 errores` en `logcat`, 25/25 unit tests PASS) y etiquetado como **`v2.0.0-rc1`**.

## Post-rc1 — Enriquecimiento + Identidad JAPT Swiss Industrial
- [x] EXIF Timezone (`OffsetTimeOriginal`), plantillas de renombrado, reporte CSV, Inspector completo (`MetadataDetailScreen`), `GalleryBackPolicy`, chip `Revisar (N)` autoexplicativo + guía en Ajustes y soporte amplio de formatos (51/51 unit tests PASS).
- [x] Rediseño completo **JAPT Swiss Industrial** (`DESIGN.md`, fuentes Space Grotesk / Inter / JetBrains Mono, paleta Carbon Matte `#0C0C0E` + `#DC2626`, geometría `4.dp`/`2.dp`, `JaptMarkIcon` animado en Canvas, `by JAPT. · japt.dev`).
- [x] Splash Screen nativo Android 12+ (`core-splashscreen:1.0.1`) + ícono adaptativo final (**FrameDate Viewfinder + Chronometer + Rombo Carmesí**) + `<monochrome>` + micro-grid background.
- [x] Assets de Play Store integrados (`docs/assets/play-store-icon-512.png`, `docs/assets/feature-graphic.png`) y `README.md` actualizado.
