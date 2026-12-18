# Contributing to MetaShift

¡Gracias por tu interés en contribuir a **MetaShift**!

## Principios del proyecto
- **100% offline y privado:** nunca agregar SDKs de analítica, publicidad ni telemetría.
- **0% pérdida de calidad:** los cambios a JPEG/PNG/WebP/MP4/MOV deben operar sobre metadatos sin recomprimir el contenido multimedia.
- **Ligero y determinista:** mantener el `.aab` compacto y toda la lógica de dominio/parseo cubierta por unit tests JVM.

## Flujo de trabajo
1. Haz fork del repositorio y crea una rama descriptiva (`feat/...`, `fix/...`, `docs/...`).
2. Escribe o actualiza los unit tests correspondientes en `app/src/test/java/dev/japt/metashift/`.
3. Verifica antes de abrir tu PR:
   ```bash
   ./gradlew -I gradle/no-cleanup.init.gradle.kts testDebugUnitTest assembleDebug --no-daemon
   ```
4. Usa **Conventional Commits** (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`) y abre un Pull Request claro describiendo el cambio y cómo lo probaste.
