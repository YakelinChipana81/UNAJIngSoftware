package com.ejemplo.mscompras.service;

import com.ejemplo.mscompras.dto.CompraRequest;
import com.ejemplo.mscompras.entity.Compra;

import java.util.List;
import java.util.Optional;

public interface CompraService {
    List<Compra> listar();
    Optional<Compra> buscarPorId(Integer id);
    Compra registrar(CompraRequest request);
}
