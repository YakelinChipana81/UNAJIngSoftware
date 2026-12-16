# Proyecto: Bodega con microservicios (Compras y Ventas)

> Este es el **ejemplo del docente**. La app propia del grupo es **Hotel Titicaca**: ver [hotel/README.md](hotel/README.md).

Sistema de una bodega hecho con los microservicios de las guías 1 a 4 (Config Server, Eureka,
Gateway, OpenFeign + Resilience4j, CORS y Angular con interceptors). Tiene **dos transacciones**:
**Compra** y **Venta**, que coordinan 5 microservicios de negocio y uno más de clientes y proveedores.

## Arquitectura

```
                          ┌───────────────────────┐
  Angular (4200) ───────► │  ms-gateway-server    │  8080 (CORS, headers, rutas lb://)
                          └──────────┬────────────┘
        ┌──────────────┬─────────────┼──────────────┬──────────────┬───────────────┐
        ▼              ▼             ▼              ▼              ▼               ▼
  ms-compras      ms-ventas     ms-catalogo     ms-caja      ms-inventario   ms-cliente-proveedor
    8084            8085           8081           8086           8087             8088
    MySQL           MySQL       PostgreSQL     PostgreSQL       MySQL          PostgreSQL
  ms_compras      ms_ventas     ms_catalogo      ms_caja     ms_inventario   ms_cliente_proveedor

  ms-config-server 7070 (lee config-data de GitHub)  ·  ms-eureka-server 8761 (registro)
```

| Servicio | Puerto | Base de datos | Rutas en el Gateway |
|---|---|---|---|
| ms-config-server | 7070 | — | — |
| ms-eureka-server | 8761 | — | — |
| ms-gateway-server | 8080 | — | todas |
| ms-catalogo-service | 8081 (PORT) | PostgreSQL `ms_catalogo` | `/categoria`, `/producto` |
| ms-compras-service | 8084 | MySQL `ms_compras` | `/compra` |
| ms-ventas-service | 8085 | MySQL `ms_ventas` | `/venta` |
| ms-caja-service | 8086 | PostgreSQL `ms_caja` | `/caja` |
| ms-inventario-service | 8087 | MySQL `ms_inventario` | `/inventario` |
| ms-cliente-proveedor-service | 8088 | PostgreSQL `ms_cliente_proveedor` | `/cliente`, `/proveedor` |
| ms-frontend (Angular) | 4200 | — | usa solo el Gateway |

Clientes y proveedores van en su propio microservicio y su propia base: no se mezclan con el catálogo.

## Transacción 1: Compra (`POST /compra`)

```json
{ "proveedorId": 1,
  "detalles": [ { "productoId": 1, "cantidad": 10, "precioUnitario": 18.0 } ] }
```

1. **ms-cliente-proveedor** (Feign): el proveedor existe.
2. **ms-catalogo** (Feign): cada producto existe (se guarda su nombre).
3. **ms-caja** (Feign): hay saldo suficiente para pagar.
4. Se guarda la compra en `ms_compras`.
5. **ms-caja**: egreso (sale el dinero) con referencia `COMPRA-n`.
6. **ms-inventario**: entrada (sube el stock) y se anota en el kárdex.

Si falla el paso 5 se borra la compra; si falla el 6 se devuelve el dinero a caja y se borra la compra.

## Transacción 2: Venta (`POST /venta`)

```json
{ "clienteId": 1, "detalles": [ { "productoId": 1, "cantidad": 2 } ] }
```

1. **ms-cliente-proveedor** (Feign): el cliente existe.
2. **ms-catalogo** (Feign): cada producto existe y se toma su **precio de venta** (el frontend no manda precio).
3. **ms-inventario** (Feign): hay stock suficiente.
4. Se guarda la venta en `ms_ventas`.
5. **ms-inventario**: salida (baja el stock; vuelve a validar).
6. **ms-caja**: ingreso (entra el dinero) con referencia `VENTA-n`.

Si falla el paso 5 se borra la venta; si falla el 6 se devuelve el stock y se borra la venta.

## Errores que devuelve el sistema

Todos los servicios responden `{"mensaje": "..."}` y el `errorInterceptor` de Angular lo muestra en el aviso rojo.

| Caso | HTTP | Mensaje |
|---|---|---|
| Compra sin dinero en caja | 409 | Saldo insuficiente en caja: hay S/ 0.00 y la compra es de S/ 300.00 |
| Venta sin stock | 409 | Stock insuficiente de Arroz 5kg: hay 10 y se piden 50 |
| Proveedor / cliente / producto inexistente | 400 | El proveedor no existe … |
| Servicio apagado o circuito abierto | 503 | El servicio de inventario no está disponible, intente en unos segundos |
| Borrar una categoría con productos | 409 | No se puede completar: el registro … tiene datos relacionados |

## Cómo ejecutarlo

1. **Bases de datos**: ejecutar `bd/crear_bases.sql` en PostgreSQL (las de MySQL se crean solas).
   Usuarios de las guías: PostgreSQL `postgres/123456`, MySQL `root/123456`.
2. **Subir `config-data` a GitHub** (rama `main`): el Config Server lee la configuración de
   `https://github.com/YakelinChipana81/UNAJIngSoftware`.
3. **Levantar en orden** (IntelliJ o el script `iniciar-todo.ps1`):
   PostgreSQL y MySQL → ms-config-server → ms-eureka-server → catálogo, cliente-proveedor, caja,
   inventario, compras, ventas → ms-gateway-server.
4. Verificar en http://localhost:8761 que aparecen los 7 servicios.
5. **Frontend** (`ms-frontend`, Angular 22; requiere Node 22.12+ y `npm install -g @angular/cli@22`):
   ```powershell
   cd ms-frontend
   npm install      # solo la primera vez (node_modules no se sube a GitHub)
   ng serve -o
   ```
   Se creó con `ng new ms-frontend --style=css --routing --ssr=false` (Guía 4).
   `frontend-src/` guarda una copia del código y el script `crear-frontend.ps1` para recrearlo.

> Si justo después de levantar todo una compra responde «servicio no disponible», espere ~30 s:
> es el tiempo de registro en Eureka más la caché del LoadBalancer y el Circuit Breaker (Guía 3).

Swagger de cada servicio: `http://localhost:<puerto>/doc/swagger-ui.html`.

## Prueba sugerida en la app

1. Categorías: «Abarrotes». Productos: «Arroz 5kg» S/ 25 y «Aceite 1L» S/ 9.50.
2. Proveedores: «Distribuidora Puno SAC». Clientes: «Juan Quispe».
3. Compras: intentar comprar → aviso rojo «Saldo insuficiente».
4. Caja: ingreso de S/ 500 «Apertura de caja».
5. Compras: 10 arroces a S/ 18 y 20 aceites a S/ 6 → total S/ 300. Caja queda en S/ 200; inventario en 10 y 20.
6. Ventas: 3 arroces y 3 aceites → total S/ 103.50 (precio del catálogo). Caja: S/ 303.50; stock 7 y 17.
7. Ventas: pedir 50 arroces → aviso «Stock insuficiente».
8. Apagar ms-inventario-service e intentar vender → aviso «El servicio de inventario no está disponible».

## Estructura de cada microservicio de negocio

```
com.ejemplo.<servicio>
├── controller/      REST
├── dto/             objetos que llegan o se piden a otros servicios
├── entity/          tablas JPA
├── exception/       NegocioException + GlobalExceptionHandler ({"mensaje": ...})
├── feign/           clientes Feign y Remoto (traduce 404 / 4xx / caída del servicio)
├── repository/
└── service/ y service/impl/
```
