package com.ejemplo.msinventariohotel.controller;

import com.ejemplo.msinventariohotel.dto.MovimientoRequest;
import com.ejemplo.msinventariohotel.dto.ResumenInventario;
import com.ejemplo.msinventariohotel.entity.Insumo;
import com.ejemplo.msinventariohotel.entity.MovimientoInsumo;
import com.ejemplo.msinventariohotel.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/insumo")
@RequiredArgsConstructor
public class InsumoController {

    private final InventarioService service;

    @GetMapping
    public ResponseEntity<List<Insumo>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenInventario> resumen() {
        return ResponseEntity.ok(service.resumen());
    }

    @GetMapping("/bajo-stock")
    public ResponseEntity<List<Insumo>> bajoStock() {
        return ResponseEntity.ok(service.bajoStock());
    }

    @GetMapping("/movimientos")
    public ResponseEntity<List<MovimientoInsumo>> movimientos() {
        return ResponseEntity.ok(service.movimientos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Insumo> buscar(@PathVariable Integer id) {
        return service.buscarPorId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Insumo> guardar(@RequestBody Insumo insumo) {
        return ResponseEntity.ok(service.guardar(insumo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Insumo> actualizar(@PathVariable Integer id, @RequestBody Insumo insumo) {
        return ResponseEntity.ok(service.actualizar(id, insumo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /** Reposición (recepción) o devolución (ms-consumo al anular un consumo). */
    @PostMapping("/entrada")
    public ResponseEntity<MovimientoInsumo> entrada(@RequestBody MovimientoRequest request) {
        return ResponseEntity.ok(service.entrada(request));
    }

    /** Descuento de stock (ms-consumo al cargar un consumo del minibar). */
    @PostMapping("/salida")
    public ResponseEntity<MovimientoInsumo> salida(@RequestBody MovimientoRequest request) {
        return ResponseEntity.ok(service.salida(request));
    }
}
