package Infrastructure.Services;

import Application.DTOs.AccountDTO;
import Core.Entities.Account;
import Core.Entities.Transaction;
import Core.Repositories.AccountRepository;
import Infrastructure.Interfaces.Logger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class AccountRepositoryWithLoggingImpl implements AccountRepository {
    private final AccountRepository innerRepository;
    private final Logger logger;

    public AccountRepositoryWithLoggingImpl(AccountRepository innerRepository, Logger logger) {
        this.innerRepository = innerRepository;
        this.logger = logger;
    }

    public AccountDTO getAccountDTObyNumber(String accountNumber) throws SQLException {
        logger.log("Fetching accountDTO with AccountNumber: " + accountNumber);
        return innerRepository.getAccountDTObyNumber(accountNumber);
    }

    public Account getAccountbyNumber(String accountNumber) throws SQLException {
        logger.log("Fetching account with AccountNumber: " + accountNumber);
        return innerRepository.getAccountbyNumber(accountNumber);
    }

    public List<Transaction> loadTransactions(UUID accountId, Connection connection) throws SQLException {
        logger.log("Fetching transactions of account with AccountNumber: " + accountId);
        return innerRepository.loadTransactions(accountId, connection);
    }

    public void save(Account account) throws SQLException {
        logger.log("Saving account with AccountNumber: " + account.accountNumber);
        innerRepository.save(account);
        logger.log("Account with AccountNumber: " + account.accountNumber + " saved successfully.");
    }

    public void update(Account account) throws SQLException {
        logger.log("Updating account with AccountNumber: " + account.accountNumber);
        innerRepository.update(account);
        logger.log("Account with AccountNumber: " + account.accountNumber + " updated successfully.");
    }

    public void delete(String accountNumber) throws SQLException {
        logger.log("Deleting account with AccountNumber: " + accountNumber);
        innerRepository.delete(accountNumber);
        logger.log("Account with AccountNumber: " + accountNumber + " deleted successfully.");
    }

    public boolean verifyAccountPin(String accountNumber, String pin) throws SQLException {
        logger.log("Verifying PIN for AccountNumber: " + accountNumber);
        boolean result = innerRepository.verifyAccountPin(accountNumber, pin);
        logger.log(result
                ? "PIN verification succeeded for AccountNumber: " + accountNumber
                : "PIN verification failed for AccountNumber: " + accountNumber);
        return result;
    }
}