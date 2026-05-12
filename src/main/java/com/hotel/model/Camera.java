package com.hotel.model;

import com.hotel.enums.TipCamera;

public class Camera {

    private int idCamera;

    private int numar;

    private TipCamera tip;

    private double pretNoapte;

    private boolean disponibila;

    private int etaj;

    public Camera(
            int idCamera,
            int numar,
            TipCamera tip,
            double pretNoapte,
            boolean disponibila,
            int etaj
    ) {

        this.idCamera = idCamera;
        this.numar = numar;
        this.tip = tip;
        this.pretNoapte = pretNoapte;
        this.disponibila = disponibila;
        this.etaj = etaj;
    }

    public int getIdCamera() {
        return idCamera;
    }

    public int getNumar() {
        return numar;
    }

    public TipCamera getTip() {
        return tip;
    }

    public double getPretNoapte() {
        return pretNoapte;
    }

    public boolean isDisponibila() {
        return disponibila;
    }

    public int getEtaj() {
        return etaj;
    }
}