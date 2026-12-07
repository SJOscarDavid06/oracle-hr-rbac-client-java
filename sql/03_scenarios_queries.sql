-- ============================================================================
-- ESCENARIO 1: Listado de empleados con su departamento y ciudad
-- ============================================================================
-- Objetivo: Mostrar cada empleado junto con el nombre de su departamento y la
-- ciudad donde está ubicado.
--
-- Cómo funciona:
--   - e.first_name || ' ' || e.last_name: Concatena nombre y apellido en Oracle.
--   - NVL(l.city, 'Sin ciudad asignada'): Si la ciudad es NULL (por ejemplo,
--     el empleado no tiene departamento o el departamento no tiene ubicación),
--     muestra el texto alternativo 'Sin ciudad asignada'.
--   - LEFT JOIN HR.DEPARTMENTS d: Une con departamentos conservando empleados
--     que no tengan department_id asignado.
--   - LEFT JOIN HR.LOCATIONS l: Une con ubicaciones conservando las filas
--     aunque el departamento no tenga location_id.
SELECT e.first_name || ' ' || e.last_name AS EMPLEADO,
       d.department_name AS DEPARTAMENTO,
       NVL(l.city, 'Sin ciudad asignada') AS CIUDAD
  FROM HR.EMPLOYEES e
  LEFT JOIN HR.DEPARTMENTS d ON e.department_id = d.department_id
  LEFT JOIN HR.LOCATIONS l ON d.location_id = l.location_id;

-- ============================================================================
-- ESCENARIO 2: Alta de un nuevo empleado (INSERT parametrizado)
-- ============================================================================
-- Objetivo: Insertar un registro en HR.EMPLOYEES desde Java (PreparedStatement).
--
-- Cómo funciona:
--   - Cada '?' es un marcador de parámetro posicional que el código Java
--     rellena de forma segura en el orden listado (evita inyección SQL).
INSERT INTO HR.EMPLOYEES (
    employee_id, first_name, last_name, email, phone_number, hire_date,
    job_id, salary, commission_pct, manager_id, department_id
) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ============================================================================
-- ESCENARIO 3: Relación empleado -> jefe (Self-Join)
-- ============================================================================
-- Objetivo: Mostrar cada empleado junto con el nombre de su jefe directo.
--
-- Cómo funciona:
--   - Self-Join (auto-unión): Se consulta la tabla HR.EMPLOYEES dos veces con
--     distintos alias: 'e' representa al empleado y 'm' representa al jefe.
--   - LEFT JOIN HR.EMPLOYEES m ON m.employee_id = e.manager_id: Busca al jefe
--     comparando el manager_id del empleado con el employee_id del jefe. Al
--     usar LEFT JOIN, empleados sin jefe (manager_id IS NULL) no se pierden.
--   - NVL(..., 'Sin jefe asignado'): Reemplaza NULL cuando el empleado no
--     tiene jefe asignado.
--   - ORDER BY e.employee_id: Ordena el resultado por ID de empleado.
SELECT e.employee_id AS ID_EMPLEADO,
       e.first_name || ' ' || e.last_name AS EMPLEADO,
       e.job_id AS PUESTO,
       e.manager_id AS ID_JEFE,
       NVL(m.first_name || ' ' || m.last_name, 'Sin jefe asignado') AS JEFE
  FROM HR.EMPLOYEES e
  LEFT JOIN HR.EMPLOYEES m ON m.employee_id = e.manager_id
 ORDER BY e.employee_id;

-- ============================================================================
-- ESCENARIO 4: Reporte de empleados con antigüedad y filtros dinámicos
-- ============================================================================
-- Objetivo: Generar un reporte detallado por empleado con departamento,
-- ciudad, jefe, salario y meses de antigüedad, permitiendo filtros opcionales.
--
-- Cómo funciona:
--   - TRIM(first_name || ' ' || last_name): Une nombre y apellido y elimina
--     espacios en blanco sobrantes al inicio o al final.
--   - GREATEST(TRUNC(MONTHS_BETWEEN(TRUNC(SYSDATE), e.hire_date)), 0):
--       1. TRUNC(SYSDATE): Obtiene la fecha actual sin componente de hora.
--       2. MONTHS_BETWEEN(...): Calcula los meses transcurridos desde hire_date.
--       3. TRUNC(...): Descarta decimales para dejar meses enteros completos.
--       4. GREATEST(..., 0): Garantiza que nunca sea menor que 0 (por si hay
--          fechas de contratación futuras).
--   - Tres LEFT JOIN: Traen departamento, ciudad y jefe sin excluir empleados
--     a los que les falte alguno de estos datos.
--   - WHERE 1 = 1 + AND ... = ?: Patrón común para filtros dinámicos; 1 = 1
--     siempre es verdadero y permite encadenar condiciones opcionales con AND.
--   - ORDER BY e.last_name, e.first_name: Orden alfabético por apellido y nombre.
SELECT TRIM(e.first_name || ' ' || e.last_name) AS employee,
       d.department_name,
       l.city,
       TRIM(m.first_name || ' ' || m.last_name) AS manager,
       e.salary,
       GREATEST(TRUNC(MONTHS_BETWEEN(TRUNC(SYSDATE), e.hire_date)), 0) AS seniority_months
FROM HR.EMPLOYEES e
         LEFT JOIN HR.DEPARTMENTS d ON d.department_id = e.department_id
         LEFT JOIN HR.LOCATIONS l ON l.location_id = d.location_id
         LEFT JOIN HR.EMPLOYEES m ON m.employee_id = e.manager_id
WHERE 1 = 1
  AND e.department_id = ?   -- Filtro opcional por departamento
  AND l.city = ?            -- Filtro opcional por ciudad
  AND e.salary >= ?         -- Filtro opcional por salario mínimo
  AND e.salary <= ?         -- Filtro opcional por salario máximo
ORDER BY e.last_name, e.first_name;

-- ============================================================================
-- ESCENARIO 5: Analítica de equipos por jefe (Subconsulta en FROM + LISTAGG)
-- ============================================================================
-- Objetivo: Por cada jefe (manager), calcular el tamaño de su equipo, el
-- salario promedio, el salario máximo del equipo y listar el nombre de quién(es)
-- ganan ese salario máximo.
--
-- ¿Cómo funciona la subconsulta en el FROM (inline view)?
--   En lugar de usar un bloque WITH, la subconsulta dentro de "FROM (...) t"
--   actúa como una tabla derivada (temporal) con alias "t" que solo existe
--   durante la ejecución de esta consulta.
--   Primero resumimos las métricas por equipo en la subconsulta "t", y luego
--   el SELECT principal usa "t" como si fuera una tabla normal para cruzarla
--   con HR.EMPLOYEES.
--
-- Paso 1 (subconsulta interna "t"):
--   - WHERE manager_id IS NOT NULL: Excluye empleados sin jefe.
--   - GROUP BY manager_id: Agrupa a los empleados por su jefe para obtener
--     una fila por cada equipo.
--   - COUNT(*): Cuenta cuántos empleados tiene ese jefe (team_size).
--   - AVG(salary): Calcula el salario promedio del equipo (average_salary).
--   - MAX(salary): Obtiene el salario más alto del equipo (top_salary).
--   - HAVING 1 = 1 ...: A diferencia de WHERE (que filtra filas individuales
--     antes de agrupar), HAVING filtra los grupos DESPUÉS del GROUP BY,
--     permitiendo filtrar por funciones agregadas como COUNT(*) y AVG(salary).
--
-- Paso 2 (SELECT principal usando "t"):
--   - FROM (...) t: Parte de la tabla derivada recién calculada.
--   - JOIN HR.EMPLOYEES m ON m.employee_id = t.manager_id: Obtiene los datos
--     personales del jefe (nombre y apellido) usando su ID.
--   - LEFT JOIN HR.EMPLOYEES e ON e.manager_id = t.manager_id AND e.salary = t.top_salary:
--     Busca dentro del equipo qué empleado(s) ganan exactamente el salario
--     máximo (t.top_salary). Si hay empate, traerá varias filas de 'e'.
--   - ROUND(t.average_salary, 2): Redondea el salario promedio a 2 decimales.
--   - LISTAGG(TRIM(e.first_name || ' ' || e.last_name), ', ')
--     WITHIN GROUP (ORDER BY e.last_name, e.first_name):
--     Si varios empleados empatan con el salario máximo, LISTAGG los concatena
--     en una sola cadena separados por coma (', '), ordenados alfabéticamente.
--   - GROUP BY m.employee_id, ...: Como LISTAGG es una función de agregación
--     (agrupa los posibles empleados empatados 'e' en una sola fila por jefe),
--     Oracle exige incluir en el GROUP BY todas las demás columnas del SELECT.
SELECT m.employee_id,
       TRIM(m.first_name || ' ' || m.last_name) AS manager,
       t.team_size,
       ROUND(t.average_salary, 2) AS average_salary,
       LISTAGG(TRIM(e.first_name || ' ' || e.last_name), ', ')
               WITHIN GROUP (ORDER BY e.last_name, e.first_name) AS top_paid,
       t.top_salary
FROM (
    SELECT manager_id,
           COUNT(*) AS team_size,
           AVG(salary) AS average_salary,
           MAX(salary) AS top_salary
    FROM HR.EMPLOYEES
    WHERE manager_id IS NOT NULL
    GROUP BY manager_id
    HAVING 1 = 1
       AND COUNT(*) >= ?     -- Filtro opcional: cantidad mínima de empleados
       AND AVG(salary) >= ?  -- Filtro opcional: salario promedio mínimo
) t
         JOIN HR.EMPLOYEES m ON m.employee_id = t.manager_id
         LEFT JOIN HR.EMPLOYEES e ON e.manager_id = t.manager_id AND e.salary = t.top_salary
GROUP BY m.employee_id, m.first_name, m.last_name,
         t.team_size, t.average_salary, t.top_salary