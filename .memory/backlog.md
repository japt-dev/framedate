# Roadmap & Backlog — FrameDate

## v1.4.0 — Flujo rápido + Privacidad (Completado)
- [x] Extraer fecha desde el nombre de archivo (`FilenameDateParser`) + unit tests.
- [x] Recibir desde "Compartir" (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`).
- [x] Limpiador de privacidad en batch.

## v1.5.0 — Historial / Deshacer (Undo) + Presets (Completado)
- [x] Snapshot persistente del último lote modificado con botón **Deshacer** + unit tests.
- [x] Presets rápidos incluidos y personalizados + unit tests.

## v1.6.0 — Flujo Pro (Completado en `v1.7.0`)
- [x] **Sincronizar con foto de referencia** (`DateCalculator.computeDeltaBetween`) + unit tests.
- [x] **Inspector completo de metadatos + editar `Artist` / `Copyright`** en batch.
- [x] **Buscar lugar por nombre en GPS** usando `Geocoder` nativo de Android.

## v1.7.0 — Organización inteligente (Completado en `v1.7.0`)
- [x] **Detector de inconsistencias (`MetadataHealthAnalyzer`):** filtro `Revisar` para fechas futuras, inválidas o desfase nombre vs fecha + unit tests.
- [x] **Modo recursivo opcional** en "Abrir carpeta" (`OpenDocumentTree`, configurable en Ajustes).

## Futuro (Opcional)
- [ ] Firma de APK `release` con keystore local para distribución.
