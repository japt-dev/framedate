# System Patterns — MetaShift

## Stack Tecnológico
- **Plataforma:** Android nativo (`minSdk = 29`, `targetSdk = 35`, `compileSdk = 35`)
- **Lenguaje y UI:** Kotlin `2.3.20`, Jetpack Compose (BOM `2026.03.01`), Material 3
- **Build:** AGP `9.1.0`, Gradle `9.3.1`, Java 21 (`JAVA_HOME=/usr/lib/jvm/java-21-openjdk`)
- **Imágenes / Video thumbnails:** Coil `2.7.0` (`coil-compose` + `coil-video`)
- **EXIF:** `androidx.exifinterface:exifinterface:1.4.1`

## Arquitectura (MVVM + Clean Domain)
- `domain/model/MediaModels.kt`: modelos inmutables (`MediaItem`, `BatchEditConfig`, `DateShiftDelta`, `BatchItemResult`).
- `domain/DateCalculator.kt`: lógica pura JVM de cálculo de desplazamientos, fecha fija + incremento, formateo EXIF (`yyyy:MM:dd HH:mm:ss` + `OffsetTime`) y GPS UTC.
- `domain/CoordinateParser.kt`: parser puro JVM para pares decimales, URLs de Google Maps (`@lat,lon`) y formato ISO 6709 (`+lat-lon/`).
- `data/metadata/ImageMetadataEditor.kt`: lectura/escritura EXIF para JPEG/PNG/WebP y conversión opcional HEIC → JPEG (95%) preservando tags de cámara.
- `data/metadata/Mp4MetadataEditor.kt`: editor binario puro Kotlin para ISO BMFF (MP4/MOV). Actualiza `mvhd`, `tkhd` y `mdhd` in-place y soporta `udta/©xyz` (GPS) y `udta/meta/ilst` (`©nam`/`©cmt`) con ajuste automático de offsets `stco`/`co64` cuando `moov` precede a `mdat`.
- `data/MediaRepository.kt`: consultas `MediaStore` (incluyendo `RELATIVE_PATH`), resolución de carpetas/archivos SAF (`DocumentsContract`) y persistencia in-place o por copias (`IS_PENDING`).
- `ui/`: `MetaShiftViewModel` (`StateFlow`), `GalleryScreen` (Carpetas/Archivos tipo Files by Google), `BatchEditorScreen` (progresive disclosure), `ResultsScreen`.

## Reglas de Build en 8 GB RAM
- Usar siempre `JAVA_HOME=/usr/lib/jvm/java-21-openjdk` y `--no-daemon`.
- `gradle.properties` limita el heap a `-Xmx1536m`, `org.gradle.parallel=false`, `org.gradle.workers.max=2`.
