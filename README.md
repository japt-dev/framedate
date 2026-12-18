# MetaShift — Batch Media Metadata Editor (Android)

App nativa de Android (Kotlin + Jetpack Compose + Material You + One UI) para editar en lote **fechas, ubicación GPS, descripción, autor/copyright y privacidad** de fotos y videos directamente desde el celular antes de subirlos a Google Photos — **sin recomprimir ni perder calidad** en `JPEG`, `PNG`, `WebP`, `MP4` y `MOV`.

---

## Capturas reales (Samsung Galaxy S25 Ultra — `v1.7.0`)

| Inicio (Carpetas + Filtro Revisar) | Importar carpeta / archivos | Ajustes (Material You + One UI) |
| :---: | :---: | :---: |
| ![Inicio](docs/screenshots/01_home.png) | ![Importar](docs/screenshots/02_import_sheet.png) | ![Ajustes](docs/screenshots/03_settings.png) |

| Editor en lote + Presets | Inspector de metadatos | Resumen del lote |
| :---: | :---: | :---: |
| ![Editor](docs/screenshots/04_editor.png) | ![Inspector](docs/screenshots/05_inspector.png) | ![Resultados](docs/screenshots/06_results.png) |

---

## Características (`v1.7.0`)

### Navegación y selección
- **Estilo Files by Google + Samsung One UI:** `LargeTopAppBar` colapsable para uso a una mano, tarjetas agrupadas (`26.dp`) con fondo **AMOLED puro (`#000000`)** o gris suave y colores dinámicos **Material You**.
- **Carpetas con rutas y rangos de fecha:** muestra la ruta real (`/DCIM/Camera`, `/Download/...`), cantidad de archivos y rango de fechas, con botón **Editar** en 1 toque para toda la carpeta.
- **Abrir carpeta recursivo (`OpenDocumentTree`) y Selector de archivos:** recorre subcarpetas automáticamente (configurable en Ajustes).
- **Recibir desde "Compartir" (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`):** comparte fotos o videos desde Galería, WhatsApp o Google Files directo al editor en lote.
- **Detector de inconsistencias (`Revisar`):** filtro rápido que detecta archivos con fechas futuras, fechas inválidas o desfases entre el nombre del archivo y su fecha real.

### Edición en lote (0% pérdida de calidad)
- **4 modos de fecha y hora:**
  - **Mover (`+/-`):** años, meses, días, horas, minutos y segundos + atajos rápidos (`+1 año`, `-1 año`, etc.) y **Sincronizar con foto de referencia** (calcula automáticamente el desfase respecto a una foto de tu celular).
  - **Fecha fija:** `DatePicker` + `TimePicker` con incremento secuencial configurable (`1 s`, `5 s`, `10 s`, `1 min`).
  - **Del nombre:** extrae fechas de nombres de WhatsApp (`IMG-20251218-WA0001.jpg`), Pixel (`PXL_YYYYMMDD_HHMMSSmmm`), Samsung (`YYYYMMDD_HHMMSS`) e ISO (`YYYY-MM-DD`).
  - **Sin cambio:** útil cuando solo deseas editar GPS, descripción o limpiar privacidad.
- **Presets rápidos:** 4 incluidos (`+1 año`, `-1 año`, `Fecha del nombre`, `Limpiar privacidad`) + creación y borrado de presets personalizados.
- **Ubicación GPS:** busca lugares por nombre (`Geocoder` nativo), pega coordenadas o enlaces de Google Maps, usa tu ubicación actual o borra GPS en lote.
- **Descripción, Autor y Copyright:** edita `ImageDescription` / `UserComment`, `Artist` y `Copyright` en batch, más **Inspector completo de metadatos** por archivo.
- **Limpiador de privacidad en batch:** elimina modelo de cámara, lente, números de serie, software, autor y GPS conservando la fecha elegida.
- **Historial y Deshacer último lote (Undo):** guarda automáticamente las fechas, GPS y descripciones originales antes de sobrescribir para revertir en 1 toque.

### Compatibilidad con Google Photos
- **JPEG / PNG / WebP:** modifica solo los tags EXIF (`DateTimeOriginal`, `DateTimeDigitized`, `DateTime`, `OffsetTime*`, GPS, descripción, autor) + `MediaStore.DATE_TAKEN` sin recomprimir píxeles.
- **HEIC / HEIF:** conversión opcional a JPEG (calidad configurable `90% / 95% / 100%`) preservando tags de cámara y aplicando la nueva fecha/metadatos sin borrar el original.
- **MP4 / MOV:** editor binario ISO BMFF puro en Kotlin (`Mp4MetadataEditor`) que actualiza `mvhd`, `tkhd` y `mdhd` in-place y soporta GPS (`©xyz` ISO 6709) y descripción (`©nam`/`©cmt`) con ajuste automático de offsets `stco`/`co64` sin re-encodar el video.

---

## Compilación y pruebas

```bash
# Ejecutar los 25 unit tests JVM y compilar el APK debug
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew \
  -I gradle/no-cleanup.init.gradle.kts \
  testDebugUnitTest assembleDebug --no-daemon
```

El APK generado queda en `app/build/outputs/apk/debug/app-debug.apk`.

### Instalación por ADB

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
