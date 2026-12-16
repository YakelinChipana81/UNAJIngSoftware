package com.ejemplo.msinventario.controller;

import com.ejemplo.msinventario.dto.MovimientoRequest;
import com.ejemplo.msinventario.entity.MovimientoInventario;
import com.ejemplo.msinventario.entity.Stock;
import com.ejemplo.msinventario.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;

    @GetMapping
    public ResponseEntity<List<Stock>> listarStock() {
        return ResponseEntity.ok(inventarioService.listarStock());
    }

    @GetMapping("/movimientos")
    public ResponseEntity<List<MovimientoInventario>> movimientos() {
        return ResponseEntity.ok(inventarioService.listarMovimientos());
    }

    @GetMapping("/{productoId}")
    public ResponseEntity<Stock> stock(@PathVariable Integer productoId) {
        return ResponseEntity.ok(inventarioService.stockDe(productoId));
    }

    @PostMapping("/entrada")
    public ResponseEntity<List<MovimientoInventario>> entrada(@RequestBody MovimientoRequest request) {
        return ResponseEntity.ok(inventarioService.entrada(request));
    }

    @PostMapping("/salida")
    public ResponseEntity<List<MovimientoInventario>> salida(@RequestBody MovimientoRequest request) {
        return ResponseEntity.ok(inventarioService.salida(request));
    }
}
