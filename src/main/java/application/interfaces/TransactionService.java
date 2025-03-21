package application.interfaces;

import application.dtos.TransactionDTO;
import core.entities.Account;
import core.exceptions.InvalidOperationException;
import core.valueobjects.Money;
import infrastructure.presentation.viewmodels.TransactionViewModel;

import java.sql.SQLException;
import java.util.List;

public interface TransactionService {
    void deposit(Account account, Money amount) throws SQLException;

    void withdraw(Account account, Money amountAcc) throws InvalidOperationException, SQLException;

    List<TransactionDTO> getDTOTransactionHistory(Account account);

    List<TransactionViewModel> getTransactionHistoryByViewModel(Account account);
}
