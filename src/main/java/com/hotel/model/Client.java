package com.hotel.model;

import com.hotel.interfaces.Exportabil;

import java.sql.Date;

public class Client extends Persoana implements Exportabil {

    private int idClient;

    private String email;

    private String telefon;

    private Date dataNasterii;

    private int nrVizite;

    public Client(
            int idClient,
            String nume,
            String prenume,
            String email,
            String telefon,
            Date dataNasterii,
            int nrVizite
    ) {

        super(
                nume,
                prenume
        );

        this.idClient = idClient;
        this.email = email;
        this.telefon = telefon;
        this.dataNasterii = dataNasterii;
        this.nrVizite = nrVizite;
    }

    public int getIdClient() {
        return idClient;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefon() {
        return telefon;
    }

    public Date getDataNasterii() {
        return dataNasterii;
    }

    public int getNrVizite() {
        return nrVizite;
    }

    @Override
    public String getInfo() {

        return getNume()
                + " "
                + getPrenume()
                + " "
                + email;
    }

    @Override
    public void exportCSV() {

        System.out.println(
                "Export CSV..."
        );
    }

    @Override
    public void exportTXT() {

        System.out.println(
                "Export TXT..."
        );
    }
}