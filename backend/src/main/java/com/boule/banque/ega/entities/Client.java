
// java
        package com.boule.banque.ega.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.boule.banque.ega.enums.Sexe;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;

@Document(collection = "clients")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Client {
    @Id
    private String id;

    @Indexed(unique = true)
    private String codeClient;

    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String lieuNaissance;
    private String nationalite;
    private String profession;
    private String adresse;
    private String telephone;
    private String email;

    // Pour les documents d'identité
    private String cin;
    private LocalDate dateDelivranceCin;
    private String lieuDelivranceCin;

    private String passeport;
    private String permis;

    private Sexe sexe;
    private String situationFamiliale;
    private String nomConjoint;
    private Integer nombreEnfants;

    // Référence à l'utilisateur système
    private String userId;

    // IDs des comptes (embedding n'est pas recommandé ici)
    private Set<String> compteIds;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean actif = true;

    /**
     * Petit builder manuel compatible avec les usages de type Client.builder()...
     * (implémentation minimale, ajouter des champs si nécessaire)
     */
    public static ClientBuilder builder() {
        return new ClientBuilder();
    }

    public static class ClientBuilder {
        private String id;
        private String codeClient;
        private String nom;
        private String prenom;
        private LocalDate dateNaissance;
        private Sexe sexe;
        private String adresse;
        private String telephone;
        private String email;
        private Set<String> compteIds;
        private boolean actif = true;

        public ClientBuilder id(String id) {
            this.id = id;
            return this;
        }

        public ClientBuilder codeClient(String codeClient) {
            this.codeClient = codeClient;
            return this;
        }

        public ClientBuilder nom(String nom) {
            this.nom = nom;
            return this;
        }

        public ClientBuilder prenom(String prenom) {
            this.prenom = prenom;
            return this;
        }

        public ClientBuilder dateNaissance(LocalDate dateNaissance) {
            this.dateNaissance = dateNaissance;
            return this;
        }

        public ClientBuilder sexe(Sexe sexe) {
            this.sexe = sexe;
            return this;
        }

        public ClientBuilder adresse(String adresse) {
            this.adresse = adresse;
            return this;
        }

        public ClientBuilder telephone(String telephone) {
            this.telephone = telephone;
            return this;
        }

        public ClientBuilder email(String email) {
            this.email = email;
            return this;
        }

        public ClientBuilder compteIds(Set<String> compteIds) {
            this.compteIds = compteIds;
            return this;
        }

        public ClientBuilder actif(boolean actif) {
            this.actif = actif;
            return this;
        }

        public Client build() {
            Client c = new Client();
            c.setId(this.id);
            c.setCodeClient(this.codeClient);
            c.setNom(this.nom);
            c.setPrenom(this.prenom);
            c.setDateNaissance(this.dateNaissance);
            c.setSexe(this.sexe);
            c.setAdresse(this.adresse);
            c.setTelephone(this.telephone);
            c.setEmail(this.email);
            c.setCompteIds(this.compteIds);
            c.setActif(this.actif);
            return c;
        }
    }

    /**
     * Retourne la collection des IDs de comptes (vide si null).
     * Utilisé par les mappers qui vérifient la taille.
     */
    public Collection<String> getComptes() {
        if (this.compteIds == null || this.compteIds.isEmpty()) {
            return Collections.emptyList();
        }
        return new ArrayList<>(this.compteIds);
    }

    /**
     * Concatène nom et prénom de façon robuste.
     * Retourne null si les deux sont absents.
     */
    public String getNomComplet() {
        String n = this.nom != null ? this.nom.trim() : "";
        String p = this.prenom != null ? this.prenom.trim() : "";
        String full = (n + " " + p).trim();
        return full.isEmpty() ? null : full;
    }
}