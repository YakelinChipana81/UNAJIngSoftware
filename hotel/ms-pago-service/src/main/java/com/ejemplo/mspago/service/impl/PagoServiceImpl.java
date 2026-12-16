package com.ejemplo.mspago.service.impl;

import com.ejemplo.mspago.dto.ResumenPago;
import com.ejemplo.mspago.entity.Pago;
import com.ejemplo.mspago.exception.NegocioException;
import com.ejemplo.mspago.repository.PagoRepository;
import com.ejemplo.mspago.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PagoServiceImpl implements PagoService {

    private static final List<String> METODOS = List.of("EFECTIVO", "TARJETA", "YAPE", "PLIN");
    private static final Set<String> CONCEPTOS = Set.of("ADELANTO", "SALDO");

    private final PagoRepository repository;

    @Override
    public List<Pago> listar() {
        return repository.findAllByOrderByIdDesc();
    }

    @Override
    public List<Pago> porReserva(Integer reservaId) {
        return repository.findByReservaIdOrderByIdAsc(reservaId);
    }

    @Override
    public Pago registrar(Pago pago) {
        if (pago.getMonto() == null || pago.getMonto() <= 0) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El monto del pago debe ser mayor a 0");
        }
        String metodo = pago.getMetodo() == null ? "" : pago.getMetodo().toUpperCase();
        if (!METODOS.contains(metodo)) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Método de pago no válido");
        }
        String concepto = pago.getConcepto() == null ? "" : pago.getConcepto().toUpperCase();
        if (!CONCEPTOS.contains(concepto)) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Concepto de pago no válido");
        }
        pago.setId(null);
        pago.setMetodo(metodo);
        pago.setConcepto(concepto);
        pago.setMonto(redondear(pago.getMonto()));
        pago.setFecha(LocalDateTime.now());
        return repository.save(pago);
    }

    /** Solo lo usa ms-reserva-service para deshacer un pago si el check-out no pudo terminar. */
    @Override
    public void eliminar(Integer id) {
        repository.deleteById(id);
    }

    @Override
    public ResumenPago resumen() {
        List<Pago> pagos = repository.findAll();
        LocalDate hoy = LocalDate.now();
        Map<String, Double> porMetodo = new LinkedHashMap<>();
        METODOS.forEach(m -> porMetodo.put(m, 0.0));
        Map<LocalDate, Double> porDia = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            porDia.put(hoy.minusDays(i), 0.0);
        }
        double totalHoy = 0;
        double total = 0;
        long cantidadHoy = 0;
        for (Pago p : pagos) {
            total += p.getMonto();
            porMetodo.merge(p.getMetodo(), p.getMonto(), Double::sum);
            LocalDate dia = p.getFecha().toLocalDate();
            porDia.computeIfPresent(dia, (k, v) -> v + p.getMonto());
            if (dia.equals(hoy)) {
                totalHoy += p.getMonto();
                cantidadHoy++;
            }
        }
        porMetodo.replaceAll((k, v) -> redondear(v));
        List<ResumenPago.DiaTotal> dias = new ArrayList<>();
        porDia.forEach((d, v) -> dias.add(new ResumenPago.DiaTotal(d.toString(), redondear(v))));
        return new ResumenPago(redondear(totalHoy), redondear(total), cantidadHoy, porMetodo, dias);
    }

    private static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
