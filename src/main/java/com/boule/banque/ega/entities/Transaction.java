package com.boule.banque.ega.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import com.boule.banque.ega.enums.TypeTransaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    @Id
    private Long id;  // ID auto-généré

    @Indexed(unique = true)
    private String reference;

    private TypeTransaction type;
    private BigDecimal montant;
    private BigDecimal soldeApres;

    // Références aux comptes (stockées comme objets pour compatibilité avec le mapper)
    @DBRef
    private Compte compteSource;

    @DBRef
    private Compte compteDestination;

    // Pour faciliter les requêtes
    @Indexed
    private String clientId;

    @Indexed
    private String userId;

    private String description;
    private String motif;
    private String moyenPaiement;

    private String agence;
    private String guichet;
    private String caissier;

    @Builder.Default
    private LocalDateTime date = LocalDateTime.now();

    private LocalDateTime dateEnregistrement;

    @Builder.Default
    private String statut = "COMPLETEE";

    private String referenceVirement;
    private String banqueBeneficiaire;
    private String nomBeneficiaire;
}