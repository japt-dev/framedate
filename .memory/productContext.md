# Product Context — MetaShift

## Problema
Al recibir fotos o videos (por ejemplo, de una fotógrafa, cámara desconfigurada o descargas de mensajería), los metadatos embebidos (`DateTimeOriginal` en EXIF o `mvhd` en MP4/MOV) suelen traer la fecha mal (p. ej. 1 año de diferencia). Google Photos ordena y agrupa usando esos metadatos embebidos, ubicando el lote en el año incorrecto.

## Solución
**MetaShift** es una app nativa de Android (Kotlin + Jetpack Compose + Material 3) con navegación sencilla tipo *Files by Google*, pensada para corregir en lote metadatos de fotos y videos directamente desde el celular antes de subirlos a Google Photos.

## Funcionalidades Clave
- **Navegación intuitiva por Carpetas y Archivos:** muestra rutas reales (`/DCIM/Camera`, `/Download/...`), permite editar carpetas enteras en 1 toque o elegir archivos individuales, y soporta `OpenDocumentTree` / `OpenMultipleDocuments` (SAF) para cualquier carpeta del dispositivo.
- **Edición en lote de fechas:**
  - Desplazamiento relativo (`+/-` años, meses, días, horas, minutos, segundos) con atajos rápidos (`+1 año`, `-1 año`, etc.) manteniendo la diferencia exacta entre fotos.
  - Fecha y hora fija con opción de incrementar `+1s` por archivo para preservar el orden secuencial.
  - Vista previa en vivo **Antes → Después** por archivo con su ruta.
- **Ubicación GPS:** asignar (pegando coordenadas o link de Google Maps, escribiendo lat/lon o usando la ubicación actual) o borrar GPS en lote.
- **Descripción / Título:** escritura en `ImageDescription` / `UserComment` (EXIF) y `©nam` / `©cmt` (MP4/MOV).
- **Formatos soportados:** `JPEG`, `PNG`, `WebP`, `HEIC` (con conversión opcional a JPEG 95% preservando EXIF de cámara para máxima compatibilidad con Google Photos), `MP4` y `MOV`.
- **Guardado seguro:** sobrescribir originales (usando un único `MediaStore.createWriteRequest` en Android 11+) o guardar copias en `Pictures/MetaShift` / `Movies/MetaShift`.
