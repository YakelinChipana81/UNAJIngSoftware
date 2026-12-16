package com.ejemplo.msinventariohotel.repository;

import com.ejemplo.msinventariohotel.entity.MovimientoInsumo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoInsumoRepository extends JpaRepository<MovimientoInsumo, Integer> {
    List<MovimientoInsumo> findTop100ByOrderByIdDesc();
}
