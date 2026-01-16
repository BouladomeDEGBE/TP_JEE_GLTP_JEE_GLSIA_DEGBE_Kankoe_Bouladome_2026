package com.boule.banque.ega.enums;

public enum TypeCompte {
    COURANT("Compte courant"),
    EPARGNE("Compte épargne"),
    ENTREPRISE("Compte entreprise"),
    JOINT("Compte joint"),
    TERME("Compte à terme");

    private final String description;

    TypeCompte(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}