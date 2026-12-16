package com.ejemplo.msreserva.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String codigo;
    // copia de datos de ms-huesped-service y ms-habitacion-service al momento de reservar
    private Integer huespedId;
    private String huespedNombre;
    private String huespedDocumento;
    private Integer habitacionId;
    private String habitacionNumero;
    private String tipoHabitacion;
    private LocalDate fechaIngreso;
    private LocalDate fechaSalida;
    private Integer noches;
    private Double precioNoche;
    private Double totalHospedaje;
    private Double totalConsumos;
    private Double totalPagado;
    /** RESERVADA, HOSPEDADO, FINALIZADA o CANCELADA */
    private String estado;
    private String observacion;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaCheckin;
    private LocalDateTime fechaCheckout;
}
