package com.ejemplo.msclienteproveedor.service.impl;

import com.ejemplo.msclienteproveedor.entity.Proveedor;
import com.ejemplo.msclienteproveedor.exception.NegocioException;
import com.ejemplo.msclienteproveedor.repository.ProveedorRepository;
import com.ejemplo.msclienteproveedor.service.ProveedorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProveedorServiceImpl implements ProveedorService {

    private final ProveedorRepository repository;

    @Override
    public List<Proveedor> listar() {
        return repository.findAll();
    }

    @Override
    public Optional<Proveedor> buscarPorId(Integer id) {
        return repository.findById(id);
    }

    @Override
    public Proveedor guardar(Proveedor e) {
        validar(e);
        return repository.save(e);
    }

    @Override
    public Proveedor actualizar(Integer id, Proveedor e) {
        if (!repository.existsById(id)) {
            throw new NegocioException(HttpStatus.NOT_FOUND, "El registro no existe");
        }
        e.setId(id);
        validar(e);
        return repository.save(e);
    }

    @Override
    public void eliminar(Integer id) {
        repository.deleteById(id);
    }

    private void validar(Proveedor e) {
        if (e.getRuc() == null || e.getRuc().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El RUC del proveedor es obligatorio");
        }
        if (e.getRazonSocial() == null || e.getRazonSocial().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La razón social es obligatoria");
        }
    }
}
