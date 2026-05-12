package com.hotel.model;

import java.sql.Date;

public class Angajat extends Persoana {

    private int idAngajat;

    private String functie;

    private double salariu;

    private Date dataAngajarii;

    public Angajat(
            int idAngajat,
            String nume,
            String prenume,
            String functie,
            double salariu,
            Date dataAngajarii
    ) {

        super(
                nume,
                prenume
        );

        this.idAngajat = idAngajat;
        this.functie = functie;
        this.salariu = salariu;
        this.dataAngajarii = dataAngajarii;
    }

    public int getIdAngajat() {
        return idAngajat;
    }

    public String getFunctie() {
        return functie;
    }

    public double getSalariu() {
        return salariu;
    }

    public Date getDataAngajarii() {
        return dataAngajarii;
    }

    public double calculeazaSalariu() {

        return salariu;
    }

    @Override
    public String getInfo() {

        return getNume()
                + " "
                + getPrenume()
                + " "
                + functie;
    }
}