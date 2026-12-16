package com.ejemplo.mshabitacion.service;

import com.ejemplo.mshabitacion.entity.Habitacion;

import java.util.List;
import java.util.Optional;

public interface HabitacionService {
    List<Habitacion> listar();
    Optional<Habitacion> buscarPorId(Integer id);
    Habitacion guardar(Habitacion habitacion);
    Habitacion actualizar(Integer id, Habitacion habitacion);
    Habitacion cambiarEstado(Integer id, String estado);
    void eliminar(Integer id);
}
