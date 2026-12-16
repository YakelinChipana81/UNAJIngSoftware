-- Bases de datos de la app Hotel Titicaca (una por microservicio)

-- ---------- PostgreSQL (psql -U postgres o pgAdmin) ----------
CREATE DATABASE ms_habitacion;   -- ms-habitacion-service
CREATE DATABASE ms_consumo;      -- ms-consumo-service
CREATE DATABASE ms_pago;         -- ms-pago-service

-- ---------- MySQL: se crean solas (createDatabaseIfNotExist=true) ----------
-- ms_huesped           (ms-huesped-service)
-- ms_reserva           (ms-reserva-service)

-- ---------- H2 (base embebida, no se instala) ----------
-- ms_inventario_hotel (ms-inventario-hotel-service): archivo ~/hotel-titicaca/ms_inventario_hotel.mv.db
--   Consola: http://localhost:8097/h2-console  (JDBC URL jdbc:h2:file:~/hotel-titicaca/ms_inventario_hotel;AUTO_SERVER=TRUE, usuario sa, clave 123456)

-- Las tablas las crea Hibernate y cada servicio carga datos de ejemplo la primera vez.
