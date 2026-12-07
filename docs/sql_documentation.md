# Documentación SQL del Proyecto — Oracle HR RBAC Client

Este documento explica cómo funciona toda la capa SQL del proyecto (seguridad, permisos RBAC, scripts de base de datos y consultas ejecutadas desde Java) e indica **en qué archivo y líneas exactas** se encuentra cada consulta para resolver los 5 escenarios.

---

## 1. Modelo de Seguridad y Control de Acceso (RBAC)

La aplicación no se conecta como `SYS`, `SYSTEM` ni como el propietario del esquema (`HR`). Opera mediante un usuario dedicado (`app_client`) con privilegios mínimos explícitos:

| Script | Propósito | Ubicación |
| :--- | :--- | :--- |
| Creación de usuario y `GRANT`s | Crea `app_client` y otorga `CREATE SESSION`, `SELECT` en `HR.EMPLOYEES`, `HR.DEPARTMENTS`, `HR.LOCATIONS`, `HR.JOBS`, `HR.EMPLOYEES_SEQ` e `INSERT` en `HR.EMPLOYEES`. | [01_create_user_and_grants.sql](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/sql/01_create_user_and_grants.sql) |
| Verificación de sesión y permisos | Valida el usuario activo (`SELECT USER FROM DUAL`, `SYS_CONTEXT`), sus privilegios de sistema (`user_sys_privs`) y sus privilegios sobre objetos de `HR` (`user_tab_privs`). | [02_verify_session.sql](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/sql/02_verify_session.sql) |

---

## 2. Dónde están las consultas de cada escenario

Las consultas SQL se encuentran en dos lugares:
1. **Scripts de referencia SQL:** [03_scenarios_queries.sql](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/sql/03_scenarios_queries.sql) (contiene los escenarios 1, 2 y 3).
2. **Capa DAO en Java (las que ejecuta realmente la aplicación):**
   - [EmployeeDao.java](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/EmployeeDao.java) → Escenarios 1, 2 y 3.
   - [ReportDao.java](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/ReportDao.java) → Escenarios 4 y 5.
   - [CatalogDao.java](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/CatalogDao.java) → Catálogos para listas desplegables (`jobs`, `departments`, `managers`, `cities`).

### Tabla resumen de ubicaciones

| Escenario | Descripción | Archivo SQL | Clase y constante/método Java |
| :--- | :--- | :--- | :--- |
| **Escenario 1** | Empleados, departamento y ciudad | [03_scenarios_queries.sql#L1-L7](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/sql/03_scenarios_queries.sql#L1-L7) | [EmployeeDao.java#L20-L27](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/EmployeeDao.java#L20-L27) (`EMPLOYEES_CITY_SQL`) |
| **Escenario 2** | Alta de empleados (`INSERT`) | [03_scenarios_queries.sql#L9-L13](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/sql/03_scenarios_queries.sql#L9-L13) | [EmployeeDao.java#L46-L113](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/EmployeeDao.java#L46-L113) (`INSERT_SQL`, `NEXT_ID_SQL`, `EMAIL_COUNT_SQL`, `insert()`) |
| **Escenario 3** | Empleados y su manager (*Self-Join*) | [03_scenarios_queries.sql#L15-L23](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/sql/03_scenarios_queries.sql#L15-L23) | [EmployeeDao.java#L29-L38](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/EmployeeDao.java#L29-L38) (`EMPLOYEES_MANAGER_SQL`) |
| **Escenario 4** | Reporte dinámico con filtros | — | [ReportDao.java#L27-L47](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/ReportDao.java#L27-L47) (`employeeReportQuery()`) |
| **Escenario 5** | Reporte analítico de managers | — | [ReportDao.java#L49-L80](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/ReportDao.java#L49-L80) (`managerReportQuery()`) |

---

## 3. Cómo funciona el SQL de cada escenario

### Escenario 1 — Empleados y ciudad de trabajo
* **Ubicación:** `EmployeeDao.EMPLOYEES_CITY_SQL` ([EmployeeDao.java#L20-L27](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/EmployeeDao.java#L20-L27)) y [03_scenarios_queries.sql#L1-L7](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/sql/03_scenarios_queries.sql#L1-L7).
* **Cómo funciona:** Une `HR.EMPLOYEES` con `HR.DEPARTMENTS` y `HR.LOCATIONS` usando `LEFT JOIN` para no excluir empleados sin departamento asignado. Si no tienen ubicación, `NVL(l.city, 'Sin ciudad asignada')` muestra un texto por defecto.

### Escenario 2 — Inserción de nuevos empleados
* **Ubicación:** `EmployeeDao.insert(NewEmployee)` ([EmployeeDao.java#L80-L113](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/EmployeeDao.java#L80-L113)) y [03_scenarios_queries.sql#L9-L13](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/sql/03_scenarios_queries.sql#L9-L13).
* **Cómo funciona (flujo transaccional):**
  1. Desactiva *auto-commit* (`connection.setAutoCommit(false)`).
  2. Verifica que el correo no exista con `EMAIL_COUNT_SQL` (`WHERE UPPER(email) = UPPER(?)`).
  3. Obtiene el siguiente ID con la secuencia `HR.EMPLOYEES_SEQ.NEXTVAL` (`NEXT_ID_SQL`).
  4. Ejecuta `INSERT_SQL` usando `PreparedStatement`. Para `manager_id` y `department_id` usa `statement.setObject(..., Types.NUMERIC)` para permitir `NULL` cuando no se asignan.
  5. Confirma con `commit()` o revierte con `rollback()` si ocurre algún error.
* **Consultas auxiliares:** `LIST_SQL` ([EmployeeDao.java#L40-L44](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/EmployeeDao.java#L40-L44)) refresca la tabla de empleados ordenados de forma descendente por `employee_id`.

### Escenario 3 — Empleados y su manager (*Self-Join*)
* **Ubicación:** `EmployeeDao.EMPLOYEES_MANAGER_SQL` ([EmployeeDao.java#L29-L38](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/EmployeeDao.java#L29-L38)) y [03_scenarios_queries.sql#L15-L23](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/sql/03_scenarios_queries.sql#L15-L23).
* **Cómo funciona:** Hace un *Self-Join* (`LEFT JOIN HR.EMPLOYEES m ON m.employee_id = e.manager_id`) sobre la misma tabla `HR.EMPLOYEES`. Si un empleado no tiene jefe (`manager_id IS NULL`), `NVL` devuelve `'Sin jefe asignado'`.

### Escenario 4 — Reporte dinámico de empleados con filtros
* **Ubicación:** `ReportDao.employeeReportQuery(ReportFilter)` ([ReportDao.java#L27-L47](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/ReportDao.java#L27-L47)).
* **Cómo funciona:**
  * Une `EMPLOYEES` (`e`), `DEPARTMENTS` (`d`), `LOCATIONS` (`l`) y `EMPLOYEES` (`m`) con `LEFT JOIN`.
  * Calcula la antigüedad en meses con `GREATEST(TRUNC(MONTHS_BETWEEN(TRUNC(SYSDATE), e.hire_date)), 0)`.
  * Usa `WHERE 1 = 1` y agrega condiciones opcionales (`department_id`, `city`, `salary >= ?`, `salary <= ?`) mediante `addCondition(...)`, pasando siempre los valores como parámetros `?` para evitar inyección SQL.

### Escenario 5 — Reporte analítico de managers
* **Ubicación:** `ReportDao.managerReportQuery(ManagerFilter)` ([ReportDao.java#L49-L80](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/ReportDao.java#L49-L80)).
* **Cómo funciona:**
  * Usa una CTE (`WITH team AS (...)`) que agrupa por `manager_id` para calcular `COUNT(*)` (`team_size`), `AVG(salary)` y `MAX(salary)` (`top_salary`), aplicando filtros opcionales en `HAVING 1 = 1` (`COUNT(*) >= ?`, `AVG(salary) >= ?`).
  * En la consulta principal hace `JOIN` con `HR.EMPLOYEES m` (datos del manager) y `LEFT JOIN` con `HR.EMPLOYEES e` donde `e.salary = t.top_salary` para concatenar con `LISTAGG(...)` a los empleados mejor pagados de cada equipo.

---

## 4. Consultas de Catálogos (Listas Desplegables)

Definidas en [CatalogDao.java](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/CatalogDao.java):
* `JOBS_SQL` ([líneas 14-17](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/CatalogDao.java#L14-L17)): Lista puestos de `HR.JOBS`.
* `DEPARTMENTS_SQL` ([líneas 19-22](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/CatalogDao.java#L19-L22)): Lista departamentos de `HR.DEPARTMENTS`.
* `MANAGERS_SQL` ([líneas 24-27](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/CatalogDao.java#L24-L27)): Lista empleados de `HR.EMPLOYEES` elegibles como managers.
* `CITIES_SQL` ([líneas 29-33](file:///c:/Users/sjosc/IdeaProjects/oracle-hr-rbac-client-java/src/dao/CatalogDao.java#L29-L33)): Lista ciudades distintas con departamentos asignados (`HR.LOCATIONS` + `HR.DEPARTMENTS`).
