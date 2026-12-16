package com.ejemplo.msreserva.feign;

import com.ejemplo.msreserva.dto.PagoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-pago-service", path = "/pago")
public interface PagoFeign {
    @PostMapping
    PagoDto registrar(@RequestBody PagoDto pago);

    @DeleteMapping("/{id}")
    void eliminar(@PathVariable("id") Integer id);
}
