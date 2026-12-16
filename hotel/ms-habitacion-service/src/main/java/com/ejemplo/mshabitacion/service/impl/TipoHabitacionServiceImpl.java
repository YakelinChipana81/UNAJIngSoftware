package com.ejemplo.mshabitacion.service.impl;

import com.ejemplo.mshabitacion.entity.TipoHabitacion;
import com.ejemplo.mshabitacion.exception.NegocioException;
import com.ejemplo.mshabitacion.repository.HabitacionRepository;
import com.ejemplo.mshabitacion.repository.TipoHabitacionRepository;
import com.ejemplo.mshabitacion.service.TipoHabitacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TipoHabitacionServiceImpl implements TipoHabitacionService {

    private final TipoHabitacionRepository repository;
    private final HabitacionRepository habitacionRepository;

    @Override
    public List<TipoHabitacion> listar() {
        return repository.findAllByOrderByPrecioNocheAsc();
    }

    @Override
    public Optional<TipoHabitacion> buscarPorId(Integer id) {
        return repository.findById(id);
    }

    @Override
    public TipoHabitacion guardar(TipoHabitacion tipo) {
        validar(tipo);
        return repository.save(tipo);
    }

    @Override
    public TipoHabitacion actualizar(Integer id, TipoHabitacion tipo) {
        if (!repository.existsById(id)) {
            throw new NegocioException(HttpStatus.NOT_FOUND, "El tipo de habitación no existe");
        }
        tipo.setId(id);
        validar(tipo);
        return repository.save(tipo);
    }

    @Override
    public void eliminar(Integer id) {
        if (habitacionRepository.existsByTipoId(id)) {
            throw new NegocioException(HttpStatus.CONFLICT,
                    "No se puede eliminar: hay habitaciones de este tipo");
        }
        repository.deleteById(id);
    }

    private void validar(TipoHabitacion t) {
        if (t.getNombre() == null || t.getNombre().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El nombre del tipo es obligatorio");
        }
        if (t.getCapacidad() == null || t.getCapacidad() < 1) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La capacidad debe ser al menos 1 persona");
        }
        if (t.getPrecioNoche() == null || t.getPrecioNoche() <= 0) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La tarifa por noche debe ser mayor a 0");
        }
        t.setNombre(t.getNombre().trim());
    }
}
