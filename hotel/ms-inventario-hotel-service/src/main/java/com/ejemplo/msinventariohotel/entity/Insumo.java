package com.ejemplo.msinventariohotel.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Insumo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(unique = true)
    private String nombre;
    /** MINIBAR, AMENITIES, LIMPIEZA o ALIMENTOS */
    private String categoria;
    /** unidad, botella, paquete, rollo… */
    private String unidad;
    private Integer stock;
    /** Por debajo de este número se muestra alerta de reposición */
    private Integer stockMinimo;
    private Double costoUnitario;
}
