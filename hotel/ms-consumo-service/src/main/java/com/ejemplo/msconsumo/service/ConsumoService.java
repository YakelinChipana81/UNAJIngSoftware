package com.ejemplo.msconsumo.service;

import com.ejemplo.msconsumo.dto.ConsumoRequest;
import com.ejemplo.msconsumo.entity.Consumo;

import java.util.List;

public interface ConsumoService {
    List<Consumo> recientes();
    List<Consumo> porReserva(Integer reservaId);
    Consumo registrar(ConsumoRequest request);
    void eliminar(Integer id);
}
