-- Bases de datos de la app Hotel Titicaca (una por microservicio)

-- ---------- PostgreSQL (psql -U postgres o pgAdmin) ----------
CREATE DATABASE ms_habitacion;   -- ms-habitacion-service
CREATE DATABASE ms_consumo;      -- ms-consumo-service
CREATE DATABASE ms_pago;         -- ms-pago-service

-- ---------- MySQL: se crean solas (createDatabaseIfNotExist=true) ----------
-- ms_huesped  (ms-huesped-service)
-- ms_reserva  (ms-reserva-service)

-- Las tablas las crea Hibernate y cada servicio carga datos de ejemplo la primera vez.
