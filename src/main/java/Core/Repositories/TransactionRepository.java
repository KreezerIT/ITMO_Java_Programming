package Core.Repositories;

import Application.DTOs.TransactionDTO;
import Core.Entities.Transaction;

import java.util.Collection;
import java.util.UUID;

public interface TransactionRepository {
    void save(TransactionDTO transaction);

    Collection<Transaction> getByAccountId(UUID accountId);
}