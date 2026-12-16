package com.ejemplo.mscompras.repository;

import com.ejemplo.mscompras.entity.Compra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompraRepository extends JpaRepository<Compra, Integer> {
    List<Compra> findAllByOrderByIdDesc();
}
