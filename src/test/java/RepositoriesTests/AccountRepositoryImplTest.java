package RepositoriesTests;

import Core.Exceptions.DataMappingException;
import Infrastructure.Persistance.AccountRepositoryImpl;
import Core.Entities.Account;
import Core.Exceptions.AccountNotFoundException;
import Core.Exceptions.DatabaseOperationException;
import Core.ValueObjects.CurrencyType;
import Core.ValueObjects.Money;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.*;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountRepositoryImplTest {

    private AccountRepositoryImpl accountRepositoryImpl;
    private MockedStatic<DriverManager> mockedDriverManager;
    private Connection mockConnection;
    private PreparedStatement mockStatement;
    private ResultSet mockResultSet;

    private final Money testBalance = new Money(new BigDecimal("100.00"), CurrencyType.USD);
    private final UUID testAccountId = UUID.randomUUID();
    private final String testAccountNumberNotExist = "12345678901234567890";
    private final String testAccountNumberExist = "11111111111111111111";

    @BeforeEach
    void setUp() throws Exception {
        mockConnection = mock(Connection.class);
        mockStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);

        mockedDriverManager = mockStatic(DriverManager.class);
        mockedDriverManager.when(() -> DriverManager.getConnection(anyString())).thenReturn(mockConnection);

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);

        accountRepositoryImpl = new AccountRepositoryImpl("jdbc:postgresql://localhost:5432/testdb");
    }

    @AfterEach
    void tearDown() {
        if (mockedDriverManager != null) {
            mockedDriverManager.close();
        }
    }

    @Test
    void getAccountDTObyNumber_ShouldReturnNull_WhenNotExists() throws Exception {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        assertNull(accountRepositoryImpl.getAccountDTObyNumber(testAccountNumberNotExist));
    }

    @Test
    void save_ShouldThrowException_WhenSQLExceptionOccurs() throws Exception {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);

        doThrow(new SQLException("SQL error")).when(mockStatement).executeUpdate();

        Account testAccount = new Account(testAccountId, testAccountNumberNotExist, "1234", testBalance, null);

        DatabaseOperationException exception = assertThrows(DatabaseOperationException.class, () ->
                accountRepositoryImpl.save(testAccount));

        assertTrue(exception.getMessage().contains("Failed to save account"));
    }



    @Test
    void update_ShouldThrowAccountNotFoundException_WhenNoRowsAffected() throws Exception {
        when(mockStatement.executeUpdate()).thenReturn(0);

        Account testAccount = new Account(testAccountId, testAccountNumberNotExist, "1234", testBalance, null);

        assertThrows(AccountNotFoundException.class, () ->
                accountRepositoryImpl.update(testAccount));
    }

    @Test
    void delete_ShouldThrowAccountNotFoundException_WhenAccountDoesNotExist() throws Exception {
        when(mockStatement.executeUpdate()).thenReturn(0);

        assertThrows(AccountNotFoundException.class, () ->
                accountRepositoryImpl.delete(testAccountNumberNotExist));
    }

    @Test
    void checkAccountExistenceByNumber_ShouldReturnTrue_WhenAccountExists() throws Exception {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);

        assertTrue(accountRepositoryImpl.CheckAccountExistenceByNumber(testAccountNumberExist));
    }

    @Test
    void checkAccountExistenceByNumber_ShouldReturnFalse_WhenAccountDoesNotExist() throws Exception {
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        assertFalse(accountRepositoryImpl.CheckAccountExistenceByNumber(testAccountNumberNotExist));
    }

    @Test
    void checkAccountExistenceByNumber_ShouldThrowDataMappingException_WhenSQLExceptionOccurs() throws Exception {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);

        doThrow(new SQLException("SQL error")).when(mockStatement).executeQuery();

        DataMappingException exception = assertThrows(DataMappingException.class, () ->
                accountRepositoryImpl.CheckAccountExistenceByNumber(testAccountNumberNotExist)
        );

        assertTrue(exception.getMessage().contains("Error checking account existence"));
    }

}
