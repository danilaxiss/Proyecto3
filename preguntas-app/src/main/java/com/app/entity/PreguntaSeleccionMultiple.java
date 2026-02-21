package com.app.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@DiscriminatorValue("SELECCION_MULTIPLE")
public class PreguntaSeleccionMultiple extends Pregunta {

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Opcion> opciones = new ArrayList<>();

    public PreguntaSeleccionMultiple() {
    }

    public PreguntaSeleccionMultiple(String enunciado) {
        super(enunciado);
    }

    public List<Opcion> getOpciones() {
        return opciones;
    }

    public void setOpciones(List<Opcion> opciones) {
        this.opciones = opciones;
    }

    /**
     * Returns a set of indices of correct options (for the Thymeleaf edit form).
     */
    @Transient
    public Set<Integer> getCorrectas() {
        Set<Integer> correctas = new HashSet<>();
        for (int i = 0; i < opciones.size(); i++) {
            if (Boolean.TRUE.equals(opciones.get(i).getCorrecta())) {
                correctas.add(i);
            }
        }
        return correctas;
    }
}
