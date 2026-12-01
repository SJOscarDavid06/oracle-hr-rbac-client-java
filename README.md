# Oracle HR RBAC Client (Java)

Aplicación cliente-servidor desarrollada en **Java** que se conecta a **Oracle Database** aplicando el principio de mínimo privilegio (*Least Privilege* / enfoque **RBAC**). En lugar de utilizar cuentas administrativas (`SYS`, `SYSTEM`) o conectarse directamente como el propietario del esquema (`HR`), el sistema opera mediante un usuario personalizado con permisos explícitos asignados mediante sentencias `GRANT`.

---

## Tabla de Contenidos
1. [Arquitectura y Seguridad](#arquitectura-y-seguridad)
2. [Estructura del Proyecto](#estructura-del-proyecto)
3. [Configuración de Base de Datos (Oracle)](#configuración-de-base-de-datos-oracle)
4. [Escenarios Implementados](#escenarios-implementados)
5. [Requisitos y Ejecución](#requisitos-y-ejecución)
6. [Equipo de Desarrollo](#equipo-de-desarrollo)

---

## Arquitectura y Seguridad

* **Motor de Base de Datos:** Oracle Database (Esquema de recursos humanos `HR`).
* **Lenguaje / Driver:** Java + JDBC (`ojdbc`).
* **Modelo de Acceso:**
  * Restricción estricta contra el uso de `SYS`, `SYSTEM` o conexión directa con `HR`.
  * Usuario dedicado de aplicación (`app_hr_user`) con privilegios granulares (`CREATE SESSION`, `SELECT`, `INSERT` y uso de secuencias necesarias) únicamente sobre las entidades requeridas.
  * Validación activa de sesión desde la aplicación mediante `SELECT USER FROM dual`.

---

## Estructura del Proyecto

```text
oracle-hr-rbac-client-java/
├── sql/
│   ├── 01_create_user_and_grants.sql   # Creación del usuario y asignación de privilegios
│   ├── 02_verify_session.sql           # Validación de usuario activo y permisos
│   └── 03_scenarios_queries.sql        # Consultas SQL de los escenarios funcionales
├── src/
│   └── ...                             # Código fuente Java (Conexión JDBC, DAOs y Vistas)
├── docs/
│   ├── evidencias/                     # Capturas de SQL*Plus/SQL Developer y de la app
│   └── reporte_proyecto.pdf            # Documentación técnica completa
└── README.md
```

---

## Configuración de Base de Datos (Oracle)

Antes de ejecutar la aplicación Java, un administrador debe crear el usuario personalizado y otorgar los privilegios mínimos sobre el esquema `HR`:

```sql
-- 1. Creación del usuario personalizado
CREATE USER app_hr_user IDENTIFIED BY "TuPasswordSeguro123";

-- 2. Privilegio de conexión
GRANT CREATE SESSION TO app_hr_user;

-- 3. Privilegios sobre tablas del esquema HR
GRANT SELECT ON hr.employees TO app_hr_user;
GRANT SELECT ON hr.departments TO app_hr_user;
GRANT SELECT ON hr.locations TO app_hr_user;
GRANT INSERT ON hr.employees TO app_hr_user;

-- 4. Privilegio sobre secuencia (si aplica para altas de empleados)
GRANT SELECT ON hr.employees_seq TO app_hr_user;
```

> **Nota:** Para verificar la identidad de la sesión activa desde el cliente, se ejecuta `SELECT USER FROM dual;` confirmando que el resultado corresponde al usuario personalizado.

---

## Escenarios Implementados

1. **Empleados y ciudad de trabajo:** Consulta relacional que vincula empleados con sus departamentos y ubicaciones para mostrar la ciudad donde laboran.
2. **Inserción de nuevos empleados:** Alta de registros en `HR.EMPLOYEES` permitiendo asignar o dejar sin asignar (`NULL`) tanto el departamento como el manager al momento del registro.
3. **Empleados y su manager:** Auto-relación (*Self-Join*) sobre la tabla `EMPLOYEES` para desplegar cada colaborador junto con el nombre completo de su jefe directo.
4. **Reporte dinámico de empleados con filtros múltiples:** Visualización de departamento, ciudad, manager, salario y antigüedad, con filtrado combinado por departamento, ciudad, salario mínimo y salario máximo.
5. **Reporte de managers y desempeño organizacional:** Agregación por manager mostrando cantidad de empleados a cargo, salario promedio del equipo y empleado mejor pagado, con filtros por cantidad mínima de empleados y salario promedio mínimo.

---

## Requisitos y Ejecución

* **Java JDK:** 11 o superior.
* **Driver JDBC:** `ojdbc8.jar` o `ojdbc11.jar` añadido al *classpath* del proyecto.
* **Oracle Database:** Instancia activa con el esquema `HR` desbloqueado.

### Pasos para ejecutar
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/tu-usuario/oracle-hr-rbac-client-java.git
   cd oracle-hr-rbac-client-java
   ```
2. Ejecutar los scripts de la carpeta `/sql` en tu instancia de Oracle para habilitar el usuario personalizado.
3. Configurar la cadena de conexión JDBC en la clase de conexión (`jdbc:oracle:thin:@//localhost:1521/XEPDB1` o tu servicio correspondiente) usando el usuario personalizado.
4. Compilar y ejecutar la clase principal desde tu IDE favorito (IntelliJ IDEA, Eclipse, NetBeans) o consola.

---

## Equipo de Desarrollo

* **Integrante 1:** Gestión de usuarios, privilegios de lectura/sesión y consultas relacionales base.
* **Integrante 2:** Privilegios de escritura (`INSERT`), flujo de alta de empleados y reporte dinámico con filtros.
* **Integrante 3:** Auditoría de restricciones de acceso, reporte analítico de managers y consolidación documental.
