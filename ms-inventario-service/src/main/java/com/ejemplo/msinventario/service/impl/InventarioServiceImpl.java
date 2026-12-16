package com.ejemplo.msinventario.service.impl;

import com.ejemplo.msinventario.dto.MovimientoRequest;
import com.ejemplo.msinventario.entity.MovimientoInventario;
import com.ejemplo.msinventario.entity.Stock;
import com.ejemplo.msinventario.exception.NegocioException;
import com.ejemplo.msinventario.repository.MovimientoInventarioRepository;
import com.ejemplo.msinventario.repository.StockRepository;
import com.ejemplo.msinventario.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InventarioServiceImpl implements InventarioService {

    private final StockRepository stockRepository;
    private final MovimientoInventarioRepository movimientoRepository;

    @Override
    public List<Stock> listarStock() {
        return stockRepository.findAllByOrderByProductoNombreAsc();
    }

    /** Si el producto nunca entró al almacén devuelve stock 0 (no 404). */
    @Override
    public Stock stockDe(Integer productoId) {
        return stockRepository.findByProductoId(productoId).orElseGet(() -> {
            Stock s = new Stock();
            s.setProductoId(productoId);
            s.setCantidad(0);
            return s;
        });
    }

    @Override
    public List<MovimientoInventario> listarMovimientos() {
        return movimientoRepository.findAllByOrderByIdDesc();
    }

    /** Compra: sube el stock de todos los productos (todo o nada). */
    @Override
    @Transactional
    public synchronized List<MovimientoInventario> entrada(MovimientoRequest request) {
        List<MovimientoInventario> resultado = new ArrayList<>();
        for (MovimientoRequest.Item item : agrupar(request)) {
            Stock stock = stockRepository.findByProductoId(item.getProductoId()).orElseGet(() -> {
                Stock s = new Stock();
                s.setProductoId(item.getProductoId());
                s.setCantidad(0);
                return s;
            });
            if (item.getProductoNombre() != null) {
                stock.setProductoNombre(item.getProductoNombre());
            }
            stock.setCantidad(stock.getCantidad() + item.getCantidad());
            stockRepository.save(stock);
            resultado.add(movimiento("ENTRADA", stock, item.getCantidad(), request.getReferencia()));
        }
        return resultado;
    }

    /** Venta: valida primero que alcance el stock de todos los productos y luego lo descuenta. */
    @Override
    @Transactional
    public synchronized List<MovimientoInventario> salida(MovimientoRequest request) {
        List<MovimientoRequest.Item> items = agrupar(request);
        for (MovimientoRequest.Item item : items) {
            Stock stock = stockDe(item.getProductoId());
            if (stock.getCantidad() < item.getCantidad()) {
                String nombre = item.getProductoNombre() != null ? item.getProductoNombre() : "el producto " + item.getProductoId();
                throw new NegocioException(HttpStatus.CONFLICT, "Stock insuficiente de " + nombre
                        + ": hay " + stock.getCantidad() + " y se piden " + item.getCantidad());
            }
        }
        List<MovimientoInventario> resultado = new ArrayList<>();
        for (MovimientoRequest.Item item : items) {
            Stock stock = stockRepository.findByProductoId(item.getProductoId()).orElseThrow();
            stock.setCantidad(stock.getCantidad() - item.getCantidad());
            stockRepository.save(stock);
            resultado.add(movimiento("SALIDA", stock, item.getCantidad(), request.getReferencia()));
        }
        return resultado;
    }

    private MovimientoInventario movimiento(String tipo, Stock stock, Integer cantidad, String referencia) {
        MovimientoInventario m = new MovimientoInventario();
        m.setFecha(LocalDateTime.now());
        m.setTipo(tipo);
        m.setProductoId(stock.getProductoId());
        m.setProductoNombre(stock.getProductoNombre());
        m.setCantidad(cantidad);
        m.setStockResultante(stock.getCantidad());
        m.setReferencia(referencia);
        return movimientoRepository.save(m);
    }

    /** Valida los ítems y suma las cantidades si un producto viene repetido. */
    private List<MovimientoRequest.Item> agrupar(MovimientoRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Debe enviar al menos un producto");
        }
        Map<Integer, MovimientoRequest.Item> mapa = new LinkedHashMap<>();
        for (MovimientoRequest.Item item : request.getItems()) {
            if (item.getProductoId() == null || item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new NegocioException(HttpStatus.BAD_REQUEST, "Cada producto necesita id y cantidad mayor a 0");
            }
            mapa.merge(item.getProductoId(), copia(item), (a, b) -> {
                a.setCantidad(a.getCantidad() + b.getCantidad());
                return a;
            });
        }
        return new ArrayList<>(mapa.values());
    }

    private static MovimientoRequest.Item copia(MovimientoRequest.Item item) {
        MovimientoRequest.Item c = new MovimientoRequest.Item();
        c.setProductoId(item.getProductoId());
        c.setProductoNombre(item.getProductoNombre());
        c.setCantidad(item.getCantidad());
        return c;
    }
}
