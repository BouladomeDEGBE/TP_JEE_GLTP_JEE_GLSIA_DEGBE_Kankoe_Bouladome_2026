package com.boule.banque.ega.controllers;

import com.boule.banque.ega.entities.Compte;
import com.boule.banque.ega.services.CompteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/comptes")
@RequiredArgsConstructor
public class CompteController {

    private final CompteService compteService;

    @GetMapping("/{id}")
    public ResponseEntity<Compte> getCompte(@PathVariable String id) {
        // ⭐ Notez que l'ID est maintenant String
        return compteService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Compte>> getComptesByClient(@PathVariable String clientId) {
        List<Compte> comptes = compteService.findByClientId(clientId);
        return ResponseEntity.ok(comptes);
    }

    @PostMapping
    public ResponseEntity<Compte> createCompte(@RequestBody Compte compte) {
        Compte created = compteService.createCompte(compte);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/{compteId}/crediter")
    public ResponseEntity<Compte> crediterCompte(
            @PathVariable String compteId,
            @RequestParam BigDecimal montant) {
        Compte compte = compteService.crediterCompte(compteId, montant);
        return ResponseEntity.ok(compte);
    }
}