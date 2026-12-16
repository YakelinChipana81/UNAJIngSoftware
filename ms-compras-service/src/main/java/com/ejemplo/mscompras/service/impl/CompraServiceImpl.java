package com.ejemplo.mscompras.service.impl;

import com.ejemplo.mscompras.dto.CompraRequest;
import com.ejemplo.mscompras.dto.MovimientoCajaRequest;
import com.ejemplo.mscompras.dto.MovimientoInventarioRequest;
import com.ejemplo.mscompras.dto.ProductoDto;
import com.ejemplo.mscompras.dto.ProveedorDto;
import com.ejemplo.mscompras.dto.SaldoDto;
import com.ejemplo.mscompras.entity.Compra;
import com.ejemplo.mscompras.entity.DetalleCompra;
import com.ejemplo.mscompras.exception.NegocioException;
import com.ejemplo.mscompras.feign.CajaFeign;
import com.ejemplo.mscompras.feign.InventarioFeign;
import com.ejemplo.mscompras.feign.ProductoFeign;
import com.ejemplo.mscompras.feign.ProveedorFeign;
import com.ejemplo.mscompras.feign.Remoto;
import com.ejemplo.mscompras.repository.CompraRepository;
import com.ejemplo.mscompras.service.CompraService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Transacción COMPRA:
 * 1) proveedor existe (ms-cliente-proveedor)  2) productos existen (ms-catalogo)
 * 3) hay saldo (ms-caja)  4) se guarda la compra  5) sale el dinero (ms-caja)
 * 6) sube el stock (ms-inventario). Si 5 o 6 fallan se deshacen los pasos anteriores.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompraServiceImpl implements CompraService {

    private final CompraRepository compraRepository;
    private final ProveedorFeign proveedorFeign;
    private final ProductoFeign productoFeign;
    private final CajaFeign cajaFeign;
    private final InventarioFeign inventarioFeign;

    @Override
    public List<Compra> listar() {
        return compraRepository.findAllByOrderByIdDesc();
    }

    @Override
    public Optional<Compra> buscarPorId(Integer id) {
        return compraRepository.findById(id);
    }

    @Override
    public Compra registrar(CompraRequest request) {
        // 1. Proveedor
        if (request.getProveedorId() == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Seleccione un proveedor");
        }
        ProveedorDto proveedor = Remoto.llamar("proveedores",
                () -> proveedorFeign.buscarPorId(request.getProveedorId()));
        if (proveedor == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El proveedor no existe");
        }
        if (request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Agregue al menos un producto");
        }

        // 2. Productos: se validan en el catálogo
        Compra compra = new Compra();
        compra.setFecha(LocalDateTime.now());
        compra.setProveedorId(proveedor.getId());
        compra.setProveedorNombre(proveedor.getRazonSocial());
        double total = 0;
        for (CompraRequest.Item item : request.getDetalles()) {
            if (item.getProductoId() == null || item.getCantidad() == null || item.getCantidad() <= 0
                    || item.getPrecioUnitario() == null || item.getPrecioUnitario() <= 0) {
                throw new NegocioException(HttpStatus.BAD_REQUEST,
                        "Cada producto necesita cantidad y precio mayores a 0");
            }
            ProductoDto producto = Remoto.llamar("catálogo", () -> productoFeign.buscarPorId(item.getProductoId()));
            if (producto == null) {
                throw new NegocioException(HttpStatus.BAD_REQUEST,
                        "El producto " + item.getProductoId() + " no existe en el catálogo");
            }
            DetalleCompra d = new DetalleCompra();
            d.setProductoId(producto.getId());
            d.setProductoNombre(producto.getNombre());
            d.setCantidad(item.getCantidad());
            d.setPrecioUnitario(redondear(item.getPrecioUnitario()));
            d.setSubtotal(redondear(item.getCantidad() * item.getPrecioUnitario()));
            compra.getDetalles().add(d);
            total += d.getSubtotal();
        }
        compra.setTotal(redondear(total));

        // 3. Caja: ¿alcanza el dinero?
        SaldoDto saldo = Remoto.llamar("caja", cajaFeign::saldo);
        if (saldo == null || saldo.getSaldo() < compra.getTotal()) {
            throw new NegocioException(HttpStatus.CONFLICT, String.format(
                    "Saldo insuficiente en caja: hay S/ %.2f y la compra es de S/ %.2f",
                    saldo == null ? 0.0 : saldo.getSaldo(), compra.getTotal()));
        }

        // 4. Guardar la compra
        Compra guardada = compraRepository.save(compra);
        String referencia = "COMPRA-" + guardada.getId();

        // 5. Caja: egreso
        try {
            Remoto.ejecutar("caja", () -> cajaFeign.egreso(new MovimientoCajaRequest(guardada.getTotal(),
                    "Compra N° " + guardada.getId() + " - " + guardada.getProveedorNombre(), referencia)));
        } catch (RuntimeException e) {
            compraRepository.delete(guardada);
            throw e;
        }

        // 6. Inventario: entrada (sube el stock)
        try {
            MovimientoInventarioRequest mov = new MovimientoInventarioRequest();
            mov.setReferencia(referencia);
            guardada.getDetalles().forEach(d -> mov.getItems().add(new MovimientoInventarioRequest.Item(
                    d.getProductoId(), d.getProductoNombre(), d.getCantidad())));
            Remoto.ejecutar("inventario", () -> inventarioFeign.entrada(mov));
        } catch (RuntimeException e) {
            compensarCaja(guardada, referencia);
            compraRepository.delete(guardada);
            throw e;
        }
        log.info("{} registrada por S/ {}", referencia, guardada.getTotal());
        return guardada;
    }

    /** Devuelve a caja el dinero de una compra que no pudo completarse. */
    private void compensarCaja(Compra compra, String referencia) {
        try {
            cajaFeign.ingreso(new MovimientoCajaRequest(compra.getTotal(),
                    "Anulación compra N° " + compra.getId() + " (no se pudo actualizar inventario)", referencia));
        } catch (RuntimeException ex) {
            log.error("No se pudo compensar la caja para {}", referencia, ex);
        }
    }

    private static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
