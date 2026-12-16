package com.ejemplo.msconsumo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Consumo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer reservaId;
    private Integer servicioId;
    private String servicioNombre;
    private String categoria;
    private Integer cantidad;
    private Double precioUnitario;
    private Double subtotal;
    private LocalDateTime fecha;
}
