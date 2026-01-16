package com.boule.banque.ega.repositories;

import com.boule.banque.ega.entities.Client;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends MongoRepository<Client, String> {

    Optional<Client> findByCodeClient(String codeClient);

    Optional<Client> findByCin(String cin);

    Optional<Client> findByEmail(String email);

    boolean existsByEmail(String email);  // ✅ Méthode manquante ajoutée

    List<Client> findByNomContainingIgnoreCase(String nom);

    List<Client> findByActif(boolean actif);
}