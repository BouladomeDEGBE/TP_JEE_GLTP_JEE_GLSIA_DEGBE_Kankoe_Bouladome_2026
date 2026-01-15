package com.boule.banque.ega.exceptions.client;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super(String.format("L'email '%s' est déjà utilisé par un autre client", email));
    }

    public EmailAlreadyExistsException(String email, String clientId) {
        super(String.format("L'email '%s' est déjà utilisé par le client ID: %s", email, clientId));
    }
}