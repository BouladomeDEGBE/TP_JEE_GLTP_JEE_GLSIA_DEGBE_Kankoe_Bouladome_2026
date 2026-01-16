package com.boule.banque.ega.exceptions.compte;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CompteNotFoundException extends RuntimeException {

    public CompteNotFoundException(String id) {
        super(String.format("Compte non trouvé avec l'ID : %s", id));
    }

    public CompteNotFoundException(String field, String value) {
        super(String.format("Compte non trouvé avec %s : %s", field, value));
    }

    // Factory methods pour différents scénarios
    public static CompteNotFoundException byNumero(String numeroCompte) {
        return new CompteNotFoundException("numéro de compte", numeroCompte);
    }

    public static CompteNotFoundException byClientId(String clientId) {
        return new CompteNotFoundException("ID client", clientId);
    }

    // Pour les opérations spécifiques
    public static CompteNotFoundException forOperation(String operation, String compteId) {
        return new CompteNotFoundException(
                String.format("Impossible de %s : compte %s non trouvé", operation, compteId)
        );
    }
}