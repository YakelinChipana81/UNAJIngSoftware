package com.ejemplo.msinventariohotel.service.impl;

import com.ejemplo.msinventariohotel.dto.MovimientoRequest;
import com.ejemplo.msinventariohotel.dto.ResumenInventario;
import com.ejemplo.msinventariohotel.entity.Insumo;
import com.ejemplo.msinventariohotel.entity.MovimientoInsumo;
import com.ejemplo.msinventariohotel.exception.NegocioException;
import com.ejemplo.msinventariohotel.repository.InsumoRepository;
import com.ejemplo.msinventariohotel.repository.MovimientoInsumoRepository;
import com.ejemplo.msinventariohotel.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InventarioServiceImpl implements InventarioService {

    private static final Set<String> CATEGORIAS = Set.of("MINIBAR", "AMENITIES", "LIMPIEZA", "ALIMENTOS");

    private final InsumoRepository insumoRepository;
    private final MovimientoInsumoRepository movimientoRepository;

    @Override
    public List<Insumo> listar() {
        return insumoRepository.findAllByOrderByCategoriaAscNombreAsc();
    }

    @Override
    public Optional<Insumo> buscarPorId(Integer id) {
        return insumoRepository.findById(id);
    }

    @Override
    public Insumo guardar(Insumo insumo) {
        validar(insumo);
        if (insumoRepository.existsByNombre(insumo.getNombre())) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya existe el insumo " + insumo.getNombre());
        }
        if (insumo.getStock() == null) {
            insumo.setStock(0);
        }
        return insumoRepository.save(insumo);
    }

    /** Edita datos del insumo; el stock NO se cambia aquí, solo con entradas y salidas (para que quede en el kárdex). */
    @Override
    public Insumo actualizar(Integer id, Insumo insumo) {
        Insumo actual = obtener(id);
        insumo.setId(id);
        validar(insumo);
        if (insumoRepository.existsByNombreAndIdNot(insumo.getNombre(), id)) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya existe el insumo " + insumo.getNombre());
        }
        insumo.setStock(actual.getStock());
        return insumoRepository.save(insumo);
    }

    @Override
    public void eliminar(Integer id) {
        insumoRepository.deleteById(id);
    }

    /** Suma stock: reposición desde recepción o devolución cuando se anula un consumo. */
    @Override
    @Transactional
    public synchronized MovimientoInsumo entrada(MovimientoRequest request) {
        Insumo insumo = obtener(request.insumoId());
        int cantidad = validarCantidad(request.cantidad());
        insumo.setStock(insumo.getStock() + cantidad);
        insumoRepository.save(insumo);
        return registrar(insumo, "ENTRADA", cantidad, request);
    }

    /** Resta stock: la usa ms-consumo-service (Feign) al cargar un consumo del minibar. */
    @Override
    @Transactional
    public synchronized MovimientoInsumo salida(MovimientoRequest request) {
        Insumo insumo = obtener(request.insumoId());
        int cantidad = validarCantidad(request.cantidad());
        if (insumo.getStock() < cantidad) {
            throw new NegocioException(HttpStatus.CONFLICT, "Stock insuficiente de " + insumo.getNombre()
                    + ": quedan " + insumo.getStock() + " " + insumo.getUnidad());
        }
        insumo.setStock(insumo.getStock() - cantidad);
        insumoRepository.save(insumo);
        return registrar(insumo, "SALIDA", cantidad, request);
    }

    @Override
    public List<MovimientoInsumo> movimientos() {
        return movimientoRepository.findTop100ByOrderByIdDesc();
    }

    @Override
    public List<Insumo> bajoStock() {
        return insumoRepository.bajoStock();
    }

    @Override
    public ResumenInventario resumen() {
        List<Insumo> todos = insumoRepository.findAll();
        long bajo = todos.stream().filter(i -> i.getStock() <= i.getStockMinimo()).count();
        long agotados = todos.stream().filter(i -> i.getStock() == 0).count();
        double valor = todos.stream().mapToDouble(i -> i.getStock() * i.getCostoUnitario()).sum();
        return new ResumenInventario(todos.size(), bajo, agotados, Math.round(valor * 100.0) / 100.0);
    }

    private MovimientoInsumo registrar(Insumo insumo, String tipo, int cantidad, MovimientoRequest request) {
        MovimientoInsumo m = new MovimientoInsumo();
        m.setFecha(LocalDateTime.now());
        m.setInsumoId(insumo.getId());
        m.setInsumoNombre(insumo.getNombre());
        m.setTipo(tipo);
        m.setCantidad(cantidad);
        m.setStockResultante(insumo.getStock());
        m.setReferencia(request.referencia() == null || request.referencia().isBlank() ? "MANUAL" : request.referencia());
        m.setMotivo(request.motivo());
        return movimientoRepository.save(m);
    }

    private Insumo obtener(Integer id) {
        if (id == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Indique el insumo");
        }
        return insumoRepository.findById(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "El insumo no existe"));
    }

    private int validarCantidad(Integer cantidad) {
        if (cantidad == null || cantidad < 1) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La cantidad debe ser al menos 1");
        }
        return cantidad;
    }

    private void validar(Insumo i) {
        if (i.getNombre() == null || i.getNombre().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El nombre del insumo es obligatorio");
        }
        String cat = i.getCategoria() == null ? "" : i.getCategoria().toUpperCase();
        if (!CATEGORIAS.contains(cat)) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Categoría no válida");
        }
        if (i.getStockMinimo() == null || i.getStockMinimo() < 0) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El stock mínimo no puede ser negativo");
        }
        if (i.getCostoUnitario() == null || i.getCostoUnitario() < 0) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El costo no puede ser negativo");
        }
        i.setNombre(i.getNombre().trim());
        i.setCategoria(cat);
        if (i.getUnidad() == null || i.getUnidad().isBlank()) {
            i.setUnidad("unidad");
        }
    }
}
