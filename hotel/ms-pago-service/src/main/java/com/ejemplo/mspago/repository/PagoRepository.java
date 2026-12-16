package com.ejemplo.mspago.repository;

import com.ejemplo.mspago.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Integer> {
    List<Pago> findAllByOrderByIdDesc();
    List<Pago> findByReservaIdOrderByIdAsc(Integer reservaId);
}
