package com.ejemplo.msventas.service;

import com.ejemplo.msventas.dto.VentaRequest;
import com.ejemplo.msventas.entity.Venta;

import java.util.List;
import java.util.Optional;

public interface VentaService {
    List<Venta> listar();
    Optional<Venta> buscarPorId(Integer id);
    Venta registrar(VentaRequest request);
}
