package com.hotel.model;

public class RezervareServiciu {

    private int id;

    private int idRezervare;

    private int idServiciu;

    private int cantitate;

    private double subtotal;

    public RezervareServiciu(
            int id,
            int idRezervare,
            int idServiciu,
            int cantitate,
            double subtotal
    ) {

        this.id = id;
        this.idRezervare = idRezervare;
        this.idServiciu = idServiciu;
        this.cantitate = cantitate;
        this.subtotal = subtotal;
    }

    public int getId() {
        return id;
    }

    public int getIdRezervare() {
        return idRezervare;
    }

    public int getIdServiciu() {
        return idServiciu;
    }

    public int getCantitate() {
        return cantitate;
    }

    public double getSubtotal() {
        return subtotal;
    }
}