package Core.Repositories;

import Application.DTOs.AccountDTO;
import Core.Entities.Account;
import Core.Entities.Transaction;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public interface AccountRepository {
    AccountDTO getAccountDTObyNumber(String accountNumber) throws SQLException;

    Account getAccountbyNumber(String accountNumber) throws SQLException;

    List<Transaction> loadTransactions(UUID accountId, Connection connection) throws SQLException;

    void update(Account account) throws SQLException;

    void save(Account account) throws SQLException;

    void delete(String accountNumber) throws SQLException;

    boolean verifyAccountPin(String accountNumber, String pin) throws SQLException;
}