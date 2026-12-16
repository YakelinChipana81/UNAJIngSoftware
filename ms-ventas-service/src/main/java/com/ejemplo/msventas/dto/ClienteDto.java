package com.ejemplo.msventas.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClienteDto {
    private Integer id;
    private String documento;
    private String nombre;
}
