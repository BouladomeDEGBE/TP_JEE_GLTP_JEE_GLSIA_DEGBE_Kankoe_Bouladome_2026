package com.boule.banque.ega.services;

import com.boule.banque.ega.entities.Compte;
import com.boule.banque.ega.repositories.CompteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompteService {

    private final CompteRepository compteRepository;

    // ⭐ Pas de @Transactional avec MongoDB (sauf pour les transactions multi-documents)
    public Compte createCompte(Compte compte) {
        // Générer le numéro de compte
        String numeroCompte = generateNumeroCompte();
        compte.setNumeroCompte(numeroCompte);

        return compteRepository.save(compte);
    }

    public Optional<Compte> findByNumeroCompte(String numeroCompte) {
        return compteRepository.findByNumeroCompte(numeroCompte);
    }

    public List<Compte> findByClientId(String clientId) {
        return compteRepository.findByClientId(clientId);
    }

    public Compte crediterCompte(String compteId, BigDecimal montant) {
        Compte compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RuntimeException("Compte non trouvé"));

        compte.setSolde(compte.getSolde().add(montant));
        compte.setDateDerniereOperation(java.time.LocalDateTime.now());

        return compteRepository.save(compte);
    }

    public Compte debiterCompte(String compteId, BigDecimal montant) {
        Compte compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RuntimeException("Compte non trouvé"));

        BigDecimal nouveauSolde = compte.getSolde().subtract(montant);

        // Vérifier le découvert autorisé
        if (nouveauSolde.compareTo(compte.getDecouvertAutorise().negate()) < 0) {
            throw new RuntimeException("Solde insuffisant");
        }

        compte.setSolde(nouveauSolde);
        compte.setDateDerniereOperation(java.time.LocalDateTime.now());

        return compteRepository.save(compte);
    }

    private String generateNumeroCompte() {
        // Utilisez IBAN4j ou votre logique de génération
        return "TG" + System.currentTimeMillis() % 10000000;
    }
}