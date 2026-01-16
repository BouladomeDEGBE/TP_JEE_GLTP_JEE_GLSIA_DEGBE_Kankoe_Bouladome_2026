package com.boule.banque.ega.services;

import com.boule.banque.ega.dto.client.ClientRequestDTO;
import com.boule.banque.ega.dto.client.ClientResponseDTO;
import com.boule.banque.ega.dto.client.ClientSummaryDTO;
import com.boule.banque.ega.exceptions.client.ClientNotFoundException;
import com.boule.banque.ega.exceptions.client.EmailAlreadyExistsException;
import com.boule.banque.ega.mappers.ClientMapper;
import com.boule.banque.ega.repositories.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    /**
     * Créer un nouveau client
     */
    public ClientResponseDTO createClient(ClientRequestDTO requestDTO) {

        if (clientRepository.existsByEmail(requestDTO.getEmail())) {
            throw new EmailAlreadyExistsException(requestDTO.getEmail());
        }

        // Convertir DTO → Entity
        com.boule.banque.ega.entities.Client clientEntity = clientMapper.toEntity(requestDTO);

        // Sauvegarder en base de données
        com.boule.banque.ega.entities.Client savedClient = clientRepository.save(clientEntity);

        // Convertir Entity → DTO et retourner
        return clientMapper.toResponseDTO(savedClient);
    }

    /**
     * Récupérer tous les clients (version complète)
     */
    @Transactional(readOnly = true)
    public List<ClientResponseDTO> getAllClients() {

        return clientRepository.findAll()
                .stream()
                .map(clientMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer tous les clients (version résumée pour les listes)
     */
    @Transactional(readOnly = true)
    public List<ClientSummaryDTO> getAllClientsSummary() {
        log.info("Récupération de tous les clients (résumé)");

        return clientRepository.findAll()
                .stream()
                .map(clientMapper::toSummaryDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer un client par son ID
     * CHANGEMENT: id est maintenant String (MongoDB ObjectId)
     */
    @Transactional(readOnly = true)
    public ClientResponseDTO getClientById(String id) {

        com.boule.banque.ega.entities.Client client = clientRepository.findById(id)
                .orElseThrow(() -> {
                    return new ClientNotFoundException(id);
                });

        return clientMapper.toResponseDTO(client);
    }

    /**
     * Récupérer un client par son email
     */
    @Transactional(readOnly = true)
    public ClientResponseDTO getClientByEmail(String email) {

        com.boule.banque.ega.entities.Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> {
                    return new ClientNotFoundException("Client non trouvé avec l'email : " + email);
                });

        return clientMapper.toResponseDTO(client);
    }

    /**
     * Mettre à jour un client existant
     * CHANGEMENT: id est maintenant String (MongoDB ObjectId)
     */
    public ClientResponseDTO updateClient(String id, ClientRequestDTO requestDTO) {

        // Vérifier que le client existe
        com.boule.banque.ega.entities.Client existingClient = clientRepository.findById(id)
                .orElseThrow(() -> {
                    return new ClientNotFoundException(id);
                });

        // Vérifier que le nouvel email n'est pas déjà utilisé par un autre client
        if (!existingClient.getEmail().equals(requestDTO.getEmail()) &&
                clientRepository.existsByEmail(requestDTO.getEmail())) {
            throw new EmailAlreadyExistsException(requestDTO.getEmail());
        }

        // Mettre à jour l'entité avec les nouvelles données
        clientMapper.updateEntity(existingClient, requestDTO);

        // Sauvegarder les modifications
        com.boule.banque.ega.entities.Client updatedClient = clientRepository.save(existingClient);

        // Retourner le client mis à jour
        return clientMapper.toResponseDTO(updatedClient);
    }

    /**
     * Supprimer un client
     * CHANGEMENT: id est maintenant String (MongoDB ObjectId)
     */
    public void deleteClient(String id) {

        // Vérifier que le client existe
        if (!clientRepository.existsById(id)) {
            log.error("Impossible de supprimer : client non trouvé avec l'ID : {}", id);
            throw new ClientNotFoundException(id);
        }

        // Supprimer le client
        clientRepository.deleteById(id);

        log.info("Client supprimé avec succès. ID : {}", id);
    }

    /**
     * Compter le nombre total de clients
     */
    @Transactional(readOnly = true)
    public long countClients() {
        long count = clientRepository.count();
        log.info("Nombre total de clients : {}", count);
        return count;
    }

    /**
     * Vérifier si un client existe par son ID
     * CHANGEMENT: id est maintenant String (MongoDB ObjectId)
     */
    @Transactional(readOnly = true)
    public boolean clientExists(String id) {
        return clientRepository.existsById(id);
    }

    /**
     * Vérifier si un email est disponible
     */
    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email) {
        return !clientRepository.existsByEmail(email);
    }
}