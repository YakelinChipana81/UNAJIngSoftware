package com.ejemplo.mscompras.feign;

import com.ejemplo.mscompras.dto.ProductoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-catalogo-service", path = "/producto")
public interface ProductoFeign {
    @GetMapping("/{id}")
    ProductoDto buscarPorId(@PathVariable("id") Integer id);
}
