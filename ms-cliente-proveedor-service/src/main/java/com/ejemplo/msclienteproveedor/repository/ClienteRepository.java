package com.ejemplo.msclienteproveedor.repository;

import com.ejemplo.msclienteproveedor.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
}
