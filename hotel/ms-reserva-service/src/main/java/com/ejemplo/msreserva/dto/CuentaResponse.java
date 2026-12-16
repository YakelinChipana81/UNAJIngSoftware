package com.ejemplo.msreserva.dto;

import com.ejemplo.msreserva.entity.Reserva;

import java.util.List;

public record CuentaResponse(Reserva reserva, List<ConsumoDto> consumos, Double totalHospedaje,
                             Double totalConsumos, Double total, Double pagado, Double saldo) {
}
