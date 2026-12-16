package com.ejemplo.msconsumo.feign;

import com.ejemplo.msconsumo.dto.ReservaDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-reserva-service", path = "/reserva")
public interface ReservaFeign {
    @GetMapping("/{id}")
    ReservaDto buscarPorId(@PathVariable("id") Integer id);
}
