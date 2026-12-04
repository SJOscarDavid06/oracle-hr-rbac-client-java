CREATE USER app_client IDENTIFIED BY Client2026; --Creación del usuario

GRANT CREATE SESSION TO app_client;  --Se le otorga privilegio de conexion a la BD
--Asignacion de privilegios sobre tablas de HR
GRANT SELECT ON hr.employees TO app_client;
GRANT SELECT ON hr.departments TO app_client;
GRANT SELECT ON hr.locations TO app_client;
GRANT INSERT ON hr.employees TO app_client; --Privilegios de insercion en employees
GRANT SELECT ON hr.jobs TO app_client;
GRANT SELECT ON hr.employees_seq TO app_client;