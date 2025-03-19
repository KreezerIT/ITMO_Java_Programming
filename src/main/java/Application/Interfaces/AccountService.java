package Application.Interfaces;

import Application.DTOs.AccountDTO;
import Core.Exceptions.InvalidAccountException;
import Core.ValueObjects.Money;
import Infrastructure.Presentation.ViewModels.TransactionViewModel;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public interface AccountService {
    void createAccount(String accountNumber, String pinCode, String currency) throws IllegalArgumentException;

    String getBalance(String accountNumber) throws SQLException;

    void deposit(String accountNumber, Money inputedMoney) throws SQLException;

    void withdraw(String accountNumber, double moneyToWithdraw) throws SQLException;

    AccountDTO getDTOAccountDetails(UUID accountNumber) throws InvalidAccountException, SQLException;

    List<TransactionViewModel> getAccountTransactionsByViewModel(String accountNumber) throws SQLException;

    boolean checkByAccountNumber(String accountNumber) throws SQLException;

    boolean verifyPin(String accountNumber, String pin) throws SQLException;
}
