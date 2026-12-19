# FrameDate

![FrameDate Feature Graphic](docs/assets/feature-graphic.png)

**Open-source Android batch metadata editor for photos & videos — built for Google Photos accuracy, zero quality loss, and 100% on-device privacy.**

![Android](https://img.shields.io/badge/Android-API%2029%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%20You%20%2B%20One%20UI-4285F4?logo=jetpackcompose&logoColor=white)
![Offline](https://img.shields.io/badge/Privacy-100%25%20Offline-059669)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## ¿Qué problema resuelve?

Cuando recibes fotos o videos de una fotógrafa, una cámara con el reloj desconfigurado, descargas de WeTransfer/Drive o archivos reenviados por WhatsApp y Telegram, sus metadatos embebidos (`DateTimeOriginal` en EXIF o `mvhd` en MP4/MOV) suelen venir **con el año, la fecha o la zona horaria mal — o directamente borrados**.

Al subirlos a **Google Photos**, la plataforma ordena tu biblioteca usando esos metadatos internos y termina mezclando tus recuerdos en el año equivocado.

**FrameDate** corrige fechas, ubicación GPS, descripción, autor/copyright y privacidad de **carpetas enteras o lotes de archivos en segundos directamente desde tu celular**, antes de subirlos a la nube.

---

## Beneficios clave

| Beneficio | Por qué importa |
| :--- | :--- |
| **0% pérdida de calidad** | En `JPEG`, `PNG`, `WebP`, `MP4` y `MOV` solo se editan las cabeceras de metadatos. **Nunca recomprime píxeles ni re-encoda video.** |
| **Ultra ligero (~4.4 MB `.aab`)** | Incluye un **editor binario ISO BMFF puro en Kotlin** para videos `MP4`/`MOV` — sin incrustar binarios pesados de FFmpeg (+50 MB). |
| **100% Offline y Privado** | Cero servidores, cero anuncios, cero telemetría, cero cuentas. Tus fotos y videos jamás salen de tu teléfono. |
| **Compatibilidad real con Google Photos** | Escribe `DateTimeOriginal`, `DateTimeDigitized`, `DateTime`, `OffsetTime*` (zona horaria), GPS UTC, `mvhd`/`tkhd`/`mdhd` y `MediaStore.DATE_TAKEN`. |
| **Seguro y reversible** | Permite **guardar copias** sin tocar originales o **sobrescribir in-place** con **Deshacer último lote (Undo)** automático en 1 toque. |
| **UX nativa Material You + One UI** | Navegación limpia tipo *Files by Google*, fondo negro AMOLED puro, colores dinámicos del sistema y controles ergonómicos a una mano. |

---

## Capturas reales (`dev.japt.framedate`)

| Onboarding (Privacidad + Flujo) | Editor en lote + Presets rápidos |
| :---: | :---: |
| ![Onboarding](docs/screenshots/01_onboarding.png) | ![Editor en lote](docs/screenshots/04_editor.png) |

| Inspector completo (con Zona EXIF) | Resumen del lote + Reporte CSV |
| :---: | :---: |
| ![Inspector de metadatos](docs/screenshots/05_inspector.png) | ![Resumen del lote](docs/screenshots/06_results.png) |

| Ajustes (Patrones de nombre + Material You) |
| :---: |
| ![Ajustes](docs/screenshots/03_settings.png) |

---

## Funcionalidades principales

### 1. Edición inteligente de fechas y horas
- **Desplazar (`Mover`):** suma o resta años, meses, días, horas, minutos y segundos (con atajos rápidos como `+1 año`, `-1 año`, `+1 mes`, `+1 día`) preservando el orden y la diferencia exacta entre cada foto.
- **Sincronizar con foto de referencia:** elige una foto de tu propio celular tomada en el mismo evento y FrameDate calcula automáticamente el desfase exacto (`delta`) para todo el lote de otra cámara.
- **Fecha fija secuencial:** asigna una fecha/hora base con incremento configurable (`1 s`, `5 s`, `10 s`, `1 min`) por archivo para mantener el orden en Google Photos.
- **Extraer fecha del nombre:** restaura fechas perdidas de WhatsApp (`IMG-20251218-WA0001.jpg`), Google Pixel (`PXL_YYYYMMDD_HHMMSSmmm`), Samsung (`YYYYMMDD_HHMMSS`) y nombres ISO (`YYYY-MM-DD`).
- **Zona horaria EXIF (`OffsetTimeOriginal`):** corrige husos horarios de viajes o cámaras DSLR con presets rápidos (`CDMX`, `Bogotá/NYC`, `Bs. Aires`, `UTC`, `Madrid`, `París`, `Tokio`, `Sídney`) para que Google Photos ordene tus recuerdos con precisión.

### 2. GPS, Autor, Descripción y Privacidad
- **Ubicación GPS:** busca lugares por nombre (`Geocoder` nativo, sin API keys), pega coordenadas o links de Google Maps, usa tu ubicación aproximada actual o elimina el GPS en lote.
- **Descripción, Autor y Copyright:** edita `ImageDescription` / `UserComment`, `Artist` y `Copyright` en batch.
- **Inspector de metadatos:** visualiza cámara, lente, exposición, resolución, GPS, autor, copyright y ruta real de cada archivo antes de editar.
- **Limpiador de privacidad en batch:** borra modelo de cámara, lente, números de serie, software, autor y GPS antes de compartir fotos públicamente (conservando la fecha si lo deseas).

### 3. Navegación, Flujo Pro y Seguridad
- **Carpetas y Archivos con rutas reales:** navega por carpetas (`/DCIM/Camera`, `/Download/...`) con rango de fechas visible y botón **Editar** en 1 toque, o abre cualquier carpeta del sistema de forma **recursiva** (`OpenDocumentTree`).
- **Compartir → FrameDate (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`):** selecciona fotos/videos desde Galería, WhatsApp o Google Files y compártelos directo al editor.
- **Detector de inconsistencias (`Revisar`):** filtro automático que identifica archivos con fechas futuras, fechas inválidas o desfases entre el nombre y su fecha real.
- **Presets rápidos personalizados:** guarda y reutiliza tus configuraciones frecuentes.
- **Deshacer último lote (Undo):** snapshot local de fecha, GPS y descripción originales antes de sobrescribir.
- **Exportar reporte CSV del lote:** comparte un reporte RFC-4180 (archivo, ruta, estado, fecha anterior y nueva) directamente desde la pantalla de resultados.
- **Ajustes avanzados:** tema (`Sistema`/`Claro`/`Oscuro`), Material You, negro AMOLED, carpeta y prefijo de copias, **patrones de renombrado configurables** (`Estándar`, `ISO limpio`, `Secuencial`, `Fecha + nombre`) con vista previa en vivo, calidad JPEG para HEIC (`90%`/`95%`/`100%`), formato 12h/24h y orden de carpetas.

---

## Formatos soportados

| Formato | Fechas embebidas | GPS | Descripción / Autor | Pérdida de calidad |
| :--- | :---: | :---: | :---: | :--- |
| **JPEG (`.jpg`, `.jpeg`)** | EXIF (`DateTimeOriginal` + `OffsetTime`) | Sí | Sí (`Artist`, `Copyright`, `ImageDescription`) | **0% (sin recompresión)** |
| **PNG (`.png`)** | EXIF (`eXIf` chunk) | Sí | Sí | **0% (sin recompresión)** |
| **WebP (`.webp`)** | EXIF | Sí | Sí | **0% (sin recompresión)** |
| **MP4 / MOV (`.mp4`, `.mov`)** | ISO BMFF (`mvhd`, `tkhd`, `mdhd`) | Sí (`udta/©xyz` ISO 6709) | Sí (`©nam` / `©cmt`) | **0% (sin re-encodar)** |
| **HEIC / HEIF (`.heic`)** | MediaStore o conversión opcional a JPEG (90–100%) | Sí (en copia JPEG) | Sí (en copia JPEG) | Original intacto (crea copia JPEG opcional) |

---

## Arquitectura técnica

- **Lenguaje & UI:** Kotlin `2.3.20`, Jetpack Compose (BOM `2026.03.01`), Material 3 (`dynamicColor` + One UI surfaces), MVVM con `StateFlow`.
- **Motores de metadatos:**
  - `ImageMetadataEditor`: basado en `androidx.exifinterface:exifinterface:1.4.1`.
  - `Mp4MetadataEditor`: parser/editor binario ISO BMFF puro en Kotlin (soporta `mvhd`/`tkhd`/`mdhd` v0 de 32 bits y v1 de 64 bits, escritura de `udta/©xyz` y `udta/meta/ilst`, y ajuste automático de chunk offsets `stco`/`co64` cuando `moov` precede a `mdat`).
  - `MediaRepository`: integración nativa con Android Scoped Storage (`MediaStore.createWriteRequest`, `ACCESS_MEDIA_LOCATION`, `READ_MEDIA_VISUAL_USER_SELECTED` y SAF `DocumentsContract`).

---

## Compilación y pruebas locales

### Requisitos
- JDK 21 (`JAVA_HOME=/usr/lib/jvm/java-21-openjdk`)
- Android SDK (Platform 35, Build Tools 36+)

### Comandos

```bash
# Ejecutar los 34 unit tests JVM y compilar el APK debug
./gradlew -I gradle/no-cleanup.init.gradle.kts testDebugUnitTest assembleDebug --no-daemon

# Compilar Android App Bundle (.aab) de Release minificado con R8
./gradlew -I gradle/no-cleanup.init.gradle.kts bundleRelease --no-daemon

# Instalar en dispositivo conectado por ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Para firmar un release propio, copia `keystore.properties.example` a `keystore.properties` (ignorado en Git) y configura tu `upload-keystore.jks`.

---

## Privacidad y Contribución

- **Política de privacidad:** consulta [docs/privacy-policy.md](docs/privacy-policy.md) (100% procesamiento local, cero recolección de datos).
- **Contribuir:** lee [CONTRIBUTING.md](CONTRIBUTING.md) — Pull Requests, issues y mejoras son bienvenidos.

## Licencia

Distribuido bajo licencia **MIT**. Consulta [LICENSE](LICENSE) para más detalles.

Hecho por **JAPT** ([japt.dev](https://japt.dev)).
