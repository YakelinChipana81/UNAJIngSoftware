package com.ejemplo.msventas.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class DetalleVenta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer productoId;
    private String productoNombre;
    private Integer cantidad;
    /** Precio de venta tomado del catálogo (no lo envía el cliente). */
    private Double precioUnitario;
    private Double subtotal;
}
