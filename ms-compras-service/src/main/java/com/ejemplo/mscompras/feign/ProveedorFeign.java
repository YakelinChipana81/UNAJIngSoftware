package com.ejemplo.mscompras.feign;

import com.ejemplo.mscompras.dto.ProveedorDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-cliente-proveedor-service", path = "/proveedor")
public interface ProveedorFeign {
    @GetMapping("/{id}")
    ProveedorDto buscarPorId(@PathVariable("id") Integer id);
}
