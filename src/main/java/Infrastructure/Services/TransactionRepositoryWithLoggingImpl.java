package Infrastructure.Services;

import Application.DTOs.TransactionDTO;
import Core.Entities.Transaction;
import Core.Repositories.TransactionRepository;
import Infrastructure.Interfaces.Logger;

import java.util.Collection;
import java.util.UUID;

public class TransactionRepositoryWithLoggingImpl implements TransactionRepository {
    private final TransactionRepository innerRepository;
    private final Logger logger;

    public TransactionRepositoryWithLoggingImpl(TransactionRepository innerRepository, Logger logger) {
        this.innerRepository = innerRepository;
        this.logger = logger;
    }

    public void save(TransactionDTO transaction) {
        logger.log("Saving transaction with Id: " + transaction.id + ", AccountId: " + transaction.accountid);
        innerRepository.save(transaction);
        logger.log("Transaction with Id: " + transaction.id + " saved successfully.");
    }

    public Collection<Transaction> getByAccountId(UUID accountId) {
        logger.log("Fetching transactions for AccountId: " + accountId);
        Collection<Transaction> transactions = innerRepository.getByAccountId(accountId);
        logger.log("Fetched " + transactions.size() + " transactions for AccountId: " + accountId);
        return transactions;
    }
}