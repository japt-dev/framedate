# DESIGN.md — JAPT. Personal Brand & UI System

> **Identidad:** Ingeniería industrial suiza minimalista para Jorge Pulido (`japt.dev` / `@pulido.dev`).
> **Principio rector:** Rigor arquitectónico, alto contraste, retículas limpias y uso quirúrgico del rojo carmesí (5–10 % máximo).

---

## 1. Tokens de Color

### Modo Oscuro (Principal — Web & Apps)
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `--bg-canvas` | `#0C0C0E` | Fondo base (Carbon Matte) |
| `--bg-surface-1` | `#141417` | Tarjetas, paneles, sidebars |
| `--bg-surface-2` | `#1C1C20` | Estados hover, inputs, modales |
| `--border-grid` | `#27272A` | Retículas suizas y divisores (`1px solid`) |
| `--text-primary` | `#F4F4F5` | Títulos, texto principal, trazos del isotipo |
| `--text-secondary` | `#A1A1AA` | Metadatos, etiquetas, descripciones |
| `--accent-crimson` | `#DC2626` | Núcleo del isotipo, punto de `JAPT.`, prefijos `//`, indicadores activos |

### Modo Claro (Docs, PDFs & Modo Claro)
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `--bg-light-canvas` | `#F4F4F5` | Fondo base (`#F8F8FA` opcional en presentaciones) |
| `--bg-light-surface` | `#FFFFFF` | Tarjetas y contenedores |
| `--border-light` | `#D4D4D8` | Líneas divisorias (`1px solid`) |
| `--text-light-primary` | `#0C0C0E` | Títulos, texto principal, trazos del isotipo |
| `--text-light-secondary` | `#52525B` | Texto secundario |

---

## 2. Tipografía

| Rol | Familia | Peso | Uso |
| :--- | :--- | :--- | :--- |
| **Headings & Wordmark** | `Space Grotesk` | `700` | Títulos, encabezados y wordmark **`JAPT.`** (punto cuadrado en `#DC2626`) |
| **Body** | `Inter` | `400` / `500` | Párrafos, interfaz general, formularios |
| **Technical / Metadata** | `JetBrains Mono` | `500` | Prefijos (`01 //`), estados (`LIVE`), rutas, fechas EXIF, código, `japt.dev` |

---

## 3. Reglas de Interfaz (Portfolio y Aplicaciones)

* **Botones primarios en apps:** Usar contraste monocromático (`#F4F4F5` fondo con texto `#0C0C0E` en dark mode). **Nunca** usar `#DC2626` para botones primarios de acción para evitar conflictos visuales con errores o acciones destructivas.
* **Geometría:** Retículas modulares suizas con bordes `1px solid #27272A`, radios mínimos (`0px`–`2px`, máximo `4px` en inputs/botones de apps diarias) y espacio negativo generoso.
* **Arquitectura de apps:** Cada aplicación hereda el chasis base (superficies, tipografía y retícula) y puede incluir la firma discreta `by JAPT.` o el prefijo `JAPT // [APP]`.
* **Handles:** Usar `JAPT.` y el isotipo **JP Eje Compartido** como sistema visual de marca; mantener `@pulido.dev` únicamente como handle social personal.

---

## 4. Isotipo Oficial (`01 // JP Eje Compartido`)

### SVG Estático (Dark Mode)
*(Para Light Mode, cambiar `stroke="#F4F4F5"` a `stroke="#0C0C0E"`).*

```svg
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" fill="none">
  <g stroke="#F4F4F5" stroke-width="9" stroke-linecap="butt" stroke-linejoin="miter">
    <path d="M 50 18 L 50 82" />
    <path d="M 50 82 L 24 82 L 24 64" />
    <path d="M 50 18 L 76 18 L 76 52 L 50 52" />
  </g>
  <polygon points="50,43.58 58.42,52 50,60.42 41.58,52" fill="#DC2626" />
</svg>
```

### Curva de Animación Mecánica
* `cubic-bezier(0.22, 1, 0.36, 1)` (mecánica, cero rebote elástico).
* Secuencia: `01 // SPINE` (0–550 ms) → `02 // J + P` (520–1100 ms) → `03 // AI CORE` (1100–1650 ms).

---

## 5. Estados de IA y Favicons en Aplicaciones
* **Navbar / Hover:** La estructura J+P permanece fija; únicamente el rombo carmesí gira mecánicamente 90°.
* **AI Thinking / Inferencia:** La arquitectura J+P se mantiene inmóvil; únicamente el núcleo rojo ejecuta un pulso rítmico y contenido.
* **Favicons & App Icons:** Usar exclusivamente el isotipo sin wordmark para `16px`, `32px` y `48px` en web y para íconos iOS/Android en versiones Dark (`#0C0C0E` fondo) y Light (`#F4F4F5` / `#FFFFFF` fondo).

---

## 6. Prohibiciones (Don'ts)
* No usar brillos neón (glows), degradados llamativos, biseles 3D ni estética gamer/esports.
* No saturar pantallas con fondos rojos (`#DC2626` es estrictamente acento).
* No usar clichés de código (`< />`) ni estrellas curvas genéricas de IA (`✦`) en lugar del rombo central.
* No usar animaciones con rebote elástico (`spring`/`bounce`).

---

## 7. App Overrides — FrameDate (`dev.japt.framedate`)

* **Identidad de producto:** `JAPT // FRAMEDATE` — wordmark **`FRAMEDATE.`** con punto cuadrado `#DC2626`.
* **Tema por defecto:** **JAPT Swiss** (Dark Carbon Matte `#0C0C0E` o AMOLED `#000000` opcional; Light `#F4F4F5`).
* **Material You opcional:** Disponible como toggle en *Ajustes → Apariencia* (`useDynamicColor = false` por defecto para preservar la identidad de marca en primer arranque y Play Store).
* **Mapeo Compose (`Theme.kt`):**
  * `primary = #F4F4F5` / `onPrimary = #0C0C0E` (Dark) · `primary = #0C0C0E` / `onPrimary = #F4F4F5` (Light).
  * `surfaceContainerLow = #141417`, `surfaceContainerHigh = #1C1C20`, `outlineVariant = #27272A`.
  * `JaptCrimson = #DC2626` usado exclusivamente en: punto del wordmark, núcleo del isotipo `ic_japt_mark`, prefijos `01 //`, indicador activo y alertas del filtro `Revisar`.
  * `Shapes`: tarjetas, botones e inputs en `RoundedCornerShape(4.dp)` con `BorderStroke(1.dp, outlineVariant)`; badges técnicos en `RoundedCornerShape(2.dp)`.
  * `JetBrains Mono`: obligatorio para timestamps EXIF/MP4 (`15/06/2025 09:00:00`), offsets (`UTC-06:00`), rutas (`/DCIM/Camera`), badges de formato (`JPG`, `MP4`, `DNG`) y coordenadas GPS.
