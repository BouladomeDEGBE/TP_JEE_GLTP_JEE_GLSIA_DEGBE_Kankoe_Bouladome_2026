package com.boule.banque.ega.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.boule.banque.ega.enums.TypeTransaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    @Id
    private String id;

    @Indexed(unique = true)
    private String reference;  // Référence unique de transaction

    private TypeTransaction type;
    private BigDecimal montant;
    private BigDecimal soldeApres;

    // ⭐ Références par ID
    private String compteSourceId;      // Pour retrait/transfert
    private String compteDestinationId; // Pour dépôt/transfert

    // Pour faciliter les requêtes
    @Indexed
    private String clientId;
    @Indexed
    private String userId;  // Employé qui a effectué l'opération

    private String description;
    private String motif;
    private String moyenPaiement;  // Espèces, chèque, virement, etc.

    // Information de localisation
    private String agence;
    private String guichet;
    private String caissier;

    private LocalDateTime dateTransaction;
    private LocalDateTime dateEnregistrement;

    // Statut de la transaction
    private String statut = "COMPLETEE";  // COMPLETEE, ANNULEE, EN_ATTENTE

    // Pour les virements
    private String referenceVirement;
    private String banqueBeneficiaire;
    private String nomBeneficiaire;
}