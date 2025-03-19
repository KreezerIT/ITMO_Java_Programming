package Infrastructure.Persistance;

import Application.DTOs.TransactionDTO;
import Core.Entities.Transaction;
import Core.Exceptions.DataMappingException;
import Core.Repositories.TransactionRepository;
import Core.ValueObjects.CurrencyType;
import Core.ValueObjects.Money;
import Core.ValueObjects.TransactionType;
import Infrastructure.Configs.AppConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class TransactionRepositoryImpl implements TransactionRepository {
    private final String connectionString;

    public TransactionRepositoryImpl() {
        this.connectionString = AppConfig.getConnectionString();
    }

    public TransactionRepositoryImpl(String connectionString) {
        this.connectionString = connectionString;
    }

    public void save(TransactionDTO transaction) {
        String query = "INSERT INTO Transactions (Id, AccountId, Date, Type, Amount, Currency) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(connectionString);
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setObject(1, transaction.id);
            statement.setObject(2, transaction.accountid);
            statement.setTimestamp(3, Timestamp.valueOf(String.valueOf(transaction.date)));
            statement.setString(4, transaction.type.toString());
            statement.setBigDecimal(5, transaction.usedMoney.getAmount());
            statement.setString(6, transaction.usedMoney.getCurrency().toString());

            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving transaction", e);
        }
    }

    public Collection<Transaction> getByAccountId(UUID accountId) {
        List<Transaction> transactions = new ArrayList<>();
        String query = "SELECT * FROM Transactions WHERE AccountId = @AccountId";

        try (Connection connection = DriverManager.getConnection(connectionString);
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setObject(1, accountId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                try {
                    Transaction transaction = new Transaction(
                            TransactionType.valueOf(resultSet.getString("Type")),
                            new Money(
                                    resultSet.getBigDecimal("Amount"),
                                    CurrencyType.valueOf(resultSet.getString("Currency"))
                            ),
                            resultSet.getTimestamp("Date"),
                            resultSet.getString("AccountId")
                    );
                    transaction.id = UUID.fromString(resultSet.getString("Id"));
                    transaction.accountId = resultSet.getString("AccountId");

                    transactions.add(transaction);
                } catch (Exception ex) {
                    throw new DataMappingException("Error occurred while mapping transaction data.", ex);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error while retrieving transactions", e);
        }

        return transactions;
    }
}
