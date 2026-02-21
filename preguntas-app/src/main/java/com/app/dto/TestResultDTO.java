package com.app.dto;

import java.util.ArrayList;
import java.util.List;

public class TestResultDTO {

    private int total;
    private int aciertos;
    private int fallos;
    private double porcentaje;
    private double notaSobre10;
    private List<TestResultItemDTO> items = new ArrayList<>();

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getAciertos() {
        return aciertos;
    }

    public void setAciertos(int aciertos) {
        this.aciertos = aciertos;
    }

    public int getFallos() {
        return fallos;
    }

    public void setFallos(int fallos) {
        this.fallos = fallos;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(double porcentaje) {
        this.porcentaje = porcentaje;
    }

    public double getNotaSobre10() {
        return notaSobre10;
    }

    public void setNotaSobre10(double notaSobre10) {
        this.notaSobre10 = notaSobre10;
    }

    public List<TestResultItemDTO> getItems() {
        return items;
    }

    public void setItems(List<TestResultItemDTO> items) {
        this.items = items;
    }
}
