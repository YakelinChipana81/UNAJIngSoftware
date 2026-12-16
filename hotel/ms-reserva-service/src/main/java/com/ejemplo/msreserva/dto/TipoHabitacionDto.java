package com.ejemplo.msreserva.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TipoHabitacionDto {
    private Integer id;
    private String nombre;
    private Integer capacidad;
    private Double precioNoche;
    private String descripcion;
}
