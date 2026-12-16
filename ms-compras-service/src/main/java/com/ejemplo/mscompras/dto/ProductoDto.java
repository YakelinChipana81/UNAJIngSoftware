package com.ejemplo.mscompras.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/** Producto tal como lo devuelve ms-catalogo-service. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductoDto {
    private Integer id;
    private String nombre;
    private Double precioVenta;
}
