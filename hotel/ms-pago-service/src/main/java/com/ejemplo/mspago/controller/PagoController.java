package com.ejemplo.mspago.controller;

import com.ejemplo.mspago.dto.ResumenPago;
import com.ejemplo.mspago.entity.Pago;
import com.ejemplo.mspago.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pago")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService service;

    @GetMapping
    public ResponseEntity<List<Pago>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenPago> resumen() {
        return ResponseEntity.ok(service.resumen());
    }

    @GetMapping("/reserva/{reservaId}")
    public ResponseEntity<List<Pago>> porReserva(@PathVariable Integer reservaId) {
        return ResponseEntity.ok(service.porReserva(reservaId));
    }

    @PostMapping
    public ResponseEntity<Pago> registrar(@RequestBody Pago pago) {
        return ResponseEntity.ok(service.registrar(pago));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
