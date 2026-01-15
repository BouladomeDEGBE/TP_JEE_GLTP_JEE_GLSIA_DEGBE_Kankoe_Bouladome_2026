package com.boule.banque.ega.exceptions.user;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class InvalidPasswordException extends RuntimeException {

    public InvalidPasswordException() {
        super("Mot de passe incorrect");
    }

    public InvalidPasswordException(String message) {
        super(message);
    }

    public InvalidPasswordException(String userId, int attemptsRemaining) {
        super(String.format(
                "Mot de passe incorrect pour l'utilisateur %s. Tentatives restantes: %d",
                userId, attemptsRemaining
        ));
    }

    // Pour les règles de validation de mot de passe
    public static InvalidPasswordException weakPassword() {
        return new InvalidPasswordException(
                "Le mot de passe doit contenir au moins 8 caractères, " +
                        "une majuscule, une minuscule, un chiffre et un caractère spécial"
        );
    }

    public static InvalidPasswordException passwordMismatch() {
        return new InvalidPasswordException("Les mots de passe ne correspondent pas");
    }

    public static InvalidPasswordException oldPasswordIncorrect() {
        return new InvalidPasswordException("L'ancien mot de passe est incorrect");
    }
}