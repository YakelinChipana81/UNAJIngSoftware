package com.ejemplo.msclienteproveedor.service;

import com.ejemplo.msclienteproveedor.entity.Proveedor;
import java.util.List;
import java.util.Optional;

public interface ProveedorService {
    List<Proveedor> listar();
    Optional<Proveedor> buscarPorId(Integer id);
    Proveedor guardar(Proveedor proveedor);
    Proveedor actualizar(Integer id, Proveedor proveedor);
    void eliminar(Integer id);
}
