package com.boule.banque.ega.exceptions.user;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class UsernameAlreadyExistsException extends RuntimeException {

    public UsernameAlreadyExistsException(String username) {
        super(String.format("Le nom d'utilisateur '%s' est déjà utilisé", username));
    }

    public UsernameAlreadyExistsException(String username, String userId) {
        super(String.format(
                "Le nom d'utilisateur '%s' est déjà utilisé par l'utilisateur ID: %s",
                username, userId
        ));
    }
}