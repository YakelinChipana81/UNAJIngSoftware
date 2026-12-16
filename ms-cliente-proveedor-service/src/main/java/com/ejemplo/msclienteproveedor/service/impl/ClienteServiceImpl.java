package com.ejemplo.msclienteproveedor.service.impl;

import com.ejemplo.msclienteproveedor.entity.Cliente;
import com.ejemplo.msclienteproveedor.exception.NegocioException;
import com.ejemplo.msclienteproveedor.repository.ClienteRepository;
import com.ejemplo.msclienteproveedor.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository repository;

    @Override
    public List<Cliente> listar() {
        return repository.findAll();
    }

    @Override
    public Optional<Cliente> buscarPorId(Integer id) {
        return repository.findById(id);
    }

    @Override
    public Cliente guardar(Cliente e) {
        validar(e);
        return repository.save(e);
    }

    @Override
    public Cliente actualizar(Integer id, Cliente e) {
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

    private void validar(Cliente e) {
        if (e.getDocumento() == null || e.getDocumento().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El DNI/RUC del cliente es obligatorio");
        }
        if (e.getNombre() == null || e.getNombre().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El nombre del cliente es obligatorio");
        }
    }
}
