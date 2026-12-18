# MetaShift — Batch Media Metadata Editor (Android)

App nativa de Android (Kotlin + Jetpack Compose + Material 3) para editar en lote fechas, ubicación GPS y descripción de **fotos y videos** antes de subirlos a Google Photos.

## Características
- **Navegación tipo Files by Google:** explora por **Carpetas** (con ruta real `/DCIM/Camera`, `/Download/...` y botón directo para editar la carpeta completa) o por **Archivos** (vista Lista con ruta completa o Cuadrícula).
- **Selector del sistema integrado:** botones directos para **Abrir carpeta** (`OpenDocumentTree`) o **Elegir archivos** desde cualquier ubicación del almacenamiento.
- **Edición en lote de fecha y hora:**
  - **Desplazamiento relativo (`+/-`):** años, meses, días, horas, minutos y segundos (con atajos rápidos como `+1 año` / `-1 año`) preservando el orden y diferencias entre archivos.
  - **Fecha fija:** selector de fecha y hora con opción de incrementar `+1s` por archivo.
  - **Vista previa en vivo (`Antes → Después`)** antes de aplicar cambios.
- **Ubicación GPS y Descripción:** asigna coordenadas (pegando texto o link de Google Maps, escribiendo lat/lon o usando tu ubicación actual), borra GPS y edita descripción/título.
- **Compatibilidad con Google Photos:**
  - **JPEG / PNG / WebP:** actualiza `DateTimeOriginal`, `DateTimeDigitized`, `DateTime`, `OffsetTime*`, GPS y descripción vía `ExifInterface` + `MediaStore.DATE_TAKEN`.
  - **HEIC / HEIF:** conversión opcional a JPEG (95%) conservando tags EXIF de cámara y aplicando los nuevos metadatos.
  - **MP4 / MOV:** editor binario ISO BMFF puro en Kotlin (`Mp4MetadataEditor`) que actualiza `mvhd`, `tkhd`, `mdhd` in-place y soporta GPS (`©xyz`) y descripción (`©nam`/`©cmt`) con ajuste automático de offsets `stco`/`co64`.
- **Guardado seguro:** sobrescribe originales con una sola confirmación del sistema (`MediaStore.createWriteRequest` en Android 11+) o guarda copias en `Pictures/MetaShift` / `Movies/MetaShift`.

## Compilación y Tests

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew testDebugUnitTest assembleDebug --no-daemon
```

El APK generado queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Instalación por ADB

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
