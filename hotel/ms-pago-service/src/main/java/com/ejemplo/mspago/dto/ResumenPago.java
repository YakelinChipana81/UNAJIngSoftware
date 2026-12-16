package com.ejemplo.mspago.dto;

import java.util.List;
import java.util.Map;

public record ResumenPago(Double totalHoy, Double totalGeneral, Long cantidadHoy,
                          Map<String, Double> porMetodo, List<DiaTotal> ultimos7Dias) {

    public record DiaTotal(String fecha, Double total) {
    }
}
