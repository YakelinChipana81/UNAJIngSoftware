package com.ejemplo.msconsumo.controller;

import com.ejemplo.msconsumo.dto.ConsumoRequest;
import com.ejemplo.msconsumo.entity.Consumo;
import com.ejemplo.msconsumo.service.ConsumoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/consumo")
@RequiredArgsConstructor
public class ConsumoController {

    private final ConsumoService service;

    @GetMapping
    public ResponseEntity<List<Consumo>> recientes() {
        return ResponseEntity.ok(service.recientes());
    }

    /** Lo usa ms-reserva-service para armar la cuenta del check-out. */
    @GetMapping("/reserva/{reservaId}")
    public ResponseEntity<List<Consumo>> porReserva(@PathVariable Integer reservaId) {
        return ResponseEntity.ok(service.porReserva(reservaId));
    }

    @PostMapping
    public ResponseEntity<Consumo> registrar(@RequestBody ConsumoRequest request) {
        return ResponseEntity.ok(service.registrar(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
