package com.boule.banque.ega.controllers;

import com.boule.banque.ega.dto.user.ChangePasswordDTO;
import com.boule.banque.ega.dto.user.UserRequestDTO;
import com.boule.banque.ega.dto.user.UserResponseDTO;
import com.boule.banque.ega.dto.user.UserUpdateDTO;
import com.boule.banque.ega.enums.Role;
import com.boule.banque.ega.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(
            @Valid @RequestBody UserRequestDTO requestDTO) {

        log.info("Requête POST /api/users - Création d'un utilisateur");

        UserResponseDTO createdUser = userService.createUser(requestDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdUser);
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {

        log.info("Requête GET /api/users - Récupération de tous les utilisateurs");

        List<UserResponseDTO> users = userService.getAllUsers();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable String id) {  // ✅ String

        log.info("Requête GET /api/users/{} - Récupération de l'utilisateur", id);

        UserResponseDTO user = userService.getUserById(id);

        return ResponseEntity.ok(user);
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<UserResponseDTO> getUserByUsername(@PathVariable String username) {

        log.info("Requête GET /api/users/username/{} - Récupération de l'utilisateur", username);

        UserResponseDTO user = userService.getUserByUsername(username);

        return ResponseEntity.ok(user);
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserResponseDTO>> getUsersByRole(@PathVariable Role role) {

        List<UserResponseDTO> users = userService.getUsersByRole(role);

        return ResponseEntity.ok(users);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable String id,  // ✅ String
            @Valid @RequestBody UserUpdateDTO updateDTO) {

        log.info("Requête PUT /api/users/{} - Mise à jour de l'utilisateur", id);

        UserResponseDTO updatedUser = userService.updateUser(id, updateDTO);

        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/{id}/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @PathVariable String id,  // ✅ String
            @Valid @RequestBody ChangePasswordDTO changePasswordDTO) {

        log.info("Requête PUT /api/users/{}/change-password - Changement de mot de passe", id);

        userService.changePassword(id, changePasswordDTO);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Mot de passe changé avec succès");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable String id) {  // ✅ String

        log.info("Requête DELETE /api/users/{} - Suppression de l'utilisateur", id);

        userService.deleteUser(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Utilisateur supprimé avec succès");
        response.put("id", id);  // ✅ Pas de .toString() car déjà String

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<UserResponseDTO> toggleUserStatus(@PathVariable String id) {  // ✅ String

        log.info("Requête PATCH /api/users/{}/toggle-status - Changement de statut", id);

        UserResponseDTO user = userService.toggleUserStatus(id);

        return ResponseEntity.ok(user);
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> countUsers() {

        log.info("Requête GET /api/users/count - Comptage des utilisateurs");

        long count = userService.countUsers();

        Map<String, Long> response = new HashMap<>();
        response.put("count", count);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/count/role/{role}")
    public ResponseEntity<Map<String, Long>> countUsersByRole(@PathVariable Role role) {

        log.info("Requête GET /api/users/count/role/{} - Comptage par rôle", role);

        long count = userService.countUsersByRole(role);

        Map<String, Long> response = new HashMap<>();
        response.put("role", (long) role.ordinal());
        response.put("count", count);

        return ResponseEntity.ok(response);
    }
}