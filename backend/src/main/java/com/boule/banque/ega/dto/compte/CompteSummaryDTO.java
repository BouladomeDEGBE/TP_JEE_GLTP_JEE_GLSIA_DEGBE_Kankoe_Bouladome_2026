package com.boule.banque.ega.dto.compte;

import com.boule.banque.ega.enums.TypeCompte;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompteSummaryDTO {

    private String numeroCompte;
    private TypeCompte typeCompte;
    private BigDecimal solde;
    private String proprietaireNom;
}