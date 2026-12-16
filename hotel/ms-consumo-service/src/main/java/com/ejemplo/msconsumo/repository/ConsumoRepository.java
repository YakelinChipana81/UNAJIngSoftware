package com.ejemplo.msconsumo.repository;

import com.ejemplo.msconsumo.entity.Consumo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsumoRepository extends JpaRepository<Consumo, Integer> {
    List<Consumo> findByReservaIdOrderByIdAsc(Integer reservaId);
    List<Consumo> findTop20ByOrderByIdDesc();
}
