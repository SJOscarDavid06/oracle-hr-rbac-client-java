# Guía de Diseño y Tema Visual (UI Theme)

Esta especificación define el sistema visual para **Oracle HR RBAC Client (Java)**, diseñado bajo una estética corporativa sobria con alto contraste para optimizar la legibilidad de tablas de datos y capturas de pantalla técnicas.

---

## 1. Paleta de Colores

### Superficies y Fondos
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `--bg-canvas` | `#F8FAFC` | Fondo principal del área de trabajo |
| `--bg-surface` | `#FFFFFF` | Tarjetas de formularios, contenedores y tablas |
| `--bg-sidebar` | `#0F172A` | Barra lateral de navegación principal |
| `--bg-table-header` | `#F1F5F9` | Encabezados de columnas en tablas |
| `--border-subtle` | `#E2E8F0` | Bordes de tarjetas, separadores e inputs |

### Acentos y Acciones
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `--color-primary` | `#C74634` | Botones de acción principal (*Guardar*, *Filtrar*) e indicador activo |
| `--color-primary-hover` | `#A93828` | Estado *hover* de botones primarios |
| `--color-secondary` | `#0284C7` | Enlaces, etiquetas técnicas e íconos informativos |

### Tipografía
| Token | Hex | Uso |
| :--- | :--- | :--- |
| `--text-primary` | `#1E293B` | Títulos, datos de celdas y texto principal |
| `--text-secondary` | `#64748B` | Subtítulos, placeholders y encabezados de tabla |
| `--text-inverse` | `#F8FAFC` | Texto sobre barra lateral oscura y botones primarios |

### Estados y Validación
| Token | Fondo (Hex) | Texto (Hex) | Uso |
| :--- | :--- | :--- | :--- |
| `--status-success` | `#DCFCE7` | `#166534` | Badge de sesión activa (`USER: APP_HR_USER`) y confirmaciones |
| `--status-error` | `#FEE2E2` | `#991B1B` | Alertas de permisos (`ORA-01031`), errores SQL o validación |

---

## 2. Arquitectura del Layout

La ventana principal (`1200x760 px` recomendada) se divide en tres áreas fijas:

```text
+-----------------------+-------------------------------------------------------+
|                       |  Header: Título del Escenario      [ Sesión / SQL ]   |
|   HR Manager          +-------------------------------------------------------+
|   Oracle • JDBC       |                                                       |
|                       |  +-------------------------------------------------+  |
|  > Escenario 1        |  |  Tarjeta Superior: Filtros / Formulario         |  |
|    Escenario 2        |  +-------------------------------------------------+  |
|    Escenario 3        |                                                       |
|    Escenario 4        |  +-------------------------------------------------+  |
|    Escenario 5        |  |  Tarjeta Inferior: Tabla de Resultados SQL      |  |
|                       |  |                                                 |  |
|                       |  |                                                 |  |
|  [● APP_HR_USER ]     |  +-------------------------------------------------+  |
+-----------------------+-------------------------------------------------------+
```

1. **Sidebar Izquierdo (`220 px`):**
   * Logotipo/título de la aplicación en la parte superior.
   * Botones de navegación directa a los 5 escenarios funcionales.
   * **Indicador fijo inferior:** Píldora verde mostrando el usuario autenticado obtenido dinámicamente con `SELECT USER FROM dual`.
2. **Header Superior (`56 px`):**
   * Título descriptivo del escenario activo y botón secundario para inspeccionar la cadena de conexión o la consulta SQL ejecutada.
3. **Área de Contenido (`#F8FAFC`, padding `20 px`):**
   * **Tarjeta Superior:** Formulario de captura (con opción explícita `-- Sin asignar (NULL) --` para departamento y manager en el alta) o barra de filtros dinámicos.
   * **Tarjeta Inferior:** `JTable` / `TableView` con filas alternadas, cifras monetarias alineadas a la derecha y contador de registros al pie.

---

## 3. Tipografía y Espaciado

* **Familia tipográfica:** `Segoe UI` (Windows), `SF Pro Text` (macOS), `Inter` / `Roboto` (Linux).
* **Jerarquía de tamaños:**
  * Título de sección: `18 px` (SemiBold)
  * Subtítulos y etiquetas de formulario: `13 px` (Medium)
  * Celdas de tabla e inputs: `13 px` – `14 px` (Regular)
  * Consultas SQL / Monospace: `JetBrains Mono` o `Consolas`, `12 px`
* **Bordes y radios:** `8 px` en tarjetas, `6 px` en botones e inputs.

---

## 4. Implementación Rápida en Java

### Opción A: Java Swing con FlatLaf
Agregar `com.formdev:flatlaf` al proyecto e inicializar antes de crear el `JFrame`:

```java
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.UIManager;
import java.awt.Color;

public class ThemeConfig {
    public static void setup() {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 6);
        UIManager.put("Component.arc", 6);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("Component.focusColor", Color.decode("#0284C7"));
        UIManager.put("Table.selectionBackground", Color.decode("#E0F2FE"));
        UIManager.put("Table.selectionForeground", Color.decode("#0F172A"));
    }
}
```

### Opción B: JavaFX (`theme.css`)
```css
.root {
    -fx-base: #F8FAFC;
    -fx-background-color: #F8FAFC;
    -fx-font-family: "Segoe UI", "Inter", sans-serif;
    -fx-font-size: 13px;
}

.sidebar {
    -fx-background-color: #0F172A;
    -fx-padding: 16px;
}

.card {
    -fx-background-color: #FFFFFF;
    -fx-border-color: #E2E8F0;
    -fx-border-radius: 8px;
    -fx-background-radius: 8px;
    -fx-padding: 16px;
}

.button-primary {
    -fx-background-color: #C74634;
    -fx-text-fill: #FFFFFF;
    -fx-font-weight: bold;
    -fx-background-radius: 6px;
    -fx-cursor: hand;
}

.button-primary:hover {
    -fx-background-color: #A93828;
}

.badge-user {
    -fx-background-color: #DCFCE7;
    -fx-text-fill: #166534;
    -fx-font-weight: bold;
    -fx-padding: 6px 10px;
    -fx-background-radius: 12px;
}
```