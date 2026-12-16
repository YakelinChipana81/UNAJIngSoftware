package com.ejemplo.msreserva.feign;

import com.ejemplo.msreserva.dto.HuespedDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-huesped-service", path = "/huesped")
public interface HuespedFeign {
    @GetMapping("/{id}")
    HuespedDto buscarPorId(@PathVariable("id") Integer id);
}
