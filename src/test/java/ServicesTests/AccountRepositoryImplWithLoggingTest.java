package ServicesTests;

import Application.DTOs.AccountDTO;
import Core.Entities.Account;
import Core.Entities.Transaction;
import Core.Repositories.AccountRepository;
import Infrastructure.Interfaces.Logger;
import Core.ValueObjects.Money;
import Core.ValueObjects.CurrencyType;
import Infrastructure.Services.AccountRepositoryWithLoggingImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AccountRepositoryImplWithLoggingTest {

    private AccountRepository mockRepository;
    private Logger mockLogger;
    private AccountRepositoryWithLoggingImpl repositoryWithLogging;
    private UUID accountId;
    private String accountNumber;
    private Account testAccount;
    private AccountDTO testAccountDTO;
    private Transaction testTransaction;

    @BeforeEach
    void setUp() {
        mockRepository = mock(AccountRepository.class);
        mockLogger = mock(Logger.class);
        repositoryWithLogging = new AccountRepositoryWithLoggingImpl(mockRepository, mockLogger);

        accountId = UUID.randomUUID();
        accountNumber = "123456";
        Money balance = new Money(BigDecimal.valueOf(1000), CurrencyType.USD);

        testAccount = new Account(accountId, accountNumber, "1234", balance, Collections.emptyList());
        testAccountDTO = new AccountDTO(accountId, accountNumber, balance, Collections.emptyList(), "1234");
        testTransaction = new Transaction(UUID.randomUUID(), null, balance, new java.util.Date(), accountNumber);
    }

    @Test
    void getAccountDTObyNumber_ShouldLogAndReturnAccountDTO() throws SQLException {
        when(mockRepository.getAccountDTObyNumber(accountNumber)).thenReturn(testAccountDTO);

        AccountDTO result = repositoryWithLogging.getAccountDTObyNumber(accountNumber);

        assertEquals(testAccountDTO, result);
        verify(mockLogger).log("Fetching accountDTO with AccountNumber: " + accountNumber);
        verify(mockRepository).getAccountDTObyNumber(accountNumber);
    }

    @Test
    void getAccountbyNumber_ShouldLogAndReturnAccount() throws SQLException {
        when(mockRepository.getAccountbyNumber(accountNumber)).thenReturn(testAccount);

        Account result = repositoryWithLogging.getAccountbyNumber(accountNumber);

        assertEquals(testAccount, result);
        verify(mockLogger).log("Fetching account with AccountNumber: " + accountNumber);
        verify(mockRepository).getAccountbyNumber(accountNumber);
    }

    @Test
    void loadTransactions_ShouldLogAndReturnTransactions() throws SQLException {
        Connection mockConnection = mock(Connection.class);
        List<Transaction> transactions = List.of(testTransaction);
        when(mockRepository.loadTransactions(accountId, mockConnection)).thenReturn(transactions);

        List<Transaction> result = repositoryWithLogging.loadTransactions(accountId, mockConnection);

        assertEquals(transactions, result);
        verify(mockLogger).log("Fetching transactions of account with AccountNumber: " + accountId);
        verify(mockRepository).loadTransactions(accountId, mockConnection);
    }

    @Test
    void save_ShouldLogBeforeAndAfterSaving() throws SQLException {
        repositoryWithLogging.save(testAccount);

        verify(mockLogger).log("Saving account with AccountNumber: " + accountNumber);
        verify(mockRepository).save(testAccount);
        verify(mockLogger).log("Account with AccountNumber: " + accountNumber + " saved successfully.");
    }

    @Test
    void update_ShouldLogBeforeAndAfterUpdating() throws SQLException {
        repositoryWithLogging.update(testAccount);

        verify(mockLogger).log("Updating account with AccountNumber: " + accountNumber);
        verify(mockRepository).update(testAccount);
        verify(mockLogger).log("Account with AccountNumber: " + accountNumber + " updated successfully.");
    }

    @Test
    void delete_ShouldLogBeforeAndAfterDeleting() throws SQLException {
        repositoryWithLogging.delete(accountNumber);

        verify(mockLogger).log("Deleting account with AccountNumber: " + accountNumber);
        verify(mockRepository).delete(accountNumber);
        verify(mockLogger).log("Account with AccountNumber: " + accountNumber + " deleted successfully.");
    }

    @Test
    void verifyAccountPin_ShouldLogAndReturnResult() throws SQLException {
        when(mockRepository.verifyAccountPin(accountNumber, "1234")).thenReturn(true);

        boolean result = repositoryWithLogging.verifyAccountPin(accountNumber, "1234");

        assertEquals(true, result);
        verify(mockLogger).log("Verifying PIN for AccountNumber: " + accountNumber);
        verify(mockRepository).verifyAccountPin(accountNumber, "1234");
        verify(mockLogger).log("PIN verification succeeded for AccountNumber: " + accountNumber);
    }
}
