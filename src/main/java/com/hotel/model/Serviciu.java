package com.hotel.model;

public class Serviciu {
    private int idServiciu;
    private String denumire;
    private double pret;

    public Serviciu(int idServiciu, String denumire, double pret) {
        this.idServiciu = idServiciu;
        this.denumire   = denumire;
        this.pret       = pret;
    }

    public int getIdServiciu()  { return idServiciu; }
    public String getDenumire() { return denumire; }
    public double getPret()     { return pret; }
}
