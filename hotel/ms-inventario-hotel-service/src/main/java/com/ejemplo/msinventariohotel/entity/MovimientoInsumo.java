package com.ejemplo.msinventariohotel.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

/** Kárdex: cada entrada (reposición, devolución) o salida (consumo) de un insumo. */
@Entity
@Data
public class MovimientoInsumo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private LocalDateTime fecha;
    private Integer insumoId;
    private String insumoNombre;
    /** ENTRADA o SALIDA */
    private String tipo;
    private Integer cantidad;
    private Integer stockResultante;
    /** Ej.: CONSUMO-12, REPOSICION, DEVOLUCION-CONSUMO-12 */
    private String referencia;
    private String motivo;
}
