package com.ejemplo.msreserva.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConsumoDto {
    private Integer id;
    private String servicioNombre;
    private String categoria;
    private Integer cantidad;
    private Double precioUnitario;
    private Double subtotal;
    private String fecha;
}
