package com.app.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes;

@Entity
@Table(name = "preguntas")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "tipo")
@JsonSubTypes({
        @JsonSubTypes.Type(value = PreguntaVerdaderoFalso.class, name = "VERDADERO_FALSO"),
        @JsonSubTypes.Type(value = PreguntaSeleccionUnica.class, name = "SELECCION_UNICA"),
        @JsonSubTypes.Type(value = PreguntaSeleccionMultiple.class, name = "SELECCION_MULTIPLE")
})
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String enunciado;

    // Tema opcional (para pruebas). OJO: si tu BD ya tiene tema_id NOT NULL,
    // tendrás que cambiarlo en MySQL con ALTER TABLE para que esto surta efecto.
    @ManyToOne(optional = true)
    @JoinColumn(name = "tema_id", nullable = true)
    private Tema tema;

    public Pregunta() {
    }

    public Pregunta(String enunciado) {
        this.enunciado = enunciado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public Tema getTema() {
        return tema;
    }

    public void setTema(Tema tema) {
        this.tema = tema;
    }

    @Transient
    public String getTipoVista() {
        return this.getClass().getSimpleName();
    }

}
