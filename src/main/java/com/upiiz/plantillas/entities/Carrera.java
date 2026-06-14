package com.upiiz.plantillas.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "carreras")
public class Carrera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de la carrera es obligatorio")
    @Column(nullable = false, length = 120)
    private String nombre;

    @NotNull(message = "Los semestres son obligatorios")
    @Min(value = 1, message = "Debe tener al menos 1 semestre")
    @Column(nullable = false)
    private Integer semestres;

    @Column(length = 500)
    private String observaciones;

    public Carrera() {
    }

    public Carrera(String nombre, Integer semestres, String observaciones) {
        this.nombre = nombre;
        this.semestres = semestres;
        this.observaciones = observaciones;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getSemestres() {
        return semestres;
    }

    public void setSemestres(Integer semestres) {
        this.semestres = semestres;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
