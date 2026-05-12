package com.hotel.service;

import com.hotel.dao.CameraDAO;

public class CameraService {

    private CameraDAO dao =
            new CameraDAO();

    public void afisareCamereDisponibile() {

        dao.getCamereDisponibile();
    }
}