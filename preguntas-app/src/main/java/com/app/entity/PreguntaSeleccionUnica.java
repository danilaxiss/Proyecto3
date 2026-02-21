package com.app.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("SELECCION_UNICA")
public class PreguntaSeleccionUnica extends Pregunta {

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Opcion> opciones = new ArrayList<>();

    public PreguntaSeleccionUnica() {
    }

    public PreguntaSeleccionUnica(String enunciado) {
        super(enunciado);
    }

    public List<Opcion> getOpciones() {
        return opciones;
    }

    public void setOpciones(List<Opcion> opciones) {
        this.opciones = opciones;
    }

    /**
     * Returns the index of the correct option (for the Thymeleaf edit form).
     */
    @jakarta.persistence.Transient
    public int getCorrectaIndex() {
        for (int i = 0; i < opciones.size(); i++) {
            if (Boolean.TRUE.equals(opciones.get(i).getCorrecta())) {
                return i;
            }
        }
        return 0;
    }
}
