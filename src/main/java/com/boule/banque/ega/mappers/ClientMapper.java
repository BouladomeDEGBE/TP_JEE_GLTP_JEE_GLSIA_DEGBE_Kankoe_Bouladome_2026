package com.boule.banque.ega.mappers;

import com.boule.banque.ega.dto.client.ClientRequestDTO;
import com.boule.banque.ega.dto.client.ClientResponseDTO;
import com.boule.banque.ega.dto.client.ClientSummaryDTO;
import com.boule.banque.ega.entities.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    /**
     * Convertit ClientRequestDTO → ClientEntity
     * Utilisé lors de la création d'un client
     */
    public Client toEntity(ClientRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Client client = new Client();
        client.setNom(dto.getNom());
        client.setPrenom(dto.getPrenom());
        client.setDateNaissance(dto.getDateNaissance());
        client.setSexe(dto.getSexe());
        client.setAdresse(dto.getAdresse());
        client.setTelephone(dto.getTelephone());
        client.setEmail(dto.getEmail());
        client.setNationalite(dto.getNationalite());

        return client;
    }

    /**
     * Met à jour une entité existante avec les données du DTO
     * Utilisé lors de la modification
     */
    public void updateEntity(Client entity, ClientRequestDTO dto) {
        if (entity == null || dto == null) {
            return;
        }

        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setDateNaissance(dto.getDateNaissance());
        entity.setSexe(dto.getSexe());
        entity.setAdresse(dto.getAdresse());
        entity.setTelephone(dto.getTelephone());
        entity.setEmail(dto.getEmail());
        entity.setNationalite(dto.getNationalite());
    }

    /**
     * Convertit ClientEntity → ClientResponseDTO
     * Utilisé pour renvoyer les détails d'un client
     */
    public ClientResponseDTO toResponseDTO(Client entity) {
        if (entity == null) {
            return null;
        }

        return ClientResponseDTO.builder()
                .id(entity.getId() != null ? Long.valueOf(entity.getId()) : null)
                .nom(entity.getNom())
                .prenom(entity.getPrenom())
                .nomComplet(entity.getNomComplet())
                .dateNaissance(entity.getDateNaissance())
                .sexe(entity.getSexe())
                .adresse(entity.getAdresse())
                .telephone(entity.getTelephone())
                .email(entity.getEmail())
                .nationalite(entity.getNationalite())
                .nombreComptes(entity.getComptes() != null ? entity.getComptes().size() : 0)
                .build();
    }

    /**
     * Convertit ClientEntity → ClientSummaryDTO
     * Utilisé pour les listes (version allégée)
     */
    public ClientSummaryDTO toSummaryDTO(Client entity) {
        if (entity == null) {
            return null;
        }

        return ClientSummaryDTO.builder()
                .id(entity.getId() != null ? Long.valueOf(entity.getId()) : null)
                .nomComplet(entity.getNomComplet())
                .email(entity.getEmail())
                .telephone(entity.getTelephone())
                .nombreComptes(entity.getComptes() != null ? entity.getComptes().size() : 0)
                .build();
    }
}
