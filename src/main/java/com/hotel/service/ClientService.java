package com.hotel.service;

import com.hotel.dao.ClientDAO;
import com.hotel.model.Client;
import com.hotel.util.ValidationUtil;

public class ClientService {

    private ClientDAO dao =
            new ClientDAO();

    public void addClient(
            Client client
    ) {

        if (
                ValidationUtil.campGol(
                        client.getNume()
                )
        ) {

            System.out.println(
                    "Nume invalid!"
            );

            return;
        }

        if (
                !ValidationUtil.emailValid(
                        client.getEmail()
                )
        ) {

            System.out.println(
                    "Email invalid!"
            );

            return;
        }

        dao.addClient(client);
    }
}