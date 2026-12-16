package com.ejemplo.msreserva.dto;

import java.time.LocalDate;

public record ReservaRequest(Integer huespedId, Integer habitacionId, LocalDate fechaIngreso, LocalDate fechaSalida,
                             Double adelanto, String metodoPago, String observacion) {
}
