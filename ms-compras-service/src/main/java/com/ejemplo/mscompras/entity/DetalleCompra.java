package com.ejemplo.mscompras.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class DetalleCompra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer productoId;
    private String productoNombre;
    private Integer cantidad;
    /** Costo unitario que cobra el proveedor. */
    private Double precioUnitario;
    private Double subtotal;
}
