package com.boule.banque.ega.enums;

public enum TypeTransaction {
    DEPOT("Dépôt"),
    RETRAIT("Retrait"),
    VIREMENT("Virement"),
    PRELEVEMENT("Prélèvement"),
    FRAIS("Frais bancaires"),
    INTERET("Intérêts"),
    CHEQUE("Chèque"),
    REMBOURSEMENT("Remboursement");

    private final String libelle;

    TypeTransaction(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}