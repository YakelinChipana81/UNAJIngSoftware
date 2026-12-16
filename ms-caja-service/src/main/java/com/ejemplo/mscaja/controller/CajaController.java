package com.ejemplo.mscaja.controller;

import com.ejemplo.mscaja.dto.MovimientoRequest;
import com.ejemplo.mscaja.dto.SaldoResponse;
import com.ejemplo.mscaja.entity.MovimientoCaja;
import com.ejemplo.mscaja.service.CajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/caja")
@RequiredArgsConstructor
public class CajaController {

    private final CajaService cajaService;

    @GetMapping
    public ResponseEntity<List<MovimientoCaja>> listar() {
        return ResponseEntity.ok(cajaService.listar());
    }

    @GetMapping("/saldo")
    public ResponseEntity<SaldoResponse> saldo() {
        return ResponseEntity.ok(cajaService.saldo());
    }

    /** Entra dinero: ventas o apertura de caja. */
    @PostMapping("/ingreso")
    public ResponseEntity<MovimientoCaja> ingreso(@RequestBody MovimientoRequest request) {
        return ResponseEntity.ok(cajaService.ingreso(request));
    }

    /** Sale dinero: compras. Valida que haya saldo suficiente. */
    @PostMapping("/egreso")
    public ResponseEntity<MovimientoCaja> egreso(@RequestBody MovimientoRequest request) {
        return ResponseEntity.ok(cajaService.egreso(request));
    }
}
