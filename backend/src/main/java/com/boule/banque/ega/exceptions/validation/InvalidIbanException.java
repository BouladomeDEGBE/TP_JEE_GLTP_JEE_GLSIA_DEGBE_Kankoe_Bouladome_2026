package com.boule.banque.ega.exceptions.validation;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidIbanException extends RuntimeException {

    public InvalidIbanException(String iban) {
        super(String.format("Le numéro IBAN '%s' est invalide", iban));
    }

    public InvalidIbanException(String iban, String raison) {
        super(String.format("Le numéro IBAN '%s' est invalide : %s", iban, raison));
    }
}