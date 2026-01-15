
        package com.boule.banque.ega.services;

import com.boule.banque.ega.dto.user.ChangePasswordDTO;
import com.boule.banque.ega.dto.user.UserRequestDTO;
import com.boule.banque.ega.dto.user.UserResponseDTO;
import com.boule.banque.ega.dto.user.UserUpdateDTO;
import com.boule.banque.ega.enums.Role;
import com.boule.banque.ega.exceptions.client.ClientNotFoundException;
import com.boule.banque.ega.exceptions.user.InvalidPasswordException;
import com.boule.banque.ega.exceptions.user.UserNotFoundException;
import com.boule.banque.ega.exceptions.user.UsernameAlreadyExistsException;
import com.boule.banque.ega.mappers.UserMapper;
import com.boule.banque.ega.repositories.ClientRepository;
import com.boule.banque.ega.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 1. CREATE - Créer un utilisateur
     */
    public UserResponseDTO createUser(UserRequestDTO requestDTO) {
        log.info("Création d'un nouvel utilisateur : {}", requestDTO.getUsername());

        // Vérifier que le username n'existe pas déjà
        if (userRepository.findByUsername(requestDTO.getUsername()).isPresent()) {
            log.error("Username déjà existant : {}", requestDTO.getUsername());
            throw new UsernameAlreadyExistsException(requestDTO.getUsername());
        }

        // Si c'est un CLIENT, vérifier que le client existe
        com.boule.banque.ega.entities.Client client = null;
        if (requestDTO.getRole() != null &&
                ("CLIENT".equalsIgnoreCase(requestDTO.getRole().name()) ||
                        "ROLE_CLIENT".equalsIgnoreCase(requestDTO.getRole().name()))) {

            if (requestDTO.getClientId() == null) {
                throw new IllegalArgumentException("Le clientId est obligatoire pour un utilisateur CLIENT");
            }

            String clientIdStr = String.valueOf(requestDTO.getClientId());
            client = clientRepository.findById(clientIdStr)
                    .orElseThrow(() -> new ClientNotFoundException(clientIdStr));
        }

        // Créer l'utilisateur (instanciation simple, compatible avec l'entité présente)
        com.boule.banque.ega.entities.User user = new com.boule.banque.ega.entities.User();
        user.setUsername(requestDTO.getUsername());
        user.setPassword(passwordEncoder.encode(requestDTO.getPassword()));
        user.setRole(requestDTO.getRole());
        user.setActive(true);

        // Sauvegarder d'abord l'utilisateur
        com.boule.banque.ega.entities.User savedUser = userRepository.save(user);

        // Ensuite lier le client si nécessaire (client stocke userId)
        if (client != null) {
            client.setUserId(savedUser.getId());
            clientRepository.save(client);
        }

        log.info("Utilisateur créé avec succès. ID : {}", savedUser.getId());

        return userMapper.toResponseDTO(savedUser);
    }

    /**
     * 2. READ ALL - Récupérer tous les utilisateurs
     */
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        log.info("Récupération de tous les utilisateurs");

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * 3. READ BY ID - Récupérer un utilisateur par ID
     */
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(String id) {
        log.info("Recherche de l'utilisateur ID: {}", id);

        com.boule.banque.ega.entities.User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        return userMapper.toResponseDTO(user);
    }

    /**
     * 4. READ BY USERNAME
     */
    @Transactional(readOnly = true)
    public UserResponseDTO getUserByUsername(String username) {
        log.info("Recherche de l'utilisateur : {}", username);

        com.boule.banque.ega.entities.User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));

        return userMapper.toResponseDTO(user);
    }

    /**
     * 5. READ BY ROLE - Récupérer les utilisateurs par rôle
     *    Utilise findAll + filter si repository ne fournit pas findByRole.
     */
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getUsersByRole(Role role) {
        log.info("Récupération des utilisateurs avec le rôle : {}", role);

        return userRepository.findAll()
                .stream()
                .filter(u -> u.getRole() == role)
                .map(userMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * 6. UPDATE - Modifier un utilisateur
     */
    public UserResponseDTO updateUser(String id, UserUpdateDTO updateDTO) {
        log.info("Mise à jour de l'utilisateur ID: {}", id);

        com.boule.banque.ega.entities.User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Modifier le mot de passe si fourni
        if (updateDTO.getPassword() != null && !updateDTO.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(updateDTO.getPassword()));
        }

        // Activer/désactiver le compte
        if (updateDTO.getActive() != null) {
            user.setActive(updateDTO.getActive());
        }

        com.boule.banque.ega.entities.User updatedUser = userRepository.save(user);

        log.info("Utilisateur mis à jour avec succès");

        return userMapper.toResponseDTO(updatedUser);
    }

    /**
     * 7. CHANGE PASSWORD - Changer le mot de passe
     */
    public void changePassword(String id, ChangePasswordDTO changePasswordDTO) {
        log.info("Changement de mot de passe pour l'utilisateur ID: {}", id);

        com.boule.banque.ega.entities.User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Vérifier l'ancien mot de passe avec PasswordEncoder
        if (!passwordEncoder.matches(changePasswordDTO.getOldPassword(), user.getPassword())) {
            log.error("Ancien mot de passe incorrect pour l'utilisateur ID: {}", id);
            throw new InvalidPasswordException();
        }

        // Mettre à jour avec le nouveau mot de passe (hashé)
        user.setPassword(passwordEncoder.encode(changePasswordDTO.getNewPassword()));
        userRepository.save(user);

        log.info("Mot de passe changé avec succès pour l'utilisateur ID: {}", id);
    }

    /**
     * 8. DELETE - Supprimer un utilisateur
     */
    public void deleteUser(String id) {
        log.info("Suppression de l'utilisateur ID: {}", id);

        com.boule.banque.ega.entities.User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Si un client est lié via client.userId, le détacher
        Optional<com.boule.banque.ega.entities.Client> optClient = clientRepository.findAll()
                .stream()
                .filter(c -> c.getUserId() != null && c.getUserId().equals(user.getId()))
                .findFirst();

        if (optClient.isPresent()) {
            com.boule.banque.ega.entities.Client client = optClient.get();
            client.setUserId(null);
            clientRepository.save(client);
        }

        userRepository.delete(user);

        log.info("Utilisateur supprimé avec succès");
    }

    /**
     * 9. ACTIVATE/DEACTIVATE - Activer/désactiver un utilisateur
     */
    public UserResponseDTO toggleUserStatus(String id) {
        log.info("Changement du statut de l'utilisateur ID: {}", id);

        com.boule.banque.ega.entities.User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        user.setActive(!user.isActive());
        com.boule.banque.ega.entities.User updatedUser = userRepository.save(user);

        log.info("Statut de l'utilisateur modifié : {}", updatedUser.isActive() ? "Actif" : "Inactif");

        return userMapper.toResponseDTO(updatedUser);
    }

    /**
     * 10. UPDATE LAST LOGIN - Mettre à jour la dernière connexion
     *     Remarque : l'entité User actuelle ne contient pas de champ lastLogin.
     *     On loggue simplement l'événement sans modifier l'entité.
     */
    public void updateLastLogin(String id) {
        log.info("Mise à jour de la dernière connexion pour l'utilisateur ID: {}", id);

        com.boule.banque.ega.entities.User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        log.info("Last login not tracked on User entity; skipping DB update for user ID: {}", id);
    }

    /**
     * 11. COUNT - Compter les utilisateurs
     */
    @Transactional(readOnly = true)
    public long countUsers() {
        return userRepository.count();
    }

    /**
     * 12. COUNT BY ROLE - Compter les utilisateurs par rôle
     */
    @Transactional(readOnly = true)
    public long countUsersByRole(Role role) {
        return userRepository.findAll()
                .stream()
                .filter(u -> u.getRole() == role)
                .count();
    }
}
