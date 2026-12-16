-- =========================================================
-- Bases de datos del proyecto (una por microservicio)
-- =========================================================

-- ---------- PostgreSQL (psql -U postgres  o  pgAdmin) ----------
CREATE DATABASE ms_catalogo;            -- ms-catalogo-service (categorías y productos)
CREATE DATABASE ms_caja;                -- ms-caja-service (ingresos y egresos)
CREATE DATABASE ms_cliente_proveedor;   -- ms-cliente-proveedor-service

-- ---------- MySQL (MySQL Workbench o consola: mysql -u root -p) ----------
-- No es obligatorio: la URL de MySQL lleva createDatabaseIfNotExist=true
-- CREATE DATABASE ms_compras;
-- CREATE DATABASE ms_ventas;
-- CREATE DATABASE ms_inventario;

-- Las tablas las crea Hibernate (ddl-auto: update) al levantar cada servicio.
