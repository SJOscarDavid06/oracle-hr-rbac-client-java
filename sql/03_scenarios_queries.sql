-- Escenario 1
SELECT e.first_name || ' ' || e.last_name AS EMPLEADO,
       d.department_name AS DEPARTAMENTO,
       NVL(l.city, 'Sin ciudad asignada') AS CIUDAD
  FROM HR.EMPLOYEES e
  LEFT JOIN HR.DEPARTMENTS d ON e.department_id = d.department_id
  LEFT JOIN HR.LOCATIONS l ON d.location_id = l.location_id;

-- Escenario 2
INSERT INTO HR.EMPLOYEES (
    employee_id, first_name, last_name, email, phone_number, hire_date,
    job_id, salary, commission_pct, manager_id, department_id
) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- Escenario 3
SELECT e.employee_id AS ID_EMPLEADO,
       e.first_name || ' ' || e.last_name AS EMPLEADO,
       e.job_id AS PUESTO,
       e.manager_id AS ID_JEFE,
       NVL(m.first_name || ' ' || m.last_name, 'Sin jefe asignado') AS JEFE
  FROM HR.EMPLOYEES e
  LEFT JOIN HR.EMPLOYEES m ON m.employee_id = e.manager_id
 ORDER BY e.employee_id;
--Escenario 4
