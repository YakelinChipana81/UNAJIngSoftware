package com.ejemplo.mscompras.controller;

import com.ejemplo.mscompras.dto.CompraRequest;
import com.ejemplo.mscompras.entity.Compra;
import com.ejemplo.mscompras.service.CompraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/compra")
@RequiredArgsConstructor
public class CompraController {

    private final CompraService compraService;

    @GetMapping
    public ResponseEntity<List<Compra>> listar() {
        return ResponseEntity.ok(compraService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Compra> buscar(@PathVariable Integer id) {
        return compraService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Compra> registrar(@RequestBody CompraRequest request) {
        return ResponseEntity.ok(compraService.registrar(request));
    }
}
