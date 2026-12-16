package com.ejemplo.msconsumo.controller;

import com.ejemplo.msconsumo.entity.ServicioExtra;
import com.ejemplo.msconsumo.service.ServicioExtraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/servicio")
@RequiredArgsConstructor
public class ServicioExtraController {

    private final ServicioExtraService service;

    @GetMapping
    public ResponseEntity<List<ServicioExtra>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping
    public ResponseEntity<ServicioExtra> guardar(@RequestBody ServicioExtra servicio) {
        return ResponseEntity.ok(service.guardar(servicio));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicioExtra> actualizar(@PathVariable Integer id, @RequestBody ServicioExtra servicio) {
        return ResponseEntity.ok(service.actualizar(id, servicio));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
