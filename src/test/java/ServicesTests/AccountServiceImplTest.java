package ServicesTests;

import Application.Services.AccountServiceImpl;
import Application.Services.TransactionServiceImpl;
import Core.Exceptions.InvalidAccountException;
import Core.ValueObjects.CurrencyType;
import Core.ValueObjects.Money;
import Infrastructure.Persistance.AccountRepositoryImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepositoryImpl repository;

    @Mock
    private TransactionServiceImpl transactionServiceImpl;

    @InjectMocks
    private AccountServiceImpl accountServiceImpl;

    private UUID randomGUID = UUID.randomUUID();

    @Test
    void createAccount_ShouldThrowException_WhenCurrencyIsInvalid() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                accountServiceImpl.createAccount("12345678901234567890", "1234", "KOKO"));

        assertEquals("Invalid currency type: KOKO", exception.getMessage());
    }

    @Test
    void getBalance_ShouldThrowException_WhenAccountNotFound() throws SQLException {
        when(repository.getAccountDTObyNumber("12345678901234567890")).thenReturn(null);

        InvalidAccountException exception = assertThrows(InvalidAccountException.class, () ->
                accountServiceImpl.getBalance("12345678901234567890"));

        assertEquals("The account with number 12345678901234567890 is invalid or does not exist.", exception.getMessage());
    }

    @Test
    void deposit_ShouldThrowException_WhenAccountNotFound() throws SQLException {
        when(repository.getAccountbyNumber("12345678901234567890")).thenReturn(null);

        InvalidAccountException exception = assertThrows(InvalidAccountException.class, () ->
                accountServiceImpl.deposit("12345678901234567890", new Money(BigDecimal.TEN, CurrencyType.USD)));

        assertEquals("The account with number 12345678901234567890 is invalid or does not exist.", exception.getMessage());
    }

    @Test
    void withdraw_ShouldThrowException_WhenAccountNotFound() throws SQLException {
        when(repository.getAccountbyNumber("12345678901234567890")).thenReturn(null);

        InvalidAccountException exception = assertThrows(InvalidAccountException.class, () ->
                accountServiceImpl.withdraw("12345678901234567890", 100));

        assertEquals("The account with number 12345678901234567890 is invalid or does not exist.", exception.getMessage());
    }

    @Test
    void getDTOAccountDetails_ShouldThrowException_WhenAccountNotFound() throws SQLException {
        when(repository.getAccountbyNumber(Mockito.anyString())).thenReturn(null);

        InvalidAccountException exception = assertThrows(InvalidAccountException.class, () ->
                accountServiceImpl.getDTOAccountDetails(randomGUID));

        assertEquals("The account with number " + randomGUID + " is invalid or does not exist.", exception.getMessage());
    }

    @Test
    void verifyPin_ShouldThrowException_WhenAccountNumberIsNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                accountServiceImpl.verifyPin(null, "1234"));

        assertEquals("Account number cannot be null or empty.", exception.getMessage());
    }

    @Test
    void verifyPin_ShouldThrowException_WhenPinIsEmpty() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                accountServiceImpl.verifyPin("12345678901234567890", ""));

        assertEquals("Pin cannot be null or empty.", exception.getMessage());
    }

    @Test
    void checkByAccountNumber_ShouldThrowException_WhenAccountNumberIsNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                accountServiceImpl.checkByAccountNumber(null));

        assertEquals("Account number cannot be null or empty.", exception.getMessage());
    }

    @Test
    void getAccountTransactionsByViewModel_ShouldThrowException_WhenAccountNotFound() throws SQLException {
        when(repository.getAccountbyNumber("12345678901234567890")).thenReturn(null);

        InvalidAccountException exception = assertThrows(InvalidAccountException.class, () ->
                accountServiceImpl.getAccountTransactionsByViewModel("12345678901234567890"));

        assertEquals("The account with number 12345678901234567890 is invalid or does not exist.", exception.getMessage());
    }
}