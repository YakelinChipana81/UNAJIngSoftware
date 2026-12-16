package com.ejemplo.msreserva.service.impl;

import com.ejemplo.msreserva.dto.ConsumoDto;
import com.ejemplo.msreserva.dto.CuentaResponse;
import com.ejemplo.msreserva.dto.EstadoRequest;
import com.ejemplo.msreserva.dto.HabitacionDto;
import com.ejemplo.msreserva.dto.HuespedDto;
import com.ejemplo.msreserva.dto.PagoDto;
import com.ejemplo.msreserva.dto.ReservaRequest;
import com.ejemplo.msreserva.dto.ResumenReserva;
import com.ejemplo.msreserva.entity.Reserva;
import com.ejemplo.msreserva.exception.NegocioException;
import com.ejemplo.msreserva.feign.ConsumoFeign;
import com.ejemplo.msreserva.feign.HabitacionFeign;
import com.ejemplo.msreserva.feign.HuespedFeign;
import com.ejemplo.msreserva.feign.PagoFeign;
import com.ejemplo.msreserva.feign.Remoto;
import com.ejemplo.msreserva.repository.ReservaRepository;
import com.ejemplo.msreserva.service.ReservaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Transacciones del hotel (coordina 4 microservicios por Feign):
 * RESERVAR  : huésped (ms-huesped) + habitación y tarifa (ms-habitacion) + fechas libres + adelanto (ms-pago)
 * CHECK-IN  : habitación debe estar DISPONIBLE -> pasa a OCUPADA (ms-habitacion)
 * CHECK-OUT : consumos (ms-consumo) + cobro del saldo (ms-pago) + habitación a LIMPIEZA (ms-habitacion)
 * Si un paso remoto falla se deshacen los anteriores (compensación).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {

    private static final Set<String> METODOS = Set.of("EFECTIVO", "TARJETA", "YAPE", "PLIN");
    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReservaRepository repository;
    private final HuespedFeign huespedFeign;
    private final HabitacionFeign habitacionFeign;
    private final ConsumoFeign consumoFeign;
    private final PagoFeign pagoFeign;

    @Override
    public List<Reserva> listar(String estado) {
        return estado == null || estado.isBlank()
                ? repository.findAllByOrderByIdDesc()
                : repository.findByEstadoOrderByIdDesc(estado.toUpperCase());
    }

    @Override
    public Optional<Reserva> buscarPorId(Integer id) {
        return repository.findById(id);
    }

    @Override
    public List<HabitacionDto> disponibles(LocalDate ingreso, LocalDate salida) {
        validarFechas(ingreso, salida);
        List<HabitacionDto> todas = Remoto.llamar("habitaciones", habitacionFeign::listar);
        Set<Integer> ocupadas = new HashSet<>(repository.habitacionesOcupadas(ingreso, salida));
        return todas == null ? List.of() : todas.stream()
                .filter(h -> !"MANTENIMIENTO".equals(h.getEstado()))
                .filter(h -> !ocupadas.contains(h.getId()))
                .toList();
    }

    @Override
    public synchronized Reserva registrar(ReservaRequest req) {
        if (req.huespedId() == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Seleccione un huésped");
        }
        if (req.habitacionId() == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Seleccione una habitación");
        }
        validarFechas(req.fechaIngreso(), req.fechaSalida());

        // 1. Huésped (ms-huesped-service)
        HuespedDto huesped = Remoto.llamar("huéspedes", () -> huespedFeign.buscarPorId(req.huespedId()));
        if (huesped == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El huésped no existe");
        }
        // 2. Habitación y tarifa (ms-habitacion-service)
        HabitacionDto hab = Remoto.llamar("habitaciones", () -> habitacionFeign.buscarPorId(req.habitacionId()));
        if (hab == null || hab.getTipo() == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La habitación no existe");
        }
        if ("MANTENIMIENTO".equals(hab.getEstado())) {
            throw new NegocioException(HttpStatus.CONFLICT, "La habitación " + hab.getNumero() + " está en mantenimiento");
        }
        // 3. Fechas libres (base de datos propia)
        if (!repository.cruces(hab.getId(), req.fechaIngreso(), req.fechaSalida()).isEmpty()) {
            throw new NegocioException(HttpStatus.CONFLICT,
                    "La habitación " + hab.getNumero() + " ya está reservada en esas fechas");
        }
        int noches = (int) ChronoUnit.DAYS.between(req.fechaIngreso(), req.fechaSalida());
        double precio = hab.getTipo().getPrecioNoche();
        double total = redondear(noches * precio);
        double adelanto = req.adelanto() == null ? 0 : redondear(req.adelanto());
        if (adelanto < 0 || adelanto > total) {
            throw new NegocioException(HttpStatus.BAD_REQUEST,
                    String.format("El adelanto debe estar entre S/ 0 y S/ %.2f", total));
        }
        if (adelanto > 0) {
            validarMetodo(req.metodoPago());
        }

        // 4. Guardar la reserva
        Reserva r = new Reserva();
        r.setHuespedId(huesped.getId());
        r.setHuespedNombre(huesped.getNombres() + " " + huesped.getApellidos());
        r.setHuespedDocumento(huesped.getDocumento());
        r.setHabitacionId(hab.getId());
        r.setHabitacionNumero(hab.getNumero());
        r.setTipoHabitacion(hab.getTipo().getNombre());
        r.setFechaIngreso(req.fechaIngreso());
        r.setFechaSalida(req.fechaSalida());
        r.setNoches(noches);
        r.setPrecioNoche(precio);
        r.setTotalHospedaje(total);
        r.setTotalConsumos(0.0);
        r.setTotalPagado(adelanto);
        r.setEstado("RESERVADA");
        r.setObservacion(req.observacion());
        r.setFechaRegistro(LocalDateTime.now());
        Reserva guardada = repository.save(r);
        guardada.setCodigo(String.format("RES-%05d", guardada.getId()));
        Reserva conCodigo = repository.save(guardada);

        // 5. Adelanto (ms-pago-service)
        if (adelanto > 0) {
            try {
                Remoto.llamar("pagos", () -> pagoFeign.registrar(pago(conCodigo, "ADELANTO", req.metodoPago(), adelanto)));
            } catch (RuntimeException e) {
                repository.delete(conCodigo);
                throw e;
            }
        }
        log.info("Reserva {} creada: hab {} del {} al {}", conCodigo.getCodigo(), hab.getNumero(),
                req.fechaIngreso(), req.fechaSalida());
        return conCodigo;
    }

    @Override
    public synchronized Reserva checkin(Integer id) {
        Reserva r = obtener(id);
        if (!"RESERVADA".equals(r.getEstado())) {
            throw new NegocioException(HttpStatus.CONFLICT, "Solo se hace check-in de reservas pendientes");
        }
        if (r.getFechaIngreso().isAfter(LocalDate.now())) {
            throw new NegocioException(HttpStatus.CONFLICT,
                    "La reserva empieza el " + r.getFechaIngreso().format(DMY) + ": aún no puede hacer check-in");
        }
        HabitacionDto hab = Remoto.llamar("habitaciones", () -> habitacionFeign.buscarPorId(r.getHabitacionId()));
        if (hab == null) {
            throw new NegocioException(HttpStatus.CONFLICT, "La habitación ya no existe");
        }
        switch (hab.getEstado()) {
            case "OCUPADA" -> throw new NegocioException(HttpStatus.CONFLICT,
                    "La habitación " + hab.getNumero() + " sigue ocupada");
            case "LIMPIEZA" -> throw new NegocioException(HttpStatus.CONFLICT,
                    "La habitación " + hab.getNumero() + " está en limpieza: márquela como disponible");
            case "MANTENIMIENTO" -> throw new NegocioException(HttpStatus.CONFLICT,
                    "La habitación " + hab.getNumero() + " está en mantenimiento");
            default -> { }
        }
        Remoto.llamar("habitaciones", () -> habitacionFeign.cambiarEstado(hab.getId(), new EstadoRequest("OCUPADA")));
        r.setEstado("HOSPEDADO");
        r.setFechaCheckin(LocalDateTime.now());
        try {
            return repository.save(r);
        } catch (RuntimeException e) {
            habitacionFeign.cambiarEstado(hab.getId(), new EstadoRequest("DISPONIBLE"));
            throw e;
        }
    }

    @Override
    public CuentaResponse cuenta(Integer id) {
        Reserva r = obtener(id);
        List<ConsumoDto> consumos = Remoto.llamar("consumos", () -> consumoFeign.porReserva(id));
        if (consumos == null) {
            consumos = List.of();
        }
        double totalConsumos = redondear(consumos.stream().mapToDouble(ConsumoDto::getSubtotal).sum());
        double total = redondear(r.getTotalHospedaje() + totalConsumos);
        double pagado = r.getTotalPagado() == null ? 0 : r.getTotalPagado();
        double saldo = "FINALIZADA".equals(r.getEstado()) ? 0 : redondear(Math.max(0, total - pagado));
        return new CuentaResponse(r, consumos, r.getTotalHospedaje(), totalConsumos, total, pagado, saldo);
    }

    @Override
    public synchronized Reserva checkout(Integer id, String metodoPago) {
        Reserva r = obtener(id);
        if (!"HOSPEDADO".equals(r.getEstado())) {
            throw new NegocioException(HttpStatus.CONFLICT, "Solo se hace check-out de huéspedes hospedados");
        }
        CuentaResponse cuenta = cuenta(id);
        PagoDto pago = null;
        // 1. Cobrar el saldo (ms-pago-service)
        if (cuenta.saldo() > 0) {
            validarMetodo(metodoPago);
            pago = Remoto.llamar("pagos", () -> pagoFeign.registrar(pago(r, "SALDO", metodoPago, cuenta.saldo())));
        }
        // 2. Habitación a limpieza (ms-habitacion-service)
        try {
            Remoto.llamar("habitaciones",
                    () -> habitacionFeign.cambiarEstado(r.getHabitacionId(), new EstadoRequest("LIMPIEZA")));
        } catch (RuntimeException e) {
            if (pago != null) {
                Integer pagoId = pago.getId();
                try {
                    pagoFeign.eliminar(pagoId);
                } catch (RuntimeException ex) {
                    log.error("No se pudo anular el pago {} de {}", pagoId, r.getCodigo(), ex);
                }
            }
            throw e;
        }
        // 3. Cerrar la cuenta
        r.setTotalConsumos(cuenta.totalConsumos());
        r.setTotalPagado(redondear(cuenta.pagado() + cuenta.saldo()));
        r.setEstado("FINALIZADA");
        r.setFechaCheckout(LocalDateTime.now());
        log.info("Check-out {}: cobrado S/ {}", r.getCodigo(), cuenta.saldo());
        return repository.save(r);
    }

    @Override
    public Reserva cancelar(Integer id) {
        Reserva r = obtener(id);
        if (!"RESERVADA".equals(r.getEstado())) {
            throw new NegocioException(HttpStatus.CONFLICT, "Solo se cancelan reservas que aún no hicieron check-in");
        }
        r.setEstado("CANCELADA");
        return repository.save(r);
    }

    @Override
    public ResumenReserva resumen() {
        LocalDate hoy = LocalDate.now();
        return new ResumenReserva(
                repository.countByEstado("RESERVADA"),
                repository.countByEstado("HOSPEDADO"),
                repository.countByEstadoAndFechaIngresoLessThanEqual("RESERVADA", hoy),
                repository.countByEstadoAndFechaSalidaLessThanEqual("HOSPEDADO", hoy),
                repository.countByEstado("FINALIZADA"));
    }

    private Reserva obtener(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "La reserva no existe"));
    }

    private void validarFechas(LocalDate ingreso, LocalDate salida) {
        if (ingreso == null || salida == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Indique las fechas de ingreso y salida");
        }
        if (ingreso.isBefore(LocalDate.now())) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La fecha de ingreso no puede ser anterior a hoy");
        }
        if (!salida.isAfter(ingreso)) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La salida debe ser al menos un día después del ingreso");
        }
    }

    private void validarMetodo(String metodo) {
        if (metodo == null || !METODOS.contains(metodo.toUpperCase())) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Seleccione un método de pago");
        }
    }

    private PagoDto pago(Reserva r, String concepto, String metodo, double monto) {
        PagoDto p = new PagoDto();
        p.setReservaId(r.getId());
        p.setCodigoReserva(r.getCodigo());
        p.setHuespedNombre(r.getHuespedNombre());
        p.setConcepto(concepto);
        p.setMetodo(metodo.toUpperCase());
        p.setMonto(monto);
        return p;
    }

    private static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
