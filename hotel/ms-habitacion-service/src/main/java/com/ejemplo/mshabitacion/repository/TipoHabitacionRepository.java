package com.ejemplo.mshabitacion.repository;

import com.ejemplo.mshabitacion.entity.TipoHabitacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipoHabitacionRepository extends JpaRepository<TipoHabitacion, Integer> {
    List<TipoHabitacion> findAllByOrderByPrecioNocheAsc();
}
