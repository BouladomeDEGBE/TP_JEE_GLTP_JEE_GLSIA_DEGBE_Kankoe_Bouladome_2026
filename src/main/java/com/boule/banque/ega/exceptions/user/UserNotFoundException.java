package com.boule.banque.ega.exceptions.user;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String id) {
        super(String.format("Utilisateur non trouvé avec l'ID : %s", id));
    }

    public UserNotFoundException(String field, String value) {
        super(String.format("Utilisateur non trouvé avec %s : %s", field, value));
    }

    // Factory methods pour différents scénarios
    public static UserNotFoundException byEmail(String email) {
        return new UserNotFoundException("email", email);
    }

    public static UserNotFoundException byUsername(String username) {
        return new UserNotFoundException("username", username);
    }

    public static UserNotFoundException byPhone(String phoneNumber) {
        return new UserNotFoundException("téléphone", phoneNumber);
    }

    // Pour les opérations spécifiques
    public static UserNotFoundException forOperation(String operation, String userId) {
        return new UserNotFoundException(
                String.format("Impossible de %s : utilisateur %s non trouvé", operation, userId)
        );
    }
}