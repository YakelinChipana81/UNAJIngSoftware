package com.ejemplo.msinventariohotel.repository;

import com.ejemplo.msinventariohotel.entity.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InsumoRepository extends JpaRepository<Insumo, Integer> {

    List<Insumo> findAllByOrderByCategoriaAscNombreAsc();

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdNot(String nombre, Integer id);

    /** Insumos que llegaron al mínimo: hay que reponerlos. */
    @Query("select i from Insumo i where i.stock <= i.stockMinimo order by i.stock asc")
    List<Insumo> bajoStock();
}
