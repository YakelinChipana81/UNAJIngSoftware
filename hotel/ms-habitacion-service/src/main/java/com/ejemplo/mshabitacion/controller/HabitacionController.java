package com.ejemplo.mshabitacion.controller;

import com.ejemplo.mshabitacion.dto.EstadoRequest;
import com.ejemplo.mshabitacion.entity.Habitacion;
import com.ejemplo.mshabitacion.service.HabitacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/habitacion")
@RequiredArgsConstructor
public class HabitacionController {

    private final HabitacionService service;

    @Value("${server.port}")
    private String puerto;

    @GetMapping
    public ResponseEntity<List<Habitacion>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Habitacion> buscar(@PathVariable Integer id) {
        log.info("Habitación {} atendida por la instancia del puerto {}", id, puerto);
        return service.buscarPorId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Habitacion> guardar(@RequestBody Habitacion habitacion) {
        return ResponseEntity.ok(service.guardar(habitacion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Habitacion> actualizar(@PathVariable Integer id, @RequestBody Habitacion habitacion) {
        return ResponseEntity.ok(service.actualizar(id, habitacion));
    }

    /** Lo usa ms-reserva-service (check-in -> OCUPADA, check-out -> LIMPIEZA) y recepción. */
    @PutMapping("/{id}/estado")
    public ResponseEntity<Habitacion> cambiarEstado(@PathVariable Integer id, @RequestBody EstadoRequest request) {
        return ResponseEntity.ok(service.cambiarEstado(id, request.estado()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
