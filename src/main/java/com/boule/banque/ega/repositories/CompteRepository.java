package com.boule.banque.ega.repositories;

import com.boule.banque.ega.entities.Compte;
import com.boule.banque.ega.enums.TypeCompte;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CompteRepository extends MongoRepository<Compte, String> {
    Optional<Compte> findByNumeroCompte(String numeroCompte);
    List<Compte> findByClientId(String clientId);
    List<Compte> findByTypeCompte(TypeCompte typeCompte);
    List<Compte> findByActif(boolean actif);
    boolean existsByNumeroCompte(String numeroCompte);
}