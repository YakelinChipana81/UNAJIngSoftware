package com.ejemplo.mshabitacion.service.impl;

import com.ejemplo.mshabitacion.entity.Habitacion;
import com.ejemplo.mshabitacion.entity.TipoHabitacion;
import com.ejemplo.mshabitacion.exception.NegocioException;
import com.ejemplo.mshabitacion.repository.HabitacionRepository;
import com.ejemplo.mshabitacion.repository.TipoHabitacionRepository;
import com.ejemplo.mshabitacion.service.HabitacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class HabitacionServiceImpl implements HabitacionService {

    public static final Set<String> ESTADOS = Set.of("DISPONIBLE", "OCUPADA", "LIMPIEZA", "MANTENIMIENTO");

    private final HabitacionRepository repository;
    private final TipoHabitacionRepository tipoRepository;

    @Override
    public List<Habitacion> listar() {
        return repository.findAllByOrderByNumeroAsc();
    }

    @Override
    public Optional<Habitacion> buscarPorId(Integer id) {
        return repository.findById(id);
    }

    @Override
    public Habitacion guardar(Habitacion h) {
        validar(h);
        if (repository.existsByNumero(h.getNumero())) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya existe la habitación " + h.getNumero());
        }
        h.setEstado("DISPONIBLE");
        return repository.save(h);
    }

    @Override
    public Habitacion actualizar(Integer id, Habitacion h) {
        Habitacion actual = repository.findById(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "La habitación no existe"));
        h.setId(id);
        validar(h);
        if (repository.existsByNumeroAndIdNot(h.getNumero(), id)) {
            throw new NegocioException(HttpStatus.CONFLICT, "Ya existe la habitación " + h.getNumero());
        }
        h.setEstado(actual.getEstado());
        return repository.save(h);
    }

    @Override
    public Habitacion cambiarEstado(Integer id, String estado) {
        Habitacion h = repository.findById(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "La habitación no existe"));
        String nuevo = estado == null ? "" : estado.trim().toUpperCase();
        if (!ESTADOS.contains(nuevo)) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Estado no válido: " + estado);
        }
        h.setEstado(nuevo);
        return repository.save(h);
    }

    @Override
    public void eliminar(Integer id) {
        repository.findById(id).ifPresent(h -> {
            if ("OCUPADA".equals(h.getEstado())) {
                throw new NegocioException(HttpStatus.CONFLICT, "No se puede eliminar una habitación ocupada");
            }
            repository.delete(h);
        });
    }

    private void validar(Habitacion h) {
        if (h.getNumero() == null || h.getNumero().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El número de habitación es obligatorio");
        }
        if (h.getPiso() == null || h.getPiso() < 1) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El piso debe ser 1 o mayor");
        }
        Integer tipoId = h.getTipo() == null ? null : h.getTipo().getId();
        TipoHabitacion tipo = tipoId == null ? null : tipoRepository.findById(tipoId).orElse(null);
        if (tipo == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Seleccione un tipo de habitación válido");
        }
        h.setNumero(h.getNumero().trim());
        h.setTipo(tipo);
    }
}
