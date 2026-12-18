# Active Context — FrameDate

## Estado Actual
- **FrameDate `v2.0.0-rc1`** (`dev.japt.framedate`, `versionCode = 9`) lista para Google Play Store, compilada con R8 (`app-release.aab` = **4.4 MB**), `lintVitalRelease` PASS, **25/25 unit tests PASS**, e instalada/verificada en el **Samsung Galaxy S25 Ultra** (`0 errores` en `logcat`), etiquetada como **`v2.0.0-rc1`**.
- Preparado para Play Store:
  - Package / `applicationId` migrado a **`dev.japt.framedate`** (`japt.dev`).
  - R8 + `isShrinkResources = true` + reglas ProGuard seguras (`app/proguard-rules.pro`) + firma externa vía `keystore.properties` (`keystore.properties.example`).
  - `AndroidManifest.xml` limpio (sin `requestLegacyExternalStorage` ni `ACCESS_FINE_LOCATION`).
  - Soporte de acceso parcial Android 14+ (`READ_MEDIA_VISUAL_USER_SELECTED`), chequeo de espacio en `cacheDir` para videos grandes, icono `<monochrome>`, `strings.xml` (EN/ES), sección *Acerca de* y `docs/privacy-policy.md`.

## Siguiente Paso (cuando termines los diseños)
1. Reemplazar `ic_launcher_foreground.xml` / `ic_launcher_background.xml` (y `<monochrome>`) con tus diseños finales.
2. Publicar `docs/privacy-policy.md` en `https://japt.dev/framedate/privacy`.
3. Generar `upload-keystore.jks`, crear `keystore.properties` (ignorado en Git) y ejecutar `./gradlew -I gradle/no-cleanup.init.gradle.kts bundleRelease --no-daemon` para subir el `.aab` firmado a Play Console.
