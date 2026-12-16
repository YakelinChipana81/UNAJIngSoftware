package com.ejemplo.msinventario.service;

import com.ejemplo.msinventario.dto.MovimientoRequest;
import com.ejemplo.msinventario.entity.MovimientoInventario;
import com.ejemplo.msinventario.entity.Stock;

import java.util.List;

public interface InventarioService {
    List<Stock> listarStock();
    Stock stockDe(Integer productoId);
    List<MovimientoInventario> listarMovimientos();
    List<MovimientoInventario> entrada(MovimientoRequest request);
    List<MovimientoInventario> salida(MovimientoRequest request);
}
