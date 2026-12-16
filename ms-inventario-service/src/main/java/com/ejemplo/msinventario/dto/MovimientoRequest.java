package com.ejemplo.msinventario.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MovimientoRequest {
    private String referencia;
    private List<Item> items = new ArrayList<>();

    @Data
    public static class Item {
        private Integer productoId;
        private String productoNombre;
        private Integer cantidad;
    }
}
