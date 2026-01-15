package com.boule.banque.ega.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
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
    private String numeroCompte;  // Ex: TG01001XXXXXXX

    private TypeCompte typeCompte;
    private BigDecimal solde = BigDecimal.ZERO;
    private BigDecimal decouvertAutorise = BigDecimal.ZERO;
    private BigDecimal tauxInteret;

    // ⭐ Références par ID (pas de relations JPA)
    private String clientId;
    private String userId;  // Agent/employé qui a créé le compte

    private LocalDateTime dateCreation;
    private LocalDateTime dateDerniereOperation;
    private boolean actif = true;
    private boolean bloque = false;

    // Information sur la devise
    private String devise = "XOF";

    // Pour les comptes joints
    private Set<String> coTitulairesIds;  // IDs des co-titulaires

    // Métadonnées
    private String agence;
    private String guichet;
}