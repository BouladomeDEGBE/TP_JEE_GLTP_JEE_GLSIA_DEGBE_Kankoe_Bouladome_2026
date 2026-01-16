
        package com.boule.banque.ega.mappers;

import com.boule.banque.ega.dto.compte.CompteResponseDTO;
import com.boule.banque.ega.dto.compte.CompteSummaryDTO;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Collection;

@Component
public class CompteMapper {

    public CompteResponseDTO toResponseDTO(com.boule.banque.ega.entities.Compte entity) {
        if (entity == null) {
            return null;
        }

        String proprietaireId = tryGetProprietaireId(entity);
        String proprietaireNom = tryGetProprietaireNom(entity);
        String proprietaireEmail = tryGetProprietaireEmail(entity);
        int nombreTransactions = tryGetCollectionSize(entity, new String[]{"getTransactions", "getOperations", "getTransactionList"});

        Long proprietaireIdLong = null;
        if (proprietaireId != null) {
            try {
                proprietaireIdLong = Long.valueOf(proprietaireId);
            } catch (NumberFormatException ignored) {
                // laisser null si non convertible
            }
        }

        return CompteResponseDTO.builder()
                .numeroCompte(tryInvokeString(entity, "getNumeroCompte"))
                .typeCompte(tryInvoke(entity, "getTypeCompte"))
                .dateCreation(tryInvoke(entity, "getDateCreation"))
                .solde(tryInvoke(entity, "getSolde"))
                .proprietaireId(proprietaireIdLong)
                .proprietaireNom(proprietaireNom)
                .proprietaireEmail(proprietaireEmail)
                .nombreTransactions(nombreTransactions)
                .build();
    }

    public CompteSummaryDTO toSummaryDTO(com.boule.banque.ega.entities.Compte entity) {
        if (entity == null) {
            return null;
        }

        String proprietaireNom = tryGetProprietaireNom(entity);

        return CompteSummaryDTO.builder()
                .numeroCompte(tryInvokeString(entity, "getNumeroCompte"))
                .typeCompte(tryInvoke(entity, "getTypeCompte"))
                .solde(tryInvoke(entity, "getSolde"))
                .proprietaireNom(proprietaireNom)
                .build();
    }

    /* Helpers réflexifs */

    private String tryGetProprietaireId(Object entity) {
        // Essaye d'abord des getters qui retournent directement l'id
        String[] direct = {"getProprietaireId", "getOwnerId", "getClientId"};
        for (String name : direct) {
            String v = tryInvokeString(entity, name);
            if (v != null) return v;
        }

        // Sinon, récupère l'objet proprietaire puis son id
        Object proprietaire = tryInvokeObject(entity, "getProprietaire", "getOwner", "getClient");
        if (proprietaire != null) {
            String[] idNames = {"getId", "getIdCompte", "getClientId"};
            for (String idName : idNames) {
                String id = tryInvokeString(proprietaire, idName);
                if (id != null) return id;
            }
        }
        return null;
    }

    private String tryGetProprietaireNom(Object entity) {
        Object proprietaire = tryInvokeObject(entity, "getProprietaire", "getOwner", "getClient");
        if (proprietaire != null) {
            String[] nameGetters = {"getNomComplet", "getFullName", "getName"};
            for (String g : nameGetters) {
                String n = tryInvokeString(proprietaire, g);
                if (n != null) return n;
            }
        }
        return null;
    }

    private String tryGetProprietaireEmail(Object entity) {
        Object proprietaire = tryInvokeObject(entity, "getProprietaire", "getOwner", "getClient");
        if (proprietaire != null) {
            String[] emailGetters = {"getEmail", "getCourriel"};
            for (String g : emailGetters) {
                String e = tryInvokeString(proprietaire, g);
                if (e != null) return e;
            }
        }
        return null;
    }

    private int tryGetCollectionSize(Object entity, String[] candidateMethods) {
        for (String m : candidateMethods) {
            Object result = tryInvokeObject(entity, m);
            if (result instanceof Collection) {
                return ((Collection<?>) result).size();
            }
        }
        return 0;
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
