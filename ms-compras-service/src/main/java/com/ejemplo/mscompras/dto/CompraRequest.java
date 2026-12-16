package com.ejemplo.mscompras.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CompraRequest {
    private Integer proveedorId;
    private List<Item> detalles = new ArrayList<>();

    @Data
    public static class Item {
        private Integer productoId;
        private Integer cantidad;
        private Double precioUnitario;
    }
}
