# Active Context — MetaShift

## Estado Actual
- **MetaShift v1.3.1** (`versionCode = 5`) auditado visualmente captura por captura en el **Samsung Galaxy S25 Ultra** (`100.123.139.74:35645`) y etiquetado en Git (`v1.3.1`).
- Fixes verificados visualmente con capturas reales (`screencap`):
  - `Orden de carpetas`: `Recientes | Nombre | Cantidad` y `Vista predeterminada`: `Lista (rutas) | Cuadrícula` sin icono desbordado (`icon = {}`) y perfectamente centrados.
  - `BatchEditorScreen`: contraste de `DESPUÉS` elevado a `onPrimaryContainer` en negrita y `SegmentedButton` centrados sin checkmark apretado.
  - `GalleryScreen`: rango multi-año `180 archivos · 1 Apr 25–17 Dec 26` sin truncamiento.
  - Cold start `497 ms`, **0 errores** en `logcat`, `testDebugUnitTest` PASS con **0 warnings**.
