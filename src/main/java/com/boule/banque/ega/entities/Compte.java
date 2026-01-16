package com.boule.banque.ega.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.boule.banque.ega.enums.TypeCompte;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Document(collection = "comptes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Compte {
    @Id
    private String id;

    @Indexed(unique = true)
    private String numeroCompte;

    private TypeCompte typeCompte;
    private BigDecimal solde = BigDecimal.ZERO;
    private BigDecimal decouvertAutorise = BigDecimal.ZERO;
    private BigDecimal tauxInteret;

    // Référence au propriétaire (Client)
    @DBRef
    private Client proprietaire;

    private String clientId;
    private String userId;

    private LocalDateTime dateCreation;
    private LocalDateTime dateDerniereOperation;
    private boolean actif = true;
    private boolean bloque = false;

    private String devise = "XOF";

    private Set<String> coTitulairesIds;

    private String agence;
    private String guichet;

    // Méthodes métier
    public void crediter(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        this.solde = this.solde.add(montant);
        this.dateDerniereOperation = LocalDateTime.now();
    }

    public void debiter(BigDecimal montant) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        this.solde = this.solde.subtract(montant);
        this.dateDerniereOperation = LocalDateTime.now();
    }

    public boolean soldeEstSuffisant(BigDecimal montant) {
        BigDecimal soldeMinimum = this.decouvertAutorise.negate();
        BigDecimal nouveauSolde = this.solde.subtract(montant);
        return nouveauSolde.compareTo(soldeMinimum) >= 0;
    }
}