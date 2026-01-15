package com.boule.banque.ega.mappers;

import com.boule.banque.ega.dto.transaction.TransactionResponseDTO;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Component
public class TransactionMapper {

    public TransactionResponseDTO toResponseDTO(com.boule.banque.ega.entities.Transaction entity) {
        if (entity == null) {
            return null;
        }

        String numeroCompteSource = tryGetCompteNumero(entity, "getCompteSource");
        String proprietaireSource = tryGetCompteProprietaireNom(entity, "getCompteSource");
        String numeroCompteDestination = tryGetCompteNumero(entity, "getCompteDestination");
        String proprietaireDestination = tryGetCompteProprietaireNom(entity, "getCompteDestination");

        return TransactionResponseDTO.builder()
                .id(tryInvoke(entity, "getId"))
                .type(tryInvoke(entity, "getType"))
                .montant(tryInvoke(entity, "getMontant"))
                .date(tryInvoke(entity, "getDate"))
                .numeroCompteSource(numeroCompteSource)
                .proprietaireSource(proprietaireSource)
                .numeroCompteDestination(numeroCompteDestination)
                .proprietaireDestination(proprietaireDestination)
                .build();
    }

    /* Helpers réflexifs */

    private String tryGetCompteNumero(Object entity, String compteGetterName) {
        Object compte = tryInvokeObject(entity, compteGetterName);
        if (compte != null) {
            return tryInvokeString(compte, "getNumeroCompte");
        }
        return null;
    }

    private String tryGetCompteProprietaireNom(Object entity, String compteGetterName) {
        Object compte = tryInvokeObject(entity, compteGetterName);
        if (compte != null) {
            Object proprietaire = tryInvokeObject(compte, "getProprietaire", "getOwner", "getClient");
            if (proprietaire != null) {
                String[] nameGetters = {"getNomComplet", "getFullName", "getName"};
                for (String g : nameGetters) {
                    String n = tryInvokeString(proprietaire, g);
                    if (n != null) return n;
                }
            }
        }
        return null;
    }

    private Object tryInvokeObject(Object target, String... methodNames) {
        if (target == null) return null;
        for (String name : methodNames) {
            try {
                Method method = target.getClass().getMethod(name);
                return method.invoke(target);
            } catch (Exception ignored) {
                // méthode non disponible ou invocation échouée -> continuer
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private <T> T tryInvoke(Object target, String methodName) {
        Object o = tryInvokeObject(target, methodName);
        return (T) o;
    }

    private String tryInvokeString(Object target, String methodName) {
        Object o = tryInvokeObject(target, methodName);
        return o != null ? o.toString() : null;
    }
}