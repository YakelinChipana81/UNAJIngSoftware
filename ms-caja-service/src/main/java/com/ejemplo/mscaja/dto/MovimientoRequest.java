package com.ejemplo.mscaja.dto;

import lombok.Data;

@Data
public class MovimientoRequest {
    private Double monto;
    private String concepto;
    private String referencia;
}
