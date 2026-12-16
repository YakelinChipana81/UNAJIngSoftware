package com.ejemplo.mshuesped.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Huesped {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /** DNI, pasaporte o carné de extranjería */
    @Column(unique = true)
    private String documento;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String email;
    /** Ciudad o país de procedencia */
    private String procedencia;
}
