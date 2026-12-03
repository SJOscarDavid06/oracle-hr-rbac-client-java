--EJECUTAR DESDE USUARIO --> app_client

SELECT USER FROM DUAL;

SELECT USER AS usuario_conectado,
       SYS_CONTEXT('USERENV', 'CON_NAME') AS contenedor_actual,
       SYS_CONTEXT('USERENV', 'SESSION_USER') AS usuario_sesion
FROM dual;

-- 2. Consultar privilegios de sistema otorgados a APP_CLIENT
SELECT username,
       privilege,
       admin_option
FROM user_sys_privs
ORDER BY privilege;

-- 3. Consultar privilegios de objetos otorgados sobre tablas/objetos de HR a app_client
SELECT grantee,
       owner,
       table_name,
       privilege,
       grantable
FROM user_tab_privs
WHERE owner = 'HR'
ORDER BY table_name, privilege;