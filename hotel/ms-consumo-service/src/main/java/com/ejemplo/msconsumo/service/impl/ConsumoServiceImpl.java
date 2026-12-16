package com.ejemplo.msconsumo.service.impl;

import com.ejemplo.msconsumo.dto.ConsumoRequest;
import com.ejemplo.msconsumo.dto.MovimientoInsumoRequest;
import com.ejemplo.msconsumo.dto.ReservaDto;
import com.ejemplo.msconsumo.entity.Consumo;
import com.ejemplo.msconsumo.entity.ServicioExtra;
import com.ejemplo.msconsumo.exception.NegocioException;
import com.ejemplo.msconsumo.feign.InventarioFeign;
import com.ejemplo.msconsumo.feign.Remoto;
import com.ejemplo.msconsumo.feign.ReservaFeign;
import com.ejemplo.msconsumo.repository.ConsumoRepository;
import com.ejemplo.msconsumo.repository.ServicioExtraRepository;
import com.ejemplo.msconsumo.service.ConsumoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumoServiceImpl implements ConsumoService {

    private final ConsumoRepository repository;
    private final ServicioExtraRepository servicioRepository;
    private final ReservaFeign reservaFeign;
    private final InventarioFeign inventarioFeign;

    @Override
    public List<Consumo> recientes() {
        return repository.findTop20ByOrderByIdDesc();
    }

    @Override
    public List<Consumo> porReserva(Integer reservaId) {
        return repository.findByReservaIdOrderByIdAsc(reservaId);
    }

    /** Valida con ms-reserva-service (Feign) que el huésped esté hospedado antes de cargar el consumo. */
    @Override
    public Consumo registrar(ConsumoRequest request) {
        if (request.reservaId() == null || request.servicioId() == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "Seleccione la habitación y el servicio");
        }
        int cantidad = request.cantidad() == null ? 1 : request.cantidad();
        if (cantidad < 1) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La cantidad debe ser al menos 1");
        }
        ServicioExtra servicio = servicioRepository.findById(request.servicioId())
                .orElseThrow(() -> new NegocioException(HttpStatus.BAD_REQUEST, "El servicio no existe"));
        if (!Boolean.TRUE.equals(servicio.getActivo())) {
            throw new NegocioException(HttpStatus.CONFLICT, "El servicio " + servicio.getNombre() + " no está disponible");
        }
        ReservaDto reserva = Remoto.llamar("reservas", () -> reservaFeign.buscarPorId(request.reservaId()));
        if (reserva == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La reserva no existe");
        }
        if (!"HOSPEDADO".equals(reserva.getEstado())) {
            throw new NegocioException(HttpStatus.CONFLICT,
                    "Solo se cargan consumos a huéspedes hospedados (la reserva " + reserva.getCodigo()
                            + " está " + reserva.getEstado() + ")");
        }
        Consumo c = new Consumo();
        c.setReservaId(reserva.getId());
        c.setServicioId(servicio.getId());
        c.setServicioNombre(servicio.getNombre());
        c.setCategoria(servicio.getCategoria());
        c.setCantidad(cantidad);
        c.setPrecioUnitario(servicio.getPrecio());
        c.setSubtotal(Math.round(cantidad * servicio.getPrecio() * 100.0) / 100.0);
        c.setFecha(LocalDateTime.now());

        // Minibar: descontar del inventario (ms-inventario-hotel-service) ANTES de guardar
        if (servicio.getInsumoId() != null) {
            Remoto.ejecutar("inventario", () -> inventarioFeign.salida(new MovimientoInsumoRequest(
                    servicio.getInsumoId(), cantidad, "CONSUMO-HAB-" + reserva.getHabitacionNumero(),
                    "Consumo " + reserva.getCodigo())));
        }
        try {
            return repository.save(c);
        } catch (RuntimeException e) {
            devolverStock(servicio.getInsumoId(), cantidad, reserva.getCodigo());   // compensación
            throw e;
        }
    }

    @Override
    public void eliminar(Integer id) {
        Consumo c = repository.findById(id)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "El consumo no existe"));
        ReservaDto reserva = Remoto.llamar("reservas", () -> reservaFeign.buscarPorId(c.getReservaId()));
        if (reserva != null && !"HOSPEDADO".equals(reserva.getEstado())) {
            throw new NegocioException(HttpStatus.CONFLICT, "La cuenta ya fue cerrada: no se puede quitar el consumo");
        }
        Integer insumoId = servicioRepository.findById(c.getServicioId()).map(ServicioExtra::getInsumoId).orElse(null);
        if (insumoId != null) {
            // Primero se devuelve el stock; si el inventario no responde, el consumo no se borra
            Remoto.ejecutar("inventario", () -> inventarioFeign.entrada(new MovimientoInsumoRequest(
                    insumoId, c.getCantidad(), "DEVOLUCION", "Se anuló un consumo")));
        }
        repository.delete(c);
    }

    private void devolverStock(Integer insumoId, int cantidad, String codigo) {
        if (insumoId == null) {
            return;
        }
        try {
            inventarioFeign.entrada(new MovimientoInsumoRequest(insumoId, cantidad, "DEVOLUCION", "Falló el consumo " + codigo));
        } catch (RuntimeException ex) {
            log.error("No se pudo devolver el stock del insumo {}", insumoId, ex);
        }
    }
}
