package com.ejemplo.mshuesped.controller;

import com.ejemplo.mshuesped.entity.Huesped;
import com.ejemplo.mshuesped.service.HuespedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/huesped")
@RequiredArgsConstructor
public class HuespedController {

    private final HuespedService service;

    @GetMapping
    public ResponseEntity<List<Huesped>> listar(@RequestParam(required = false) String buscar) {
        return ResponseEntity.ok(service.listar(buscar));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Huesped> buscar(@PathVariable Integer id) {
        return service.buscarPorId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Huesped> guardar(@RequestBody Huesped huesped) {
        return ResponseEntity.ok(service.guardar(huesped));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Huesped> actualizar(@PathVariable Integer id, @RequestBody Huesped huesped) {
        return ResponseEntity.ok(service.actualizar(id, huesped));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
