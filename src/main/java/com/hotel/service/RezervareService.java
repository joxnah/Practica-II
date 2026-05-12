package com.hotel.service;

import com.hotel.dao.RezervareDAO;
import com.hotel.model.Rezervare;

public class RezervareService {

    private RezervareDAO dao =
            new RezervareDAO();

    public double calculeazaPret(
            double pretNoapte,
            int nopti
    ) {

        return pretNoapte * nopti;
    }

    public void addRezervare(
            Rezervare rezervare
    ) {

        dao.addRezervare(rezervare);
    }
}