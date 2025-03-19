package Application.Services;

import Application.DTOs.AccountDTO;
import Application.Interfaces.AccountService;
import Core.Entities.Account;
import Core.Exceptions.InvalidAccountException;
import Core.ValueObjects.CurrencyType;
import Core.ValueObjects.Money;
import Infrastructure.Persistance.AccountRepositoryImpl;
import Infrastructure.Presentation.ViewModels.TransactionViewModel;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

public class AccountServiceImpl implements AccountService {
    private final AccountRepositoryImpl repository;
    private final TransactionServiceImpl transactionServiceImpl;

    public AccountServiceImpl(AccountRepositoryImpl repository, TransactionServiceImpl transactionServiceImpl) {
        this.repository = repository;
        this.transactionServiceImpl = transactionServiceImpl;
    }

    public void createAccount(String accountNumber, String pinCode, String currency) throws IllegalArgumentException {
        CurrencyType currencyType;
        try {
            currencyType = CurrencyType.valueOf(currency);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid currency type: " + currency);
        }
        Account account = new Account(accountNumber, pinCode, currencyType);
        repository.save(account);
    }

    public String getBalance(String accountNumber) throws InvalidAccountException, SQLException {
        AccountDTO account = repository.getAccountDTObyNumber(accountNumber);
        if (account == null) {
            throw new InvalidAccountException(accountNumber.toString());
        }
        return account.balance.toString();
    }

    public void deposit(String accountNumber, Money inputMoney) throws InvalidAccountException, SQLException {
        Account account = repository.getAccountbyNumber(accountNumber);
        if (account == null) {
            throw new InvalidAccountException(accountNumber.toString());
        }
        transactionServiceImpl.deposit(account, inputMoney);
    }

    public void withdraw(String accountNumber, double amount) throws InvalidAccountException, SQLException {
        Account account = repository.getAccountbyNumber(accountNumber);
        if (account == null) {
            throw new InvalidAccountException(accountNumber.toString());
        }
        transactionServiceImpl.withdraw(account, new Money(new BigDecimal(amount), account.balance.getCurrency()));
    }

    public AccountDTO getDTOAccountDetails(UUID accountNumber) throws InvalidAccountException, SQLException {
        Account account = repository.getAccountbyNumber(accountNumber.toString());
        if (account == null) {
            throw new InvalidAccountException(accountNumber.toString());
        }
        return new AccountDTO(account.id, accountNumber.toString(), account.balance, transactionServiceImpl.getDTOTransactionHistory(account), account.pinCode);
    }

    public boolean verifyPin(String accountNumber, String pin) throws SQLException {
        if (accountNumber == null || accountNumber.isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be null or empty.");
        }
        if (pin == null || pin.isEmpty()) {
            throw new IllegalArgumentException("Pin cannot be null or empty.");
        }

        return repository.verifyAccountPin(accountNumber, pin);
    }

    public boolean checkByAccountNumber(String accountNumber) throws SQLException {
        if (accountNumber == null || accountNumber.isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be null or empty.");
        }

        return repository.CheckAccountExistenceByNumber(accountNumber);
    }

    public List<TransactionViewModel> getAccountTransactionsByViewModel(String accountNumber) throws SQLException {
        Account account = repository.getAccountbyNumber(accountNumber);
        if (account == null) {
            throw new InvalidAccountException(accountNumber.toString());
        }
        return transactionServiceImpl.getTransactionHistoryByViewModel(account);
    }
}
