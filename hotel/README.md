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
     ┌──────────────┬──────────────┼───────────────┬───────────────┐
     ▼              ▼              ▼               ▼               ▼
 ms-habitacion  ms-huesped     ms-reserva      ms-consumo      ms-pago
    8091           8092           8093            8094            8095
 PostgreSQL       MySQL          MySQL         PostgreSQL      PostgreSQL
 ms_habitacion  ms_huesped     ms_reserva      ms_consumo       ms_pago

 ms-reserva ──Feign──► huésped, habitación, consumo, pago      (transacciones)
 ms-consumo ──Feign──► reserva                                  (valida que esté hospedado)
 ms-config-server 7070 (config-data en GitHub) · ms-eureka-server 8761
```

| Servicio | Puerto | Base | Rutas en el Gateway | Qué guarda |
|---|---|---|---|---|
| ms-habitacion-service | 8091 (`PORT`) | PostgreSQL `ms_habitacion` | `/habitacion`, `/tipo-habitacion` | tipos, tarifas, habitaciones y su estado |
| ms-huesped-service | 8092 | MySQL `ms_huesped` | `/huesped` | huéspedes |
| ms-reserva-service | 8093 | MySQL `ms_reserva` | `/reserva` | reservas (orquesta las transacciones) |
| ms-consumo-service | 8094 | PostgreSQL `ms_consumo` | `/consumo`, `/servicio` | servicios extra y consumos por reserva |
| ms-pago-service | 8095 | PostgreSQL `ms_pago` | `/pago` | adelantos y pagos (efectivo, tarjeta, Yape, Plin) |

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

**5. Cancelar** — `POST /reserva/{id}/cancelar` (solo antes del check-in; el adelanto no se devuelve).

Recepción marca la habitación como DISPONIBLE cuando termina la limpieza.

## Errores controlados (todos responden `{"mensaje": "..."}`)

| Caso | HTTP |
|---|---|
| Habitación ya reservada en esas fechas | 409 |
| Check-in antes de la fecha o con la habitación en limpieza | 409 |
| Consumo para un huésped que no hizo check-in | 409 |
| Adelanto mayor al total, fechas al revés, huésped inexistente | 400 |
| Documento de huésped repetido | 409 |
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
- **Huéspedes**, **Consumos** (cuentas abiertas y catálogo de servicios) y **Pagos**.
- Interceptors de la Guía 4 (headers, carga y errores), avisos emergentes, confirmaciones,
  esqueletos de carga, diseño adaptable a celular y fechas/montos en formato peruano.

## Cómo ejecutarlo

1. **Bases**: `hotel/bd/crear_bases.sql` en PostgreSQL (las de MySQL se crean solas).
2. **Levantar todo** (Config, Eureka, 5 servicios, Gateway y frontend):
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\hotel\iniciar-hotel.ps1
   ```
   O en IntelliJ en este orden: ms-config-server → ms-eureka-server → los 5 servicios del hotel →
   ms-gateway-server; y `cd hotel/hotel-frontend`, `npm install` (primera vez) y `ng serve -o`.
3. Abrir http://localhost:4200. Cada servicio carga datos de ejemplo la primera vez (11 habitaciones,
   4 tipos, 4 huéspedes y 7 servicios extra).

> Si recién levantó todo y aparece «servicio no disponible», espere ~30 s: es el registro en Eureka
> y la caché del LoadBalancer (Guía 3).

Swagger de cada servicio: `http://localhost:<puerto>/doc/swagger-ui.html`.
