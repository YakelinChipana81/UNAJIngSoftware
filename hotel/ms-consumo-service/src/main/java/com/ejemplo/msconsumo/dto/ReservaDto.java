package com.ejemplo.msconsumo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/** Lo que interesa de una reserva de ms-reserva-service. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReservaDto {
    private Integer id;
    private String codigo;
    private String estado;
    private String habitacionNumero;
}
