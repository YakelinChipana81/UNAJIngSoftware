package com.ejemplo.mshuesped.service.impl;

import com.ejemplo.mshuesped.entity.Huesped;
import com.ejemplo.mshuesped.exception.NegocioException;
import com.ejemplo.mshuesped.repository.HuespedRepository;
import com.ejemplo.mshuesped.service.HuespedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HuespedServiceImpl implements HuespedService {

    private final HuespedRepository repository;

    @Override
    public List<Huesped> listar(String buscar) {
        List<Huesped> todos = repository.findAllByOrderByApellidosAscNombresAsc();
        if (buscar == null || buscar.isBlank()) {
            return todos;
        }
        String q = buscar.trim().toLowerCase(Locale.ROOT);
        return todos.stream().filter(h -> (h.getNombres() + " " + h.getApellidos() + " " + h.getDocumento())
                .toLowerCase(Locale.ROOT).contains(q)).toList();
    }

    @Override
    public Optional<Huesped> buscarPorId(Integer id) {
        return repository.findById(id);
    }

    @Override
    public Huesped guardar(Huesped h) {
        validar(h);
        if (repository.existsByDocumento(h.getDocumento())) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya hay un huésped con el documento " + h.getDocumento());
        }
        return repository.save(h);
    }

    @Override
    public Huesped actualizar(Integer id, Huesped h) {
        if (!repository.existsById(id)) {
            throw new NegocioException(HttpStatus.NOT_FOUND, "El huésped no existe");
        }
        h.setId(id);
        validar(h);
        if (repository.existsByDocumentoAndIdNot(h.getDocumento(), id)) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya hay un huésped con el documento " + h.getDocumento());
        }
        return repository.save(h);
    }

    @Override
    public void eliminar(Integer id) {
        repository.deleteById(id);
    }

    private void validar(Huesped h) {
        if (h.getDocumento() == null || h.getDocumento().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El documento es obligatorio");
        }
        if (h.getNombres() == null || h.getNombres().isBlank()
                || h.getApellidos() == null || h.getApellidos().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Nombres y apellidos son obligatorios");
        }
        h.setDocumento(h.getDocumento().trim());
        h.setNombres(h.getNombres().trim());
        h.setApellidos(h.getApellidos().trim());
    }
}
