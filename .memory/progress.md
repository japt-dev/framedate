# Progress — MetaShift

## v1.0.0 — Base (Etiquetado)
- [x] Motores EXIF + MP4 ISO BMFF + MediaStore/SAF + tests unitarios + E2E binario en S25 Ultra.

## v1.3.0 / v1.3.1 — Material You + One UI + Ajustes (Etiquetado)
- [x] Fusión Material You + One UI AMOLED, pantalla de Ajustes persistente, auditoría visual completa de las 7 pantallas.

## v1.4.0 — Flujo rápido + Privacidad (Etiquetado)
- [x] `FilenameDateParser`, `ACTION_SEND`/`ACTION_SEND_MULTIPLE`, limpiador de privacidad en batch.

## v1.5.0 — Historial / Deshacer (Undo) + Presets (Etiquetado)
- [x] `BatchPreset`, `PresetSerializer`, `PresetRepository` + `PresetSerializerTest`.
- [x] `BatchUndoSnapshot`, `UndoSnapshotSerializer`, `UndoHistoryRepository`, `MediaRepository.restoreFromUndoSnapshot` + `UndoSnapshotSerializerTest`.
- [x] UI de Presets rápidos en `BatchEditorScreen` y Undo en `GalleryScreen` / `ResultsScreen`.
- [x] Verificado visualmente en Galaxy S25 Ultra (`COLD` 578 ms, 0 errores `logcat`, 20/20 unit tests PASS, 0 warnings) y etiquetado como `v1.5.0`.
