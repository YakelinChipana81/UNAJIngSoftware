package com.ejemplo.mscompras.feign;

import com.ejemplo.mscompras.dto.MovimientoInventarioRequest;
import com.ejemplo.mscompras.dto.StockDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-inventario-service", path = "/inventario")
public interface InventarioFeign {
    @GetMapping("/{productoId}")
    StockDto stock(@PathVariable("productoId") Integer productoId);

    @PostMapping("/entrada")
    void entrada(@RequestBody MovimientoInventarioRequest request);

    @PostMapping("/salida")
    void salida(@RequestBody MovimientoInventarioRequest request);
}
