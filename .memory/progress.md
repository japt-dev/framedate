# Progress — FrameDate

## v1.0.0 – v1.7.0 (Completados y etiquetados)
- [x] Motores EXIF + MP4 ISO BMFF, Material You + One UI AMOLED, Ajustes persistentes, FilenameDateParser, Share intents, Privacidad, Undo, Presets, Reference Photo Sync, Inspector + Artist/Copyright, GPS Geocoder, Health Analyzer (`Revisar`), SAF recursivo, README con 6 capturas reales.

## v2.0.0-rc1 — Play Store Readiness (Etiquetado)
- [x] Migración completa de package y `applicationId` a **`dev.japt.framedate`**.
- [x] R8 + `isShrinkResources = true` + ProGuard + firma externa (`keystore.properties.example`) + `bundleRelease` (**4.4 MB `.aab`**) + `lintVitalRelease` PASS.
- [x] Manifest limpio, soporte Android 14+ acceso parcial, chequeo de espacio en caché, icono `<monochrome>`, `strings.xml` (EN/ES), sección *Acerca de* y `docs/privacy-policy.md`.
- [x] Verificado en Galaxy S25 Ultra (`0 errores` en `logcat`, 25/25 unit tests PASS) y etiquetado como **`v2.0.0-rc1`**.
