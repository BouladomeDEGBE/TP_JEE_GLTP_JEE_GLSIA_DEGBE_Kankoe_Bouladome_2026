package com.boule.banque.ega.repositories;

import com.boule.banque.ega.entities.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findByCompteSourceId(String compteId);
    List<Transaction> findByCompteDestinationId(String compteId);
    List<Transaction> findByClientId(String clientId);
    List<Transaction> findByDateTransactionBetween(LocalDateTime start, LocalDateTime end);
    List<Transaction> findByType(String type);

    List<Transaction> findByNumeroCompteAndDateBetween(String numeroCompte, LocalDateTime dateDebut, LocalDateTime dateFin);
}