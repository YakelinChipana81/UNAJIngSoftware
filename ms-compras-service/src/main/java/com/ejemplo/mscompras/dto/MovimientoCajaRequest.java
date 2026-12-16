package com.ejemplo.mscompras.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoCajaRequest {
    private Double monto;
    private String concepto;
    private String referencia;
}
