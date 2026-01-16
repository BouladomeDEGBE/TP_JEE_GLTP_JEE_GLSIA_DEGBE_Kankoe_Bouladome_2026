package com.boule.banque.ega.exceptions.compte;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class CompteBloqueException extends RuntimeException {

    public CompteBloqueException(String compteId) {
        super(String.format("Le compte %s est bloqué. Aucune opération n'est autorisée.", compteId));
    }

    public CompteBloqueException(String compteId, String raison) {
        super(String.format("Le compte %s est bloqué. Raison: %s", compteId, raison));
    }
}