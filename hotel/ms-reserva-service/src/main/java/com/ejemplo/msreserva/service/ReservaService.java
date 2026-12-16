package com.ejemplo.msreserva.service;

import com.ejemplo.msreserva.dto.CuentaResponse;
import com.ejemplo.msreserva.dto.HabitacionDto;
import com.ejemplo.msreserva.dto.ReservaRequest;
import com.ejemplo.msreserva.dto.ResumenReserva;
import com.ejemplo.msreserva.entity.Reserva;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservaService {
    List<Reserva> listar(String estado);
    Optional<Reserva> buscarPorId(Integer id);
    List<HabitacionDto> disponibles(LocalDate ingreso, LocalDate salida);
    Reserva registrar(ReservaRequest request);
    Reserva checkin(Integer id);
    CuentaResponse cuenta(Integer id);
    Reserva checkout(Integer id, String metodoPago);
    Reserva cancelar(Integer id);
    ResumenReserva resumen();
}
