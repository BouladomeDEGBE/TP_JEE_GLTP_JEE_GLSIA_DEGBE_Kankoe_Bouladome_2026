package com.boule.banque.ega.services;

import com.boule.banque.ega.dto.auth.AuthResponseDTO;
import com.boule.banque.ega.dto.auth.LoginRequestDTO;
import com.boule.banque.ega.repositories.ClientRepository;
import com.boule.banque.ega.repositories.UserRepository;
import com.boule.banque.ega.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ClientRepository clientRepository;

    /**
     * Authentifier un utilisateur et générer un token JWT
     */
    @Transactional
    public AuthResponseDTO login(LoginRequestDTO loginRequest) {

        try {
            // 1. VÉRIFICATION DE L'UTILISATEUR DANS LA BASE
            Optional<com.boule.banque.ega.entities.User> userOpt = userRepository.findByUsername(loginRequest.getUsername());

            if (userOpt.isEmpty()) {
                throw new RuntimeException("Utilisateur non trouvé");
            }

            com.boule.banque.ega.entities.User user = userOpt.get();

            // 2. VÉRIFICATION MANUELLE DU MOT DE PASSE
            boolean passwordMatches = passwordEncoder.matches(
                    loginRequest.getPassword(),
                    user.getPassword()
            );

            if (!passwordMatches) {
                throw new BadCredentialsException("Identifiants incorrects");
            }

            // 3. AUTHENTIFICATION SPRING SECURITY
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 4. GÉNÉRATION DU TOKEN JWT
            String token = tokenProvider.generateToken(authentication);

            // 5. CONSTRUCTION DE LA RÉPONSE
            // Convertir les IDs String en Long si nécessaire
            Long userIdLong = convertToLong(user.getId());

            AuthResponseDTO.AuthResponseDTOBuilder responseBuilder = AuthResponseDTO.builder()
                    .token(token)
                    .type("Bearer")
                    .userId(userIdLong)
                    .username(user.getUsername())
                    .role(user.getRole());

            // 6. RECHERCHE DU CLIENT ASSOCIÉ (si c'est un CLIENT)
            // Puisque User n'a pas de champ client, on cherche via userId
            if ("CLIENT".equalsIgnoreCase(user.getRole().name()) ||
                    "ROLE_CLIENT".equalsIgnoreCase(user.getRole().name())) {

                Optional<com.boule.banque.ega.entities.Client> clientOpt = clientRepository.findAll()
                        .stream()
                        .filter(c -> c.getUserId() != null && c.getUserId().equals(user.getId()))
                        .findFirst();

                if (clientOpt.isPresent()) {
                    com.boule.banque.ega.entities.Client client = clientOpt.get();
                    Long clientIdLong = convertToLong(client.getId());
                    responseBuilder
                            .clientId(clientIdLong)
                            .clientNom(client.getNomComplet());
                }
            }

            AuthResponseDTO response = responseBuilder.build();

            log.info("Authentification réussie pour l'utilisateur: {}", user.getUsername());

            return response;

        } catch (BadCredentialsException e) {
            log.error("Échec d'authentification: {}", e.getMessage());
            throw new RuntimeException("Identifiants incorrects: " + e.getMessage());

        } catch (Exception e) {
            log.error("Erreur lors de l'authentification", e);
            throw new RuntimeException("Erreur d'authentification: " + e.getMessage(), e);
        }
    }

    /**
     * Convertit un String en Long (pour compatibilité MongoDB ObjectId -> DTO Long)
     */
    private Long convertToLong(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            log.warn("Impossible de convertir '{}' en Long, retour null", value);
            return null;
        }
    }
}