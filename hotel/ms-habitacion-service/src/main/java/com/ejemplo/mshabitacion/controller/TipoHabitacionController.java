package com.ejemplo.mshabitacion.controller;

import com.ejemplo.mshabitacion.entity.TipoHabitacion;
import com.ejemplo.mshabitacion.service.TipoHabitacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tipo-habitacion")
@RequiredArgsConstructor
public class TipoHabitacionController {

    private final TipoHabitacionService service;

    @GetMapping
    public ResponseEntity<List<TipoHabitacion>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoHabitacion> buscar(@PathVariable Integer id) {
        return service.buscarPorId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TipoHabitacion> guardar(@RequestBody TipoHabitacion tipo) {
        return ResponseEntity.ok(service.guardar(tipo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoHabitacion> actualizar(@PathVariable Integer id, @RequestBody TipoHabitacion tipo) {
        return ResponseEntity.ok(service.actualizar(id, tipo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
