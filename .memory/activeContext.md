# Active Context — MetaShift

## Estado Actual
- **MetaShift v1.5.0** (`versionCode = 7`) compilado (0 warnings), **20/20 unit tests JVM PASS**, instalado y verificado visualmente en el **Samsung Galaxy S25 Ultra** (`adb-R5CXC2CTL4L-TkKcPP._adb-tls-connect._tcp`), etiquetado en Git como **`v1.5.0`**.
- Novedades en `v1.5.0`:
  - **Presets rápidos (`BatchPreset`, `PresetRepository`):** 4 presets incluidos (`+1 año`, `-1 año`, `Fecha del nombre`, `Limpiar privacidad`) + creación y borrado de presets propios en el editor, cubiertos por `PresetSerializerTest`.
  - **Historial / Deshacer último lote (`BatchUndoSnapshot`, `UndoHistoryRepository`, `MediaRepository.restoreFromUndoSnapshot`):** guarda automáticamente fecha, GPS y descripción originales antes de sobrescribir; botón `Deshacer` en `ResultsScreen` y banner en `GalleryScreen`, cubiertos por `UndoSnapshotSerializerTest`.
  - **Fix de infraestructura Gradle:** añadido `gradle/no-cleanup.init.gradle.kts` (`cleanup = Cleanup.DISABLED`) para evitar que Gradle 9.3.1 borre cachés por diferencia de fecha del reloj del sistema.

## Siguiente Versión Planificada (`v1.6.0`)
- Flujo Pro (Lightroom / DigiKam): **Sincronizar con foto de referencia**, **Inspector completo de metadatos + `Artist`/`Copyright`** y **Buscar lugar por nombre en GPS** (`Geocoder`). Ver `.memory/backlog.md`.
