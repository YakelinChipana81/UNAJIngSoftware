package com.ejemplo.msconsumo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class ServicioExtra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String nombre;
    /** ALIMENTOS, TOURS, LAVANDERIA, TRASLADOS u OTROS */
    private String categoria;
    private Double precio;
    private Boolean activo;
}
