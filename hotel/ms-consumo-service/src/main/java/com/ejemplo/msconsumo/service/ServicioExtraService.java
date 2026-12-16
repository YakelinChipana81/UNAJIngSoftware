package com.ejemplo.msconsumo.service;

import com.ejemplo.msconsumo.entity.ServicioExtra;

import java.util.List;

public interface ServicioExtraService {
    List<ServicioExtra> listar();
    ServicioExtra guardar(ServicioExtra servicio);
    ServicioExtra actualizar(Integer id, ServicioExtra servicio);
    void eliminar(Integer id);
}
