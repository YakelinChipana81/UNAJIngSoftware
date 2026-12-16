package com.ejemplo.msconsumo.repository;

import com.ejemplo.msconsumo.entity.ServicioExtra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicioExtraRepository extends JpaRepository<ServicioExtra, Integer> {
    List<ServicioExtra> findAllByOrderByCategoriaAscNombreAsc();
}
