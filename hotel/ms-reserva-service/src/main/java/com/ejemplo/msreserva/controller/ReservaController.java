package com.ejemplo.msreserva.controller;

import com.ejemplo.msreserva.dto.CheckoutRequest;
import com.ejemplo.msreserva.dto.CuentaResponse;
import com.ejemplo.msreserva.dto.HabitacionDto;
import com.ejemplo.msreserva.dto.ReservaRequest;
import com.ejemplo.msreserva.dto.ResumenReserva;
import com.ejemplo.msreserva.entity.Reserva;
import com.ejemplo.msreserva.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reserva")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService service;

    @GetMapping
    public ResponseEntity<List<Reserva>> listar(@RequestParam(required = false) String estado) {
        return ResponseEntity.ok(service.listar(estado));
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenReserva> resumen() {
        return ResponseEntity.ok(service.resumen());
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<HabitacionDto>> disponibles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ingreso,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate salida) {
        return ResponseEntity.ok(service.disponibles(ingreso, salida));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reserva> buscar(@PathVariable Integer id) {
        return service.buscarPorId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/cuenta")
    public ResponseEntity<CuentaResponse> cuenta(@PathVariable Integer id) {
        return ResponseEntity.ok(service.cuenta(id));
    }

    @PostMapping
    public ResponseEntity<Reserva> registrar(@RequestBody ReservaRequest request) {
        return ResponseEntity.ok(service.registrar(request));
    }

    @PostMapping("/{id}/checkin")
    public ResponseEntity<Reserva> checkin(@PathVariable Integer id) {
        return ResponseEntity.ok(service.checkin(id));
    }

    @PostMapping("/{id}/checkout")
    public ResponseEntity<Reserva> checkout(@PathVariable Integer id, @RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(service.checkout(id, request.metodoPago()));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<Reserva> cancelar(@PathVariable Integer id) {
        return ResponseEntity.ok(service.cancelar(id));
    }
}
