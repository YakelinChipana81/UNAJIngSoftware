package com.ejemplo.msinventario.repository;

import com.ejemplo.msinventario.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Integer> {
    Optional<Stock> findByProductoId(Integer productoId);
    List<Stock> findAllByOrderByProductoNombreAsc();
}
