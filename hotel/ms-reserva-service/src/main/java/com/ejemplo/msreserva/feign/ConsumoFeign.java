package com.ejemplo.msreserva.feign;

import com.ejemplo.msreserva.dto.ConsumoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "ms-consumo-service", path = "/consumo")
public interface ConsumoFeign {
    @GetMapping("/reserva/{reservaId}")
    List<ConsumoDto> porReserva(@PathVariable("reservaId") Integer reservaId);
}
