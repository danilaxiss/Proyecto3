package com.app.dto;

import java.util.ArrayList;
import java.util.List;

public class RespuestaDTO {

    private Boolean respuestaVF;
    private Long opcionId;
    private List<Long> opcionIds = new ArrayList<>();

    public Boolean getRespuestaVF() {
        return respuestaVF;
    }

    public void setRespuestaVF(Boolean respuestaVF) {
        this.respuestaVF = respuestaVF;
    }

    public Long getOpcionId() {
        return opcionId;
    }

    public void setOpcionId(Long opcionId) {
        this.opcionId = opcionId;
    }

    public List<Long> getOpcionIds() {
        return opcionIds;
    }

    public void setOpcionIds(List<Long> opcionIds) {
        this.opcionIds = opcionIds;
    }
}
