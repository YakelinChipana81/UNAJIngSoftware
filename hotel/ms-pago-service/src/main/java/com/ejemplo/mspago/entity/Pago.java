package com.ejemplo.mspago.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer reservaId;
    private String codigoReserva;
    private String huespedNombre;
    /** ADELANTO o SALDO */
    private String concepto;
    /** EFECTIVO, TARJETA, YAPE o PLIN */
    private String metodo;
    private Double monto;
    private LocalDateTime fecha;
}
