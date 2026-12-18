# Roadmap & Backlog — MetaShift

## v1.4.0 — Flujo rápido + Privacidad (Completado)
- [x] **Extraer fecha desde el nombre de archivo (`FilenameDateParser`):** soporta WhatsApp (`IMG-20251218-WA0001`), Pixel/Samsung (`20251218_143022`), ISO (`2025-12-18_14-30-22`) + unit tests.
- [x] **Recibir desde "Compartir" (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`):** abrir directo el editor desde Galería, WhatsApp o Files.
- [x] **Limpiador de privacidad en batch:** borrar GPS, modelo de cámara, lente, software y autor conservando opcionalmente la fecha.

## v1.5.0 — Historial / Deshacer (Undo) + Presets (Completado)
- [x] Guardar snapshot JSON del último lote modificado antes de sobrescribir con botón **Deshacer último lote** + unit tests.
- [x] Presets guardados por el usuario (ej. `+1 año`, `WhatsApp`, `Limpiar privacidad`).

## v1.6.0 — Flujo Pro (Lightroom / DigiKam)
- [ ] **Sincronizar con foto de referencia:** calcular `delta` automático entre una foto propia y el lote externo.
- [ ] **Inspector completo de metadatos + editar `Artist` / `Copyright`** en batch.
- [ ] **Buscar lugar por nombre en GPS** usando `Geocoder` nativo de Android.

## v1.7.0 — Organización inteligente
- [ ] **Detector de inconsistencias:** filtro para fotos sin EXIF, fechas en el futuro o desfase nombre vs EXIF.
- [ ] **Modo recursivo opcional** en "Abrir carpeta" (`OpenDocumentTree`).
