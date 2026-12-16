package com.ejemplo.msclienteproveedor.repository;

import com.ejemplo.msclienteproveedor.entity.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {
}
