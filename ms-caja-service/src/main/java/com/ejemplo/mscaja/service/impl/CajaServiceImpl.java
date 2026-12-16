package com.ejemplo.mscaja.service.impl;

import com.ejemplo.mscaja.dto.MovimientoRequest;
import com.ejemplo.mscaja.dto.SaldoResponse;
import com.ejemplo.mscaja.entity.MovimientoCaja;
import com.ejemplo.mscaja.exception.NegocioException;
import com.ejemplo.mscaja.repository.MovimientoCajaRepository;
import com.ejemplo.mscaja.service.CajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CajaServiceImpl implements CajaService {

    private final MovimientoCajaRepository repository;

    @Override
    public List<MovimientoCaja> listar() {
        return repository.findAllByOrderByIdDesc();
    }

    @Override
    public SaldoResponse saldo() {
        double ingresos = redondear(repository.sumarPorTipo("INGRESO"));
        double egresos = redondear(repository.sumarPorTipo("EGRESO"));
        return new SaldoResponse(ingresos, egresos, redondear(ingresos - egresos));
    }

    @Override
    @Transactional
    public MovimientoCaja ingreso(MovimientoRequest request) {
        return registrar("INGRESO", request);
    }

    @Override
    @Transactional
    public synchronized MovimientoCaja egreso(MovimientoRequest request) {
        validar(request);
        double saldo = saldo().saldo();
        if (request.getMonto() > saldo) {
            throw new NegocioException(HttpStatus.CONFLICT, String.format(
                    "Saldo insuficiente en caja: hay S/ %.2f y se necesita S/ %.2f", saldo, request.getMonto()));
        }
        return registrar("EGRESO", request);
    }

    private MovimientoCaja registrar(String tipo, MovimientoRequest request) {
        validar(request);
        MovimientoCaja m = new MovimientoCaja();
        m.setFecha(LocalDateTime.now());
        m.setTipo(tipo);
        m.setMonto(redondear(request.getMonto()));
        m.setConcepto(request.getConcepto() == null || request.getConcepto().isBlank()
                ? tipo : request.getConcepto().trim());
        m.setReferencia(request.getReferencia());
        return repository.save(m);
    }

    private void validar(MovimientoRequest request) {
        if (request.getMonto() == null || request.getMonto() <= 0) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El monto debe ser mayor a 0");
        }
    }

    private static double redondear(Double valor) {
        return valor == null ? 0.0 : Math.round(valor * 100.0) / 100.0;
    }
}
