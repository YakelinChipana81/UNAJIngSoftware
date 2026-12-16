package com.ejemplo.msreserva.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PagoDto {
    private Integer id;
    private Integer reservaId;
    private String codigoReserva;
    private String huespedNombre;
    private String concepto;
    private String metodo;
    private Double monto;
}
