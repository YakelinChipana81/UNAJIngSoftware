# Hotel Titicaca — Sistema de recepción con microservicios

App de recepción para un hotel en Puno: reservas, check-in, consumos (desayunos, tours…) y check-out
con cobro. Usa todo lo de las guías 1 a 4: **Config Server, Eureka, Gateway, OpenFeign, Circuit Breaker
(Resilience4j), LoadBalancer, CORS y Angular con interceptors**.

> La carpeta raíz del repositorio tiene además el ejemplo del docente (bodega: compras, ventas, caja,
> inventario y catálogo). El hotel es la app propia y reutiliza el mismo Config Server, Eureka y Gateway.

## Arquitectura

```
                         ┌──────────────────────┐
 hotel-frontend (4200) ─►│  ms-gateway-server   │ 8080 · CORS · X-Gateway · rutas lb://
                         └─────────┬────────────┘
     ┌──────────────┬──────────────┼───────────────┬───────────────┬────────────────┐
     ▼              ▼              ▼               ▼               ▼                ▼
 ms-habitacion  ms-huesped     ms-reserva      ms-consumo      ms-pago     ms-inventario-hotel
    8091           8092           8093            8094            8095            8097
 PostgreSQL       MySQL          MySQL         PostgreSQL      PostgreSQL     H2 (embebida)
 ms_habitacion  ms_huesped     ms_reserva      ms_consumo       ms_pago    ms_inventario_hotel

 ms-reserva ──Feign──► huésped, habitación, consumo, pago      (transacciones)
 ms-consumo ──Feign──► reserva (valida hospedado) e inventario (descuenta stock del minibar)
 ms-config-server 7070 (config-data en GitHub) · ms-eureka-server 8761
```

| Servicio | Puerto | Base | Rutas en el Gateway | Qué guarda |
|---|---|---|---|---|
| ms-habitacion-service | 8091 (`PORT`) | PostgreSQL `ms_habitacion` | `/habitacion`, `/tipo-habitacion` | tipos, tarifas, habitaciones y su estado |
| ms-huesped-service | 8092 | MySQL `ms_huesped` | `/huesped` | huéspedes |
| ms-reserva-service | 8093 | MySQL `ms_reserva` | `/reserva` | reservas (orquesta las transacciones) |
| ms-consumo-service | 8094 | PostgreSQL `ms_consumo` | `/consumo`, `/servicio` | servicios extra y consumos por reserva |
| ms-pago-service | 8095 | PostgreSQL `ms_pago` | `/pago` | adelantos y pagos (efectivo, tarjeta, Yape, Plin) |
| ms-inventario-hotel-service | 8097 | **H2** `ms_inventario_hotel` | `/insumo` | insumos (minibar, amenities, limpieza), stock mínimo y kárdex |

**Tres motores de base de datos**: PostgreSQL, MySQL y H2. El inventario usa H2 (base SQL embebida en el
propio microservicio, sin instalar nada) en modo archivo: `~/hotel-titicaca/ms_inventario_hotel.mv.db`.
Su consola web está en http://localhost:8097/h2-console (usuario `sa`, clave `123456`).

## Transacciones

**1. Reservar** — `POST /reserva`
1. ms-huesped (Feign): el huésped existe.
2. ms-habitacion (Feign): la habitación existe, no está en mantenimiento y se toma su **tarifa**.
3. Base propia: no hay otra reserva activa que se cruce en esas fechas.
4. Se guarda la reserva (`RES-00001`) con noches × tarifa.
5. ms-pago (Feign): si hay adelanto, se registra. Si falla, se borra la reserva.

**2. Check-in** — `POST /reserva/{id}/checkin`
La fecha de ingreso ya llegó y la habitación está DISPONIBLE (no ocupada, en limpieza ni mantenimiento)
→ ms-habitacion la pasa a **OCUPADA** → la reserva queda HOSPEDADO.

**3. Consumos** — `POST /consumo`
ms-consumo pregunta a ms-reserva (Feign) si la reserva está HOSPEDADO; si no, rechaza el consumo.

**4. Check-out** — `POST /reserva/{id}/checkout`
1. ms-consumo (Feign): suma los consumos → total = hospedaje + consumos − adelantos.
2. ms-pago (Feign): cobra el **saldo** con el método elegido.
3. ms-habitacion (Feign): la habitación pasa a **LIMPIEZA**. Si falla, se anula el pago.
4. La reserva queda FINALIZADA.

**5. Consumo del minibar → inventario** — `POST /consumo`
Si el servicio está vinculado a un insumo (`insumoId`), ms-consumo llama por Feign a
`POST /insumo/salida` **antes** de guardar: si no hay stock responde 409 y el consumo no se guarda.
Si el guardado falla, devuelve el stock (`/insumo/entrada`). Al quitar un consumo también devuelve el stock.
Recepción repone con `POST /insumo/entrada` (queda en el kárdex como REPOSICION).

**6. Cancelar** — `POST /reserva/{id}/cancelar` (solo antes del check-in; el adelanto no se devuelve).

Recepción marca la habitación como DISPONIBLE cuando termina la limpieza.

## Errores controlados (todos responden `{"mensaje": "..."}`)

| Caso | HTTP |
|---|---|
| Habitación ya reservada en esas fechas | 409 |
| Check-in antes de la fecha o con la habitación en limpieza | 409 |
| Consumo para un huésped que no hizo check-in | 409 |
| Adelanto mayor al total, fechas al revés, huésped inexistente | 400 |
| Documento de huésped repetido | 409 |
| Consumo del minibar sin stock suficiente | 409 «Stock insuficiente de …» |
| Un microservicio apagado o circuito abierto | 503 «El servicio de … no está disponible» |

## Frontend (`hotel-frontend`, Angular 22)

- **Panel**: ocupación, habitaciones libres, huéspedes en casa, ingresos del día, mapa de habitaciones
  por piso, llegadas y salidas con botón de check-in/check-out, gráfico de los últimos 7 días y pagos
  por método.
- **Reservas**: filtros por estado con contadores, buscador, barra de pagado, check-in, cancelar y
  ventana de **cuenta y check-out** con el detalle de consumos y el método de pago.
- **Nueva reserva**: asistente en 3 pasos (fechas y habitación libre → huésped o registro rápido →
  adelanto y pago) con resumen en vivo y pantalla de confirmación.
- **Habitaciones**: tarjetas por estado, cambio de estado (limpieza, mantenimiento, lista) y tipos/tarifas.
- **Inventario**: stock con barra y estado (suficiente, reponer, agotado), reposición, kárdex y valor del almacén;
  el panel avisa los insumos por reponer y Consumos muestra «Quedan N» en el minibar.
- **Huéspedes**, **Consumos** (cuentas abiertas y catálogo de servicios, con el insumo que descuenta) y **Pagos**.
- Interceptors de la Guía 4 (headers, carga y errores), avisos emergentes, confirmaciones,
  esqueletos de carga, diseño adaptable a celular y fechas/montos en formato peruano.

## Cómo ejecutarlo

1. **Bases**: `hotel/bd/crear_bases.sql` en PostgreSQL (las de MySQL se crean solas).
2. **Levantar todo** (Config, Eureka, 6 servicios, Gateway y frontend):
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\hotel\iniciar-hotel.ps1
   ```
   O en IntelliJ en este orden: ms-config-server → ms-eureka-server → los 6 servicios del hotel →
   ms-gateway-server; y `cd hotel/hotel-frontend`, `npm install` (primera vez) y `ng serve -o`.
3. Abrir http://localhost:4200. Cada servicio carga datos de ejemplo la primera vez (11 habitaciones,
   4 tipos, 4 huéspedes, 12 servicios extra y 10 insumos). Para que el minibar descuente stock, en
   Consumos → Catálogo de servicios elija en cada producto «Descuenta del inventario».

> Si recién levantó todo y aparece «servicio no disponible», espere ~30 s: es el registro en Eureka
> y la caché del LoadBalancer (Guía 3).

Swagger de cada servicio: `http://localhost:<puerto>/doc/swagger-ui.html`.
