package Application.Services;

import Application.DTOs.TransactionDTO;
import Application.Interfaces.TransactionService;
import Core.Entities.Account;
import Core.Entities.Transaction;
import Core.Exceptions.InsufficientFundsException;
import Core.Exceptions.InvalidOperationException;
import Core.ValueObjects.Money;
import Core.ValueObjects.TransactionType;
import Infrastructure.Persistance.AccountRepositoryImpl;
import Infrastructure.Persistance.TransactionRepositoryImpl;
import Infrastructure.Presentation.ViewModels.TransactionViewModel;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class TransactionServiceImpl implements TransactionService {
    private final AccountRepositoryImpl accountRepositoryImpl;
    private final TransactionRepositoryImpl transactionRepositoryImpl;

    public TransactionServiceImpl(AccountRepositoryImpl accountRepositoryImpl, TransactionRepositoryImpl TransactionRepositoryImpl) {
        this.accountRepositoryImpl = accountRepositoryImpl;
        this.transactionRepositoryImpl = TransactionRepositoryImpl;
    }

    public void deposit(Account account, Money amountM) throws InvalidOperationException, SQLException {
        if (!account.balance.getCurrency().equals(amountM.getCurrency())) {
            throw new InvalidOperationException("Currency mismatch.");
        }
        Transaction currentTransaction = new Transaction(TransactionType.ACCOUNT_REPLENISHMENT, amountM, new Timestamp(System.currentTimeMillis()), account.accountNumber);
        TransactionDTO currentTransactionDTO = new TransactionDTO(UUID.randomUUID(), account.id, new Timestamp(System.currentTimeMillis()), TransactionType.ACCOUNT_REPLENISHMENT, amountM);
        account.setBalance(account.balance.amount.add(amountM.amount));
        account.addTransaction(currentTransaction);
        transactionRepositoryImpl.save(currentTransactionDTO);
        accountRepositoryImpl.update(account);

    }

    public void withdraw(Account account, Money amountToWithdraw) throws InvalidOperationException, SQLException {
        BigDecimal amountM = amountToWithdraw.amount;
        if (account.balance.getAmount().compareTo(amountM) < 0) {
            throw new InsufficientFundsException(account.balance.amount, amountToWithdraw.amount);
        }

        account.setBalance(account.balance.amount.subtract(amountM));
        account.addTransaction(new Transaction(
                TransactionType.WITHDRAWAL_FROM_ACCOUNT,
                new Money(amountM, account.balance.getCurrency()),
                new Date(),
                account.accountNumber
        ));

        TransactionDTO currentTransactionDTO = new TransactionDTO(UUID.randomUUID(), account.id, new Timestamp(System.currentTimeMillis()), TransactionType.WITHDRAWAL_FROM_ACCOUNT, amountToWithdraw);
        accountRepositoryImpl.update(account);
        transactionRepositoryImpl.save(currentTransactionDTO);
    }

    public List<TransactionDTO> getDTOTransactionHistory(Account account) throws IllegalArgumentException {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }

        return account.getTransactionHistory().stream()
                .map(t -> new TransactionDTO(
                        t.id,
                        UUID.fromString(t.accountId),
                        t.date,
                        t.type,
                        t.usedMoney
                ))
                .collect(Collectors.toList());
    }

    public List<TransactionViewModel> getTransactionHistoryByViewModel(Account account) throws IllegalArgumentException {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }

        List<TransactionDTO> transactionDTOs = getDTOTransactionHistory(account);

        return transactionDTOs.stream()
                .map(TransactionViewModel::fromDTO)
                .collect(Collectors.toList());
    }
}
