package com.ejemplo.msreserva.feign;

import com.ejemplo.msreserva.dto.EstadoRequest;
import com.ejemplo.msreserva.dto.HabitacionDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "ms-habitacion-service", path = "/habitacion")
public interface HabitacionFeign {
    @GetMapping
    List<HabitacionDto> listar();

    @GetMapping("/{id}")
    HabitacionDto buscarPorId(@PathVariable("id") Integer id);

    @PutMapping("/{id}/estado")
    HabitacionDto cambiarEstado(@PathVariable("id") Integer id, @RequestBody EstadoRequest request);
}
