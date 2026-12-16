package com.ejemplo.msventas.service.impl;

import com.ejemplo.msventas.dto.ClienteDto;
import com.ejemplo.msventas.dto.MovimientoCajaRequest;
import com.ejemplo.msventas.dto.MovimientoInventarioRequest;
import com.ejemplo.msventas.dto.ProductoDto;
import com.ejemplo.msventas.dto.StockDto;
import com.ejemplo.msventas.dto.VentaRequest;
import com.ejemplo.msventas.entity.DetalleVenta;
import com.ejemplo.msventas.entity.Venta;
import com.ejemplo.msventas.exception.NegocioException;
import com.ejemplo.msventas.feign.CajaFeign;
import com.ejemplo.msventas.feign.ClienteFeign;
import com.ejemplo.msventas.feign.InventarioFeign;
import com.ejemplo.msventas.feign.ProductoFeign;
import com.ejemplo.msventas.feign.Remoto;
import com.ejemplo.msventas.repository.VentaRepository;
import com.ejemplo.msventas.service.VentaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Transacción VENTA:
 * 1) cliente existe (ms-cliente-proveedor)  2) productos existen y se toma su precio (ms-catalogo)
 * 3) hay stock (ms-inventario)  4) se guarda la venta  5) baja el stock (ms-inventario)
 * 6) entra el dinero (ms-caja). Si 5 o 6 fallan se deshacen los pasos anteriores.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final ClienteFeign clienteFeign;
    private final ProductoFeign productoFeign;
    private final InventarioFeign inventarioFeign;
    private final CajaFeign cajaFeign;

    @Override
    public List<Venta> listar() {
        return ventaRepository.findAllByOrderByIdDesc();
    }

    @Override
    public Optional<Venta> buscarPorId(Integer id) {
        return ventaRepository.findById(id);
    }

    @Override
    public Venta registrar(VentaRequest request) {
        // 1. Cliente
        if (request.getClienteId() == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Seleccione un cliente");
        }
        ClienteDto cliente = Remoto.llamar("clientes", () -> clienteFeign.buscarPorId(request.getClienteId()));
        if (cliente == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El cliente no existe");
        }
        if (request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Agregue al menos un producto");
        }

        // Se suman las cantidades si un producto se agregó dos veces
        Map<Integer, Integer> cantidades = new LinkedHashMap<>();
        for (VentaRequest.Item item : request.getDetalles()) {
            if (item.getProductoId() == null || item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new NegocioException(HttpStatus.BAD_REQUEST, "Cada producto necesita una cantidad mayor a 0");
            }
            cantidades.merge(item.getProductoId(), item.getCantidad(), Integer::sum);
        }

        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setClienteId(cliente.getId());
        venta.setClienteNombre(cliente.getNombre());
        double total = 0;
        for (Map.Entry<Integer, Integer> e : cantidades.entrySet()) {
            // 2. Catálogo: el producto existe y su precio de venta
            ProductoDto producto = Remoto.llamar("catálogo", () -> productoFeign.buscarPorId(e.getKey()));
            if (producto == null) {
                throw new NegocioException(HttpStatus.BAD_REQUEST,
                        "El producto " + e.getKey() + " no existe en el catálogo");
            }
            // 3. Inventario: hay stock suficiente
            StockDto stock = Remoto.llamar("inventario", () -> inventarioFeign.stock(e.getKey()));
            int disponible = stock == null || stock.getCantidad() == null ? 0 : stock.getCantidad();
            if (disponible < e.getValue()) {
                throw new NegocioException(HttpStatus.CONFLICT, "Stock insuficiente de " + producto.getNombre()
                        + ": hay " + disponible + " y se piden " + e.getValue());
            }
            DetalleVenta d = new DetalleVenta();
            d.setProductoId(producto.getId());
            d.setProductoNombre(producto.getNombre());
            d.setCantidad(e.getValue());
            d.setPrecioUnitario(producto.getPrecioVenta());
            d.setSubtotal(redondear(e.getValue() * producto.getPrecioVenta()));
            venta.getDetalles().add(d);
            total += d.getSubtotal();
        }
        venta.setTotal(redondear(total));

        // 4. Guardar la venta
        Venta guardada = ventaRepository.save(venta);
        String referencia = "VENTA-" + guardada.getId();
        MovimientoInventarioRequest mov = new MovimientoInventarioRequest();
        mov.setReferencia(referencia);
        guardada.getDetalles().forEach(d -> mov.getItems().add(new MovimientoInventarioRequest.Item(
                d.getProductoId(), d.getProductoNombre(), d.getCantidad())));

        // 5. Inventario: salida (baja el stock; vuelve a validar por si otro vendió antes)
        try {
            Remoto.ejecutar("inventario", () -> inventarioFeign.salida(mov));
        } catch (RuntimeException e) {
            ventaRepository.delete(guardada);
            throw e;
        }

        // 6. Caja: ingreso
        try {
            Remoto.ejecutar("caja", () -> cajaFeign.ingreso(new MovimientoCajaRequest(guardada.getTotal(),
                    "Venta N° " + guardada.getId() + " - " + guardada.getClienteNombre(), referencia)));
        } catch (RuntimeException e) {
            compensarInventario(mov);
            ventaRepository.delete(guardada);
            throw e;
        }
        log.info("{} registrada por S/ {}", referencia, guardada.getTotal());
        return guardada;
    }

    /** Devuelve al almacén la mercadería de una venta que no pudo completarse. */
    private void compensarInventario(MovimientoInventarioRequest mov) {
        try {
            mov.setReferencia("ANULA-" + mov.getReferencia());
            inventarioFeign.entrada(mov);
        } catch (RuntimeException ex) {
            log.error("No se pudo compensar el inventario para {}", mov.getReferencia(), ex);
        }
    }

    private static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
