package com.ejemplo.msinventariohotel.service;

import com.ejemplo.msinventariohotel.dto.MovimientoRequest;
import com.ejemplo.msinventariohotel.dto.ResumenInventario;
import com.ejemplo.msinventariohotel.entity.Insumo;
import com.ejemplo.msinventariohotel.entity.MovimientoInsumo;

import java.util.List;
import java.util.Optional;

public interface InventarioService {
    List<Insumo> listar();
    Optional<Insumo> buscarPorId(Integer id);
    Insumo guardar(Insumo insumo);
    Insumo actualizar(Integer id, Insumo insumo);
    void eliminar(Integer id);
    MovimientoInsumo entrada(MovimientoRequest request);
    MovimientoInsumo salida(MovimientoRequest request);
    List<MovimientoInsumo> movimientos();
    List<Insumo> bajoStock();
    ResumenInventario resumen();
}
