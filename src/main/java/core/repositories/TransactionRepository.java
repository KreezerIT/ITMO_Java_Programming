package core.repositories;

import application.dtos.TransactionDTO;
import core.entities.Transaction;

import java.util.Collection;
import java.util.UUID;

public interface TransactionRepository {
    void save(TransactionDTO transaction);

    Collection<Transaction> getByAccountId(UUID accountId);
}