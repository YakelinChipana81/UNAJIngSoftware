package com.ejemplo.mshabitacion.service;

import com.ejemplo.mshabitacion.entity.TipoHabitacion;

import java.util.List;
import java.util.Optional;

public interface TipoHabitacionService {
    List<TipoHabitacion> listar();
    Optional<TipoHabitacion> buscarPorId(Integer id);
    TipoHabitacion guardar(TipoHabitacion tipo);
    TipoHabitacion actualizar(Integer id, TipoHabitacion tipo);
    void eliminar(Integer id);
}
