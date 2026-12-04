# Guía de Diseño y Tema Visual (UI Theme)

Esta especificación define el sistema visual para **Oracle HR RBAC Client (Java)**, diseñado bajo una estética corporativa sobria con alto contraste para optimizar la legibilidad de tablas de datos y capturas de pantalla técnicas.

---

## 1. Paleta de Colores

### Superficies y Fondos
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `--bg-canvas` | `#F4F1EC` | Fondo principal y pestaña activa |
| `--bg-surface` | `#FFFFFF` | Tarjetas de formularios, contenedores y tablas |
| `--bg-topbar` | `#134E4A` | Barra superior de navegación |
| `--bg-tab-hover` | `#1B655F` | Pestaña inactiva bajo el cursor |
| `--bg-badge` | `#0F3D3A` | Indicador de sesión |
| `--bg-table-header` | `#E3F0EE` | Encabezados de columnas en tablas |
| `--bg-table-alt` | `#FAF8F5` | Filas alternas |
| `--bg-selection` | `#C7E7E1` | Fila seleccionada |
| `--border-subtle` | `#DDD6CC` | Líneas de tabla e inputs |

### Acentos y Acciones
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `--color-primary` | `#0F766E` | Botón principal, contorno de botones secundarios y franja de tarjetas |
| `--color-primary-hover` | `#115E59` | Estado *hover* del botón principal |

### Tipografía
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `--text-primary` | `#292524` | Títulos, datos de celdas y texto principal |
| `--text-secondary` | `#78716C` | Subtítulos y contadores |
| `--text-on-topbar` | `#CCFBF1` | Pestañas inactivas |
| `--text-inverse` | `#FFFFFF` | Título de la aplicación y botón principal |

### Estados y Validación
| Token | Fondo (Hex) | Texto (Hex) | Uso |
| :--- | :--- | :--- | :--- |
| `--status-success` | `#DCFCE7` | `#166534` | Confirmaciones |
| `--status-error` | `#FEE2E2` | `#991B1B` | Alertas de permisos (`ORA-01031`), errores SQL o validación |

---

## 2. Arquitectura del Layout

La ventana principal (`1200x760 px` recomendada) se divide en tres áreas:

```text
+-------------------------------------------------------------------------------+
|  HR Manager  Oracle • JDBC • RBAC                      [ ● USER: APP_CLIENT ] |
|  [Employees & City] New Employee  Employees & Manager  Report  Analytics      |
+-------------------------------------------------------------------------------+
|  Título del Escenario                                  [ Inspect SQL/Session ]|
|  ▌+-------------------------------------------------------------------------+  |
|  ▌| Tarjeta Superior: Filtros / Formulario                                  |  |
|  ▌+-------------------------------------------------------------------------+  |
|   +-------------------------------------------------------------------------+  |
|   | Tarjeta Inferior: Tabla de Resultados SQL                               |  |
|   +-------------------------------------------------------------------------+  |
+-------------------------------------------------------------------------------+
```

1. **Barra superior:** nombre de la aplicación, indicador del usuario obtenido con `SELECT USER FROM dual` y una pestaña por escenario.
2. **Encabezado:** título del escenario activo (`22 px`) y botón para inspeccionar la consulta SQL.
3. **Área de contenido (`#F4F1EC`):**
   * **Tarjeta superior:** formulario o filtros, con una franja de `4 px` en el color principal.
   * **Tarjeta inferior:** `JTable` sin contorno, con filas alternas, cifras a la derecha y contador de registros.

El estilo se aplica desde `src/ui/UiTheme.java`; los mismos colores están en los archivos `.form`.

---

## 3. Tipografía y Espaciado

* **Familia tipográfica:** `Segoe UI` (Windows), `SF Pro Text` (macOS), `Inter` / `Roboto` (Linux).
* **Jerarquía de tamaños:**
  * Título de sección: `18 px` (SemiBold)
  * Subtítulos y etiquetas de formulario: `13 px` (Medium)
  * Celdas de tabla e inputs: `13 px` – `14 px` (Regular)
  * Consultas SQL / Monospace: `JetBrains Mono` o `Consolas`, `12 px`
* **Bordes y radios:** `8 px` en tarjetas, `6 px` en botones e inputs.
