# Active Context — MetaShift

## Estado Actual
- **MetaShift v1.3.0** (`versionCode = 4`) verificado end-to-end en el **Samsung Galaxy S25 Ultra** (`100.123.139.74:35645`) y etiquetado en Git (`v1.3.0`).
- Verificación completa aprobada:
  - Unit tests JVM (`./gradlew testDebugUnitTest`): PASS (0 warnings).
  - Cold start en S25 Ultra: **489 ms**, **0 errores** en `logcat`.
  - Floating Pill Dock (`Carpetas` · `Archivos` · `+ Abrir`): todos en 1 sola línea (45px).
  - Rangos de fecha compactos (`13–18 Dec 2026`, `1 Apr 25 – 17 Dec 26`) y singular `"1 archivo"` verificados sin truncamiento.
  - BottomSheet `+ Abrir` (`Importar desde almacenamiento`) y pantalla `SettingsScreen` (`Apariencia`, `Guardado y exportación`, `Fechas y navegación`) verificados interactivamente.

## Próximas Ideas
- Ver `.memory/backlog.md` para mejoras opcionales futuras (geocoding por nombre, subcarpetas recursivas en SAF, presets guardados, firma release).
