# Active Context — MetaShift

## Estado Actual
- **MetaShift v1.4.0** (`versionCode = 6`) compilado (0 warnings), 16/16 unit tests JVM PASS, instalado y verificado en el **Samsung Galaxy S25 Ultra** (`100.123.139.74:35645`), etiquetado en Git como **`v1.4.0`**.
- Novedades en `v1.4.0`:
  - **Extraer fecha desde el nombre de archivo (`FilenameDateParser`):** soporta WhatsApp (`IMG-20251218-WA0001`), Pixel (`PXL_YYYYMMDD_HHMMSSmmm`), Samsung (`YYYYMMDD_HHMMSS`) e ISO (`YYYY-MM-DD`), verificado con 11/11 screenshots reales y unit tests.
  - **Recibir desde "Compartir" (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`):** permite compartir fotos/videos desde Galería, WhatsApp o Files directo al editor en lote.
  - **Limpiador de privacidad en batch (`stripPrivacyMetadata`):** borra modelo de cámara, lente, número de serie, software, autor y GPS conservando la fecha elegida.

## Siguiente Versión Planificada (`v1.5.0`)
- Historial y **Deshacer último lote (Undo)** + **Presets guardados** por el usuario (ver `.memory/backlog.md`).
