package com.ejemplo.msreserva.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HabitacionDto {
    private Integer id;
    private String numero;
    private Integer piso;
    private String estado;
    private TipoHabitacionDto tipo;
}
