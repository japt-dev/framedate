# Active Context — FrameDate

## Estado Actual
- **FrameDate `v2.0.0-rc1`** (`dev.japt.framedate`, `versionCode = 9`) lista para Google Play Store, **51/51 unit tests PASS**, verificada en vivo en el **Samsung Galaxy S25 Ultra** (`0 crashes`), con 5 capturas limpias renovadas en `docs/screenshots/`.
- **Nuevas funciones y mejoras post-rebrand:** Zona horaria EXIF (`OffsetTimeOriginal`), patrones de renombrado con vista previa (`FilenameTemplateFormatter`), reporte CSV (`BatchReportFormatter`), pantalla completa de Inspector (`MetadataDetailScreen`), modo continuo de 1 archivo en el Editor, `GalleryBackPolicy` (Back limpia selección → cierra búsqueda → cierra carpeta), chip `Revisar (N)` autoexplicativo + guía *"Cómo usar"* en Ajustes, soporte amplio de formatos (`DNG`, `3GP`, `GIF`, `AVIF`, `BMP`, `TIFF`, `MKV`, `WebM`, `AVI`) y aviso preventivo de modo copias para formatos sin EXIF/MP4.
- **Repositorio público OSS:** `https://github.com/japt-dev/framedate` (MIT License).
- **Video demo Play Console (fresh install):** `/home/japt/Videos/framedate-play-console-demo.mp4` (52.7s, 720×1600 H.264 — Onboarding + diálogo de permisos + galería + inspector + lote + resultados).
- Preparado para Play Store:
  - Package / `applicationId` migrado a **`dev.japt.framedate`** (`japt.dev`).
  - R8 + `isShrinkResources = true` + reglas ProGuard seguras (`app/proguard-rules.pro`) + firma externa vía `keystore.properties` (`keystore.properties.example`).
  - `AndroidManifest.xml` limpio (sin `requestLegacyExternalStorage` ni `ACCESS_FINE_LOCATION`).
  - Soporte de acceso parcial Android 14+ (`READ_MEDIA_VISUAL_USER_SELECTED`), chequeo de espacio en `cacheDir` para videos grandes, icono `<monochrome>`, `strings.xml` (EN/ES), sección *Acerca de* y `docs/privacy-policy.md`.

## Siguiente Paso (cuando termines los diseños)
1. Reemplazar `ic_launcher_foreground.xml` / `ic_launcher_background.xml` (y `<monochrome>`) con tus diseños finales.
2. Publicar `docs/privacy-policy.md` en `https://japt.dev/framedate/privacy`.
3. Generar `upload-keystore.jks`, crear `keystore.properties` (ignorado en Git) y ejecutar `./gradlew -I gradle/no-cleanup.init.gradle.kts bundleRelease --no-daemon` para subir el `.aab` firmado a Play Console.
