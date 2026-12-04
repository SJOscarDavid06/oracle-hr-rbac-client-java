-- Escenario 1
SELECT e.first_name || ' ' || e.last_name AS EMPLEADO,
       d.department_name AS DEPARTAMENTO,
       NVL(l.city, 'Sin ciudad asignada') AS CIUDAD
  FROM HR.EMPLOYEES e
  LEFT JOIN HR.DEPARTMENTS d ON e.department_id = d.department_id
  LEFT JOIN HR.LOCATIONS l ON d.location_id = l.location_id;

-- Escenario 2
-- La aplicación comprueba primero que el correo no exista:
SELECT COUNT(*)
  FROM HR.EMPLOYEES
 WHERE UPPER(email) = UPPER(:email);

-- Obtiene el ID dentro de la misma conexión antes del INSERT:
SELECT HR.EMPLOYEES_SEQ.NEXTVAL
  FROM dual;

-- En la aplicación, :employee_id es el NEXTVAL anterior y los demás valores
-- se envían como parámetros JDBC. manager_id y department_id admiten NULL.
INSERT INTO HR.EMPLOYEES (
    employee_id, first_name, last_name, email, phone_number, hire_date,
    job_id, salary, commission_pct, manager_id, department_id
) VALUES (
    :employee_id, :first_name, :last_name, :email, :phone_number, :hire_date,
    :job_id, :salary, :commission_pct, :manager_id, :department_id
);

-- Consulta que refresca la tabla después del alta:
SELECT employee_id, first_name, last_name, email, phone_number, hire_date,
       job_id, salary, commission_pct, manager_id, department_id
  FROM HR.EMPLOYEES
 ORDER BY employee_id DESC;

-- Escenario 3
SELECT e.employee_id AS ID_EMPLEADO,
       e.first_name || ' ' || e.last_name AS EMPLEADO,
       e.job_id AS PUESTO,
       e.manager_id AS ID_JEFE,
       NVL(m.first_name || ' ' || m.last_name, 'Sin jefe asignado') AS JEFE
  FROM HR.EMPLOYEES e
  LEFT JOIN HR.EMPLOYEES m ON m.employee_id = e.manager_id
 ORDER BY e.employee_id;

-- Escenario 4
-- El DAO agrega solo las condiciones de los filtros seleccionados.
SELECT TRIM(e.first_name || ' ' || e.last_name) AS EMPLEADO,
       d.department_name AS DEPARTAMENTO,
       l.city AS CIUDAD,
       TRIM(m.first_name || ' ' || m.last_name) AS MANAGER,
       e.salary AS SALARIO,
       GREATEST(TRUNC(MONTHS_BETWEEN(TRUNC(SYSDATE), e.hire_date)), 0) AS ANTIGUEDAD_MESES
  FROM HR.EMPLOYEES e
  LEFT JOIN HR.DEPARTMENTS d ON d.department_id = e.department_id
  LEFT JOIN HR.LOCATIONS l ON l.location_id = d.location_id
  LEFT JOIN HR.EMPLOYEES m ON m.employee_id = e.manager_id
 WHERE 1 = 1
-- Para filtrar, agregar las condiciones requeridas con binds JDBC:
--   AND e.department_id = :department_id
--   AND l.city = :city
--   AND e.salary >= :min_salary
--   AND e.salary <= :max_salary
 ORDER BY e.last_name, e.first_name;

-- Escenario 5
-- Los mínimos se aplican al grupo (HAVING); el DAO agrega solo filtros elegidos.
WITH team AS (
    SELECT manager_id,
           COUNT(*) AS team_size,
           AVG(salary) AS average_salary,
           MAX(salary) AS top_salary
      FROM HR.EMPLOYEES
     WHERE manager_id IS NOT NULL
     GROUP BY manager_id
    HAVING 1 = 1
-- Para filtrar, agregar las condiciones requeridas con binds JDBC:
--      AND COUNT(*) >= :min_employees
--      AND AVG(salary) >= :min_average_salary
)
SELECT m.employee_id AS ID_MANAGER,
       TRIM(m.first_name || ' ' || m.last_name) AS MANAGER,
       t.team_size AS EMPLEADOS_A_CARGO,
       ROUND(t.average_salary, 2) AS SALARIO_PROMEDIO,
       LISTAGG(TRIM(e.first_name || ' ' || e.last_name), ', ')
           WITHIN GROUP (ORDER BY e.last_name, e.first_name) AS EMPLEADO_MEJOR_PAGADO,
       t.top_salary AS SALARIO_MAXIMO
  FROM team t
  JOIN HR.EMPLOYEES m ON m.employee_id = t.manager_id
  LEFT JOIN HR.EMPLOYEES e
    ON e.manager_id = t.manager_id
   AND e.salary = t.top_salary
 GROUP BY m.employee_id, m.first_name, m.last_name,
          t.team_size, t.average_salary, t.top_salary
 ORDER BY t.team_size DESC, m.last_name;