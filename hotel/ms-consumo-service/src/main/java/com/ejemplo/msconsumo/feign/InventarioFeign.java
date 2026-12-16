package com.ejemplo.msconsumo.feign;

import com.ejemplo.msconsumo.dto.MovimientoInsumoRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-inventario-hotel-service", path = "/insumo")
public interface InventarioFeign {
    @PostMapping("/salida")
    void salida(@RequestBody MovimientoInsumoRequest request);

    @PostMapping("/entrada")
    void entrada(@RequestBody MovimientoInsumoRequest request);
}
