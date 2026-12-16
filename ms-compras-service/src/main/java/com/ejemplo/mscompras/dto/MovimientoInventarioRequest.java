package com.ejemplo.mscompras.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
public class MovimientoInventarioRequest {
    private String referencia;
    private List<Item> items = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Integer productoId;
        private String productoNombre;
        private Integer cantidad;
    }
}
