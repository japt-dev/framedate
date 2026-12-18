# Progress — MetaShift

## v1.0.0 (Etiquetado y verificado en S25 Ultra)
- [x] Motores EXIF + MP4 ISO BMFF + MediaStore/SAF + tests unitarios + E2E binario en dispositivo físico (`v1.0.0`).

## v1.3.0 (Etiquetado y verificado en S25 Ultra)
- [x] Fusión **Material You (Dynamic Color) + One UI** (AMOLED `#000000`, `LargeTopAppBar`, contenedores agrupados `26.dp`, Floating Pill Dock).
- [x] Pantalla de **Ajustes** persistente (`SettingsRepository` + `SettingsScreen`) con personalización inspirada en apps de escritorio.

## v1.3.1 (Etiquetado tras auditoría visual completa en S25 Ultra)
- [x] Auditoría visual de las 7 pantallas reales con `adb screencap`.
- [x] Fix de desborde en `SegmentedButton` (`Orden de carpetas`, `Tema`, `Vista`, `Fecha y hora`, `GPS`), contraste de `DESPUÉS` en el Hero Preview y rango multi-año sin truncamiento.
- [x] Re-verificación visual en S25 Ultra (497 ms cold start, 0 errores en `logcat`, 0 warnings de build).
- [x] Commit en `main` y tag SemVer `v1.3.1`.
