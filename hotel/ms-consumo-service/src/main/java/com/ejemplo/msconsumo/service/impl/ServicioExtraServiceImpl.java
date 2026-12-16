package com.ejemplo.msconsumo.service.impl;

import com.ejemplo.msconsumo.entity.ServicioExtra;
import com.ejemplo.msconsumo.exception.NegocioException;
import com.ejemplo.msconsumo.repository.ServicioExtraRepository;
import com.ejemplo.msconsumo.service.ServicioExtraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ServicioExtraServiceImpl implements ServicioExtraService {

    private static final Set<String> CATEGORIAS = Set.of("ALIMENTOS", "MINIBAR", "TOURS", "LAVANDERIA", "TRASLADOS", "OTROS");

    private final ServicioExtraRepository repository;

    @Override
    public List<ServicioExtra> listar() {
        return repository.findAllByOrderByCategoriaAscNombreAsc();
    }

    @Override
    public ServicioExtra guardar(ServicioExtra s) {
        validar(s);
        return repository.save(s);
    }

    @Override
    public ServicioExtra actualizar(Integer id, ServicioExtra s) {
        if (!repository.existsById(id)) {
            throw new NegocioException(HttpStatus.NOT_FOUND, "El servicio no existe");
        }
        s.setId(id);
        validar(s);
        return repository.save(s);
    }

    @Override
    public void eliminar(Integer id) {
        repository.deleteById(id);
    }

    private void validar(ServicioExtra s) {
        if (s.getNombre() == null || s.getNombre().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El nombre del servicio es obligatorio");
        }
        if (s.getPrecio() == null || s.getPrecio() <= 0) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El precio debe ser mayor a 0");
        }
        String cat = s.getCategoria() == null ? "OTROS" : s.getCategoria().toUpperCase();
        s.setCategoria(CATEGORIAS.contains(cat) ? cat : "OTROS");
        s.setNombre(s.getNombre().trim());
        if (s.getActivo() == null) {
            s.setActivo(true);
        }
    }
}
