package Application.Interfaces;

import Application.DTOs.TransactionDTO;
import Core.Entities.Account;
import Core.Exceptions.InvalidOperationException;
import Core.ValueObjects.Money;
import Infrastructure.Presentation.ViewModels.TransactionViewModel;

import java.sql.SQLException;
import java.util.List;

public interface TransactionService {
    void deposit(Account account, Money amount) throws SQLException;

    void withdraw(Account account, Money amountAcc) throws InvalidOperationException, SQLException;

    List<TransactionDTO> getDTOTransactionHistory(Account account);

    List<TransactionViewModel> getTransactionHistoryByViewModel(Account account);
}
