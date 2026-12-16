package com.ejemplo.msventas.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class VentaRequest {
    private Integer clienteId;
    private List<Item> detalles = new ArrayList<>();

    @Data
    public static class Item {
        private Integer productoId;
        private Integer cantidad;
    }
}
