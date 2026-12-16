package com.ejemplo.mscompras.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SaldoDto {
    private Double ingresos;
    private Double egresos;
    private Double saldo;
}
