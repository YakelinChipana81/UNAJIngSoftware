package com.ejemplo.mshuesped.service;

import com.ejemplo.mshuesped.entity.Huesped;

import java.util.List;
import java.util.Optional;

public interface HuespedService {
    List<Huesped> listar(String buscar);
    Optional<Huesped> buscarPorId(Integer id);
    Huesped guardar(Huesped huesped);
    Huesped actualizar(Integer id, Huesped huesped);
    void eliminar(Integer id);
}
