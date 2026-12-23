# DESIGN.md — FrameDate (`dev.japt.framedate`) · JAPT. Design System `v1.4.1`

> **Fuente canónica:** [`japt-dev/design-system`](https://github.com/japt-dev/design-system) (`v1.4.1`).
> **Identidad:** Ingeniería industrial suiza minimalista para Jorge Pulido (`japt.dev` / `@pulido.dev`).
> **Principio rector:** Rigor arquitectónico, alto contraste monocromático, retículas modulares limpias (`1dp`) y uso quirúrgico del rojo carmesí (`#DC2626`, 5–10 % máximo).

---

## 1. Tokens de Color y Contraste WCAG 2.1 AA + 1.4.11

### Modo Oscuro (Principal — Carbon Matte / AMOLED opcional)
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `TrueAmoled` | `#000000` | Fondo base True AMOLED (toggle en Ajustes) |
| `BgCanvas` | `#0C0C0E` | Fondo base Carbon Matte |
| `BgSurface1` | `#141417` | Tarjetas, paneles, barras |
| `BgSurface2` | `#1C1C20` | Inputs, estados hover, contenedores internos |
| `BorderGrid` | `#27272A` | Retículas suizas y divisores (`1dp solid`) |
| `ControlBorder` | `#71717A` | Bordes de controles e inputs (`3.51:1`, WCAG 1.4.11) |
| `TextPrimary` | `#F4F4F5` | Títulos, texto principal, botón primario (`17.78:1`) |
| `TextSecondary` | `#A1A1AA` | Metadatos, etiquetas técnicas (`7.63:1`) |
| `TextMuted` | `#71717A` | Etiquetas auxiliares |
| `Crimson` | `#DC2626` | **Marca:** punto `FRAMEDATE.`, rombo `◆`, `//`, indicador activo. **Crítico:** borde de Error Boundary |
| `TextOnDanger` | `#FFFFFF` | Texto sobre fondo `#DC2626` (`4.83:1` WCAG AA) |
| `DangerTextDark` | `#EF4444` | Texto pequeño de error/validación sobre `#0C0C0E` (`5.19:1`) / Surface 2 (`4.51:1`) |

### Modo Claro
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `BgLightCanvas` | `#F4F4F5` | Fondo base |
| `BgLightSurface` | `#FFFFFF` | Tarjetas y paneles |
| `BgLightSurface2` | `#E4E4E7` | Inputs secundarios y cajas de métricas |
| `BorderLight` | `#D4D4D8` | Líneas divisorias (`1dp solid`) |
| `TextLightPrimary` | `#0C0C0E` | Títulos, texto principal, botón primario (`17.78:1`) |
| `TextLightSecondary` | `#52525B` | Texto secundario (`7.03:1`) |
| `DangerTextLight` | `#B91C1C` | Texto pequeño de error/validación (`5.89:1` WCAG AA) |

> **Regla Android:** Material You `dynamicColor = false` fijo en toda la app para preservar la identidad monocromática + carmesí quirúrgico. Recursos XML espejados en `app/src/main/res/values/japt_colors.xml` y `values-night/japt_colors.xml`.

---

## 2. Tipografía y Números Tabulares (`tnum`)

| Rol | Familia | Peso | Uso |
| :--- | :--- | :--- | :--- |
| **Headings & Wordmark** | `Space Grotesk` | `600` / `700` | Títulos, encabezados y wordmark **`FRAMEDATE.`** |
| **Body** | `Inter` | `400` / `500` / `600` | Interfaz general, descripciones, formularios |
| **Technical / Metadata** | `JetBrains Mono` (`tnum`) | `500` | Prefijos (`01 //`), fechas EXIF/MP4, offsets (`UTC-06:00`), rutas, badges de formato, coordenadas GPS |

---

## 3. Estados de Sistema y Movimiento

- **Loading / Skeleton:** Prohibido `CircularProgressIndicator`. Se usa `JaptGallerySkeleton()` (bloques planos `4dp` con pulso mecánico `1400ms` entre `SkeletonBase` y `SkeletonHighlight`, estático bajo `ANIMATOR_DURATION_SCALE == 0f`) y `JaptHairlineProgress()` (`2dp`, `StrokeCap.Butt`).
- **Error Boundary:** Tarjetas de error en `Surface 1` (`#141417`) con borde `1dp solid #DC2626` (`japtDangerBorder()`), prefijo `ERR //` y texto en `japtDangerTextColor()` (`#EF4444` / `#B91C1C`), nunca fondos rojos saturados.
- **Reduced Motion:** `rememberReducedMotion()` consulta `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` para desactivar la entrada en 3 fases de `JaptMarkIcon` y el pulso del skeleton.
- **Curva única:** `CubicBezierEasing(0.22f, 1f, 0.36f, 1f)` (`0` rebote elástico).

---

## 4. App Overrides — FrameDate (`dev.japt.framedate`)

- **Identidad de producto:** `JAPT // FRAMEDATE` — wordmark **`FRAMEDATE.`** con punto cuadrado `#DC2626`, autoría `by JAPT. · japt.dev`.
- **Isotipo:** **FrameDate Viewfinder + Chronometer + Rombo Carmesí** (`ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, `ic_splash_japt_dark.xml`, `ic_splash_japt_light.xml`) con fondo Carbon Matte + micro-retícula suiza `#27272A`.
- **Geometría:** `CardRadius = 4.dp`, `ControlRadius = 4.dp`, `BadgeRadius = 2.dp`, `BorderWidth = 1.dp`. Cero píldoras ni `CircleShape`.
