package com.ejemplo.mshabitacion.repository;

import com.ejemplo.mshabitacion.entity.Habitacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HabitacionRepository extends JpaRepository<Habitacion, Integer> {
    List<Habitacion> findAllByOrderByNumeroAsc();
    boolean existsByNumero(String numero);
    boolean existsByNumeroAndIdNot(String numero, Integer id);
    boolean existsByTipoId(Integer tipoId);
}
