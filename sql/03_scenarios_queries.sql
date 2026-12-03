--Escnario 1
SELECT e.first_name || ' ' || e.last_name as EMPLEADO,
       d.department_name as DEPARTAMENTO,
       NVL(l.city,'Sin ciudad asignada') AS CIUDAD
       FROM hr.employees e
LEFT JOIN hr.departments d ON
          e.department_id = d.department_id
LEFT JOIN hr.locations l ON
           d.location_id = l.location_id;

--Escenario 2