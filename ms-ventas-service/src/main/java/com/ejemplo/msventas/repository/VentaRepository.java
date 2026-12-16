package com.ejemplo.msventas.repository;

import com.ejemplo.msventas.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Integer> {
    List<Venta> findAllByOrderByIdDesc();
}
