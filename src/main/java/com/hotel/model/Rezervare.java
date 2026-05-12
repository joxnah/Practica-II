package com.hotel.model;

import com.hotel.enums.StatusRezervare;

import java.sql.Date;

public class Rezervare {

    private int idRezervare;

    private int idClient;

    private int idCamera;

    private Date dataCheckIn;

    private Date dataCheckOut;

    private StatusRezervare status;

    private double pretTotal;

    public Rezervare(
            int idRezervare,
            int idClient,
            int idCamera,
            Date dataCheckIn,
            Date dataCheckOut,
            StatusRezervare status,
            double pretTotal
    ) {

        this.idRezervare = idRezervare;
        this.idClient = idClient;
        this.idCamera = idCamera;
        this.dataCheckIn = dataCheckIn;
        this.dataCheckOut = dataCheckOut;
        this.status = status;
        this.pretTotal = pretTotal;
    }

    public int getIdRezervare() {
        return idRezervare;
    }

    public int getIdClient() {
        return idClient;
    }

    public int getIdCamera() {
        return idCamera;
    }

    public Date getDataCheckIn() {
        return dataCheckIn;
    }

    public Date getDataCheckOut() {
        return dataCheckOut;
    }

    public StatusRezervare getStatus() {
        return status;
    }

    public double getPretTotal() {
        return pretTotal;
    }
}