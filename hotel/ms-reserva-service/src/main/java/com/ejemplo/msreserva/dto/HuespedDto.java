package com.ejemplo.msreserva.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HuespedDto {
    private Integer id;
    private String documento;
    private String nombres;
    private String apellidos;
}
