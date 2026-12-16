package com.ejemplo.mscompras.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProveedorDto {
    private Integer id;
    private String ruc;
    private String razonSocial;
}
