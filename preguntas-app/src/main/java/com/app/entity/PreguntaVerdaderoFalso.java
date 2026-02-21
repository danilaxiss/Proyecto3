package com.app.entity;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("VERDADERO_FALSO")
public class PreguntaVerdaderoFalso extends Pregunta {

    // Tiene que permitir null, porque en la tabla también habrá preguntas de otros
    // tipos
    @Column(nullable = true)
    private Boolean respuestaCorrecta;

    public PreguntaVerdaderoFalso() {
    }

    public Boolean getRespuestaCorrecta() {
        return respuestaCorrecta;
    }

    public void setRespuestaCorrecta(Boolean respuestaCorrecta) {
        this.respuestaCorrecta = respuestaCorrecta;
    }

    /**
     * Alias for Thymeleaf template: ${pregunta.correcta}
     */
    @jakarta.persistence.Transient
    public Boolean getCorrecta() {
        return respuestaCorrecta;
    }
}
