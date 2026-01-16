package com.boule.banque.ega.repositories;

import com.boule.banque.ega.entities.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, Long> {

    List<Transaction> findByCompteSourceId(String compteId);

    List<Transaction> findByCompteDestinationId(String compteId);

    List<Transaction> findByClientId(String clientId);

    List<Transaction> findByClientIdAndDateBetween(String clientId, LocalDateTime dateDebut, LocalDateTime dateFin);

    List<Transaction> findByDateBetween(LocalDateTime start, LocalDateTime end);

    List<Transaction> findByType(String type);

    // Méthode pour trouver les transactions d'un compte (source OU destination)
    @Query("{ $or: [ { 'compteSource.numeroCompte': ?0 }, { 'compteDestination.numeroCompte': ?0 } ] }")
    List<Transaction> findByNumeroCompte(String numeroCompte);

    @Query("{ $or: [ { 'compteSource.numeroCompte': ?0 }, { 'compteDestination.numeroCompte': ?0 } ], 'date': { $gte: ?1, $lte: ?2 } }")
    List<Transaction> findByNumeroCompteAndDateBetween(String numeroCompte, LocalDateTime dateDebut, LocalDateTime dateFin);
}