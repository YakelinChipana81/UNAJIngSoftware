package com.ejemplo.mscaja.repository;

import com.ejemplo.mscaja.entity.MovimientoCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Integer> {

    List<MovimientoCaja> findAllByOrderByIdDesc();

    @Query("select coalesce(sum(m.monto), 0.0) from MovimientoCaja m where m.tipo = :tipo")
    Double sumarPorTipo(@Param("tipo") String tipo);
}
