# Decision Log — MetaShift

## 2026-12-18 — App nativa Android (Kotlin + Jetpack Compose) vs PWA
- **Decisión:** Construir app nativa Android (APK instalable) en lugar de PWA.
- **Motivo:** Requerimiento explícito del usuario para trabajar directamente sobre carpetas y galería del celular sin pasos de descarga/ZIP.

## 2026-12-18 — Editor binario MP4/MOV puro en Kotlin en vez de FFmpeg
- **Decisión:** Implementar `Mp4MetadataEditor` en Kotlin puro manipulando átomos ISO BMFF (`mvhd`, `tkhd`, `mdhd`, `udta/©xyz`, `udta/meta/ilst`, `stco`/`co64`).
- **Motivo:** Evita inflar el APK en ~40–60 MB con binarios nativos de FFmpeg, ejecuta en milisegundos (edición de fechas 100% in-place sin re-muxing) y es completamente testeable con JUnit en JVM.

## 2026-12-18 — Manejo de HEIC/HEIF
- **Decisión:** Ofrecer switch activado por defecto para convertir HEIC a JPEG (95%) preservando tags EXIF de cámara al guardar.
- **Motivo:** `androidx.exifinterface.media.ExifInterface` lee HEIC pero no soporta escritura in-place en HEIC; convertir a JPEG garantiza que Google Photos respete `DateTimeOriginal`.

## 2026-12-18 — Navegación tipo Files by Google + UI/UX Pro Max
- **Decisión:** Adoptar navegación por Carpetas (con ruta `/...` visible y botón "Editar" para la carpeta completa) + vista Archivos (Lista con ruta completa o Cuadrícula) + `OpenDocumentTree` para cualquier carpeta del sistema.
- **Motivo:** Simplifica el flujo cuando un lote llega en una carpeta puntual (p. ej. `Download/Sesion` o `WhatsApp Images`) y reduce el ruido visual usando secciones colapsables en el editor.

## 2026-12-18 — Versionado SemVer y Git
- **Decisión:** Usar Git en rama `main` con Conventional Commits y SemVer (`versionName = "1.0.0"`, `versionCode = 1`).

## 2026-12-18 — Application ID definitivo para Play Store (`dev.japt.metashift`)
- **Decisión:** Migrar `applicationId` / package de `com.japt.metashift` a `dev.japt.metashift` antes del primer release en Google Play Store (dominio oficial del desarrollador: `japt.dev`).
