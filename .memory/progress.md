# Progress — MetaShift

## v1.0.0 (Etiquetado y verificado en S25 Ultra)
- [x] Motores EXIF + MP4 ISO BMFF + MediaStore/SAF + tests unitarios + E2E binario en dispositivo físico (`v1.0.0`).

## v1.3.0 (Etiquetado y verificado en S25 Ultra)
- [x] Fusión **Material You (Dynamic Color) + One UI** (AMOLED `#000000`, `LargeTopAppBar`, contenedores agrupados `26.dp`, Floating Pill Dock).
- [x] Corrección de textos en pantalla real (`+ Abrir` en 1 línea, rangos de fecha compactos, singular `"1 archivo"`).
- [x] Pantalla de **Ajustes** persistente (`SettingsRepository` + `SettingsScreen`) con personalización inspirada en apps de escritorio (Lightroom, ExifToolGUI, DigiKam, Photo Mechanic).
- [x] Build APK debug (`app/build/outputs/apk/debug/app-debug.apk`) con 0 warnings y `testDebugUnitTest` PASS.
- [x] Instalación y prueba automatizada en Galaxy S25 Ultra (`100.123.139.74:35645`): PASS (489 ms cold start, 0 errores en `logcat`).
- [x] Commit en `main` y tag SemVer `v1.3.0`.
