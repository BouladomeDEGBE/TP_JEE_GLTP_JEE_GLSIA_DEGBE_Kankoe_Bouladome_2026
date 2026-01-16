package com.boule.banque.ega.exceptions.client;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(String id) {
        super(String.format("Client non trouvé avec l'ID : %s", id));
    }

    public ClientNotFoundException(String field, String value) {
        super(String.format("Client non trouvé avec %s : %s", field, value));
    }

    // Constructeur pour recherche par CIN
    public static ClientNotFoundException byCin(String cin) {
        return new ClientNotFoundException("CIN", cin);
    }

    // Constructeur pour recherche par email
    public static ClientNotFoundException byEmail(String email) {
        return new ClientNotFoundException("email", email);
    }

    // Constructeur pour recherche par code client
    public static ClientNotFoundException byCodeClient(String codeClient) {
        return new ClientNotFoundException("code client", codeClient);
    }
}