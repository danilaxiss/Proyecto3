package com.app.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TestSessionDTO {

    private List<Long> preguntaIds = new ArrayList<>();
    private int indiceActual;
    private Map<Long, RespuestaDTO> respuestas = new LinkedHashMap<>();
    private TestConfigDTO config;

    public List<Long> getPreguntaIds() {
        return preguntaIds;
    }

    public void setPreguntaIds(List<Long> preguntaIds) {
        this.preguntaIds = preguntaIds;
    }

    public int getIndiceActual() {
        return indiceActual;
    }

    public void setIndiceActual(int indiceActual) {
        this.indiceActual = indiceActual;
    }

    public Map<Long, RespuestaDTO> getRespuestas() {
        return respuestas;
    }

    public void setRespuestas(Map<Long, RespuestaDTO> respuestas) {
        this.respuestas = respuestas;
    }

    public TestConfigDTO getConfig() {
        return config;
    }

    public void setConfig(TestConfigDTO config) {
        this.config = config;
    }
}
