package com.ejemplo.msinventario.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

/** Kárdex: cada entrada o salida de mercadería. */
@Entity
@Data
public class MovimientoInventario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private LocalDateTime fecha;
    private Integer productoId;
    private String productoNombre;
    /** ENTRADA o SALIDA */
    private String tipo;
    private Integer cantidad;
    private Integer stockResultante;
    private String referencia;
}
