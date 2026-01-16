package com.boule.banque.ega.exceptions.transaction;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException(String id) {
        super(String.format("Transaction non trouvée avec l'ID : %s", id));
    }

    public TransactionNotFoundException(String field, String value) {
        super(String.format("Transaction non trouvée avec %s : %s", field, value));
    }

    public TransactionNotFoundException(Long id) {
    }

    public static TransactionNotFoundException byReference(String reference) {
        return new TransactionNotFoundException("référence", reference);
    }

    public static TransactionNotFoundException byCompte(String compteId) {
        return new TransactionNotFoundException(
                String.format("Aucune transaction trouvée pour le compte : %s", compteId)
        );
    }

    public static TransactionNotFoundException byClient(String clientId) {
        return new TransactionNotFoundException(
                String.format("Aucune transaction trouvée pour le client : %s", clientId)
        );
    }
}