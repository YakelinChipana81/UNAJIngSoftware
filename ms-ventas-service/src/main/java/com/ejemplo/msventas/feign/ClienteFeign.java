package com.ejemplo.msventas.feign;

import com.ejemplo.msventas.dto.ClienteDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-cliente-proveedor-service", path = "/cliente")
public interface ClienteFeign {
    @GetMapping("/{id}")
    ClienteDto buscarPorId(@PathVariable("id") Integer id);
}
