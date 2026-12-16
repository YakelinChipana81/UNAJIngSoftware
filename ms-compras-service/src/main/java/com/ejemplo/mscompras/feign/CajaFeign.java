package com.ejemplo.mscompras.feign;

import com.ejemplo.mscompras.dto.MovimientoCajaRequest;
import com.ejemplo.mscompras.dto.SaldoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-caja-service", path = "/caja")
public interface CajaFeign {
    @GetMapping("/saldo")
    SaldoDto saldo();

    @PostMapping("/ingreso")
    void ingreso(@RequestBody MovimientoCajaRequest request);

    @PostMapping("/egreso")
    void egreso(@RequestBody MovimientoCajaRequest request);
}
