package com.ejemplo.mscaja.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class MovimientoCaja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private LocalDateTime fecha;
    /** INGRESO o EGRESO */
    private String tipo;
    private String concepto;
    private Double monto;
    /** Ej.: COMPRA-3, VENTA-7, APERTURA */
    private String referencia;
}
