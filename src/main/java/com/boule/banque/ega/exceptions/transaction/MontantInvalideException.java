package com.boule.banque.ega.exceptions.transaction;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import java.math.BigDecimal;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class MontantInvalideException extends RuntimeException {

    public MontantInvalideException() {
        super("Le montant doit être positif");
    }

    public MontantInvalideException(String message) {
        super(message);
    }

    public MontantInvalideException(BigDecimal montant) {
        super(String.format("Le montant %s est invalide. Il doit être supérieur à zéro.", montant));
    }

    public MontantInvalideException(BigDecimal montant, BigDecimal limiteMin, BigDecimal limiteMax) {
        super(String.format(
                "Le montant %s est invalide. Doit être entre %s et %s",
                montant, limiteMin, limiteMax
        ));
    }

    public static MontantInvalideException zeroOrNegative() {
        return new MontantInvalideException("Le montant doit être supérieur à zéro");
    }

    public static MontantInvalideException exceedsLimit(BigDecimal montant, BigDecimal limite) {
        return new MontantInvalideException(
                String.format("Le montant %s dépasse la limite autorisée de %s", montant, limite)
        );
    }
}