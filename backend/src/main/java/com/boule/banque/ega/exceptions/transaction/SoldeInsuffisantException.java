package com.boule.banque.ega.exceptions.transaction;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SoldeInsuffisantException extends RuntimeException {

    private final Map<String, Object> details = new HashMap<>();

    public SoldeInsuffisantException() {
        super("Solde insuffisant pour effectuer cette opération");
    }

    public SoldeInsuffisantException(String message) {
        super(message);
    }

    public SoldeInsuffisantException(String compteId, BigDecimal soldeActuel, BigDecimal montantDemande) {
        super(String.format(
                "Solde insuffisant sur le compte %s. Solde actuel: %s, Montant demandé: %s",
                compteId, soldeActuel, montantDemande
        ));

        this.details.put("compteId", compteId);
        this.details.put("soldeActuel", soldeActuel);
        this.details.put("montantDemande", montantDemande);
        this.details.put("deficit", montantDemande.subtract(soldeActuel));
    }

    public SoldeInsuffisantException(String compteId, BigDecimal soldeActuel,
                                     BigDecimal montantDemande, BigDecimal decouvertAutorise) {
        super(String.format(
                "Solde insuffisant sur le compte %s. Solde: %s, Découvert autorisé: %s, Montant: %s",
                compteId, soldeActuel, decouvertAutorise, montantDemande
        ));

        this.details.put("compteId", compteId);
        this.details.put("soldeActuel", soldeActuel);
        this.details.put("montantDemande", montantDemande);
        this.details.put("decouvertAutorise", decouvertAutorise);
        this.details.put("soldeMinimum", decouvertAutorise.negate());
    }

    public Map<String, Object> getDetails() {
        return details;
    }
}