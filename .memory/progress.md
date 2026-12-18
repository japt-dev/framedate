# Progress — MetaShift

## v1.0.0 — Base (Etiquetado)
- [x] Motores EXIF + MP4 ISO BMFF + MediaStore/SAF + tests unitarios + E2E binario en S25 Ultra.

## v1.3.0 / v1.3.1 — Material You + One UI + Ajustes (Etiquetado)
- [x] Fusión Material You + One UI AMOLED, pantalla de Ajustes persistente, auditoría visual completa de las 7 pantallas.

## v1.4.0 — Flujo rápido + Privacidad (Etiquetado)
- [x] `FilenameDateParser`, `ACTION_SEND`/`ACTION_SEND_MULTIPLE`, limpiador de privacidad en batch.

## v1.5.0 — Historial / Deshacer (Undo) + Presets (Etiquetado)
- [x] `BatchPreset` + `PresetRepository`, `BatchUndoSnapshot` + `UndoHistoryRepository` + restauración completa.

## v1.6.0 + v1.7.0 — Flujo Pro + Organización Inteligente (Etiquetado como `v1.7.0`)
- [x] Sincronizar con foto de referencia (`DateCalculator.computeDeltaBetween`).
- [x] Inspector completo de metadatos (ModalBottomSheet) + edición en batch de `Artist` y `Copyright`.
- [x] Búsqueda de lugar por nombre en GPS usando `Geocoder` nativo.
- [x] Detector de inconsistencias (`MetadataHealthAnalyzer` + filtro `Revisar` en Inicio + `MetadataHealthAnalyzerTest`).
- [x] Modo recursivo opcional en "Abrir carpeta" (`OpenDocumentTree` hasta profundidad 5, configurable en Ajustes).
- [x] 25/25 unit tests PASS, 0 warnings, verificado en Galaxy S25 Ultra (`508 ms` cold start, 0 errores `logcat`), etiquetado como `v1.7.0`.
