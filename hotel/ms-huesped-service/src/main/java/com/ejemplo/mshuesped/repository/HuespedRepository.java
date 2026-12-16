package com.ejemplo.mshuesped.repository;

import com.ejemplo.mshuesped.entity.Huesped;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HuespedRepository extends JpaRepository<Huesped, Integer> {
    List<Huesped> findAllByOrderByApellidosAscNombresAsc();
    boolean existsByDocumento(String documento);
    boolean existsByDocumentoAndIdNot(String documento, Integer id);
}
