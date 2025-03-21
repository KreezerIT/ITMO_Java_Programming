package infrastructure.persistance;

import application.dtos.AccountDTO;
import application.dtos.TransactionDTO;
import core.entities.Account;
import core.entities.Transaction;
import core.exceptions.AccountNotFoundException;
import core.exceptions.DataMappingException;
import core.exceptions.DatabaseOperationException;
import core.exceptions.InvalidPinCodeException;
import core.repositories.AccountRepository;
import core.valueobjects.CurrencyType;
import core.valueobjects.Money;
import core.valueobjects.TransactionType;
import infrastructure.configs.AppConfig;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AccountRepositoryImpl implements AccountRepository {
    private final String connectionString;

    public AccountRepositoryImpl(String connectionString) {
        this.connectionString = connectionString;
    }

    public AccountRepositoryImpl() {
        this.connectionString = AppConfig.getConnectionString();
    }

    public AccountDTO getAccountDTObyNumber(String accountNumber) throws SQLException {
        String query = "SELECT * FROM accounts WHERE accountnumber = ?";

        try (Connection connection = DriverManager.getConnection(connectionString);
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, accountNumber);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                try {
                    UUID id = UUID.fromString(resultSet.getString("id"));
                    String accountNumberDB = resultSet.getString("accountnumber");
                    String pinCode = resultSet.getString("pincode");
                    BigDecimal balanceAmount = resultSet.getBigDecimal("balance");
                    CurrencyType currency = CurrencyType.valueOf(resultSet.getString("currency"));

                    Money balance = new Money(balanceAmount, currency);

                    try {
                        List<TransactionDTO> transactions = loadTransactionsDTO(id, connection);
                        return new AccountDTO(id, accountNumberDB, balance, transactions, pinCode);
                    } catch (Exception ex) {
                        throw new DataMappingException("Failed to map accountDTO data from the database.", ex);
                    }
                } catch (DataMappingException e) {
                    throw new RuntimeException(e);
                }
            }
            return null;
        }
    }

    public Account getAccountbyNumber(String accountNumber) throws SQLException {
        String query = "SELECT * FROM accounts WHERE accountnumber = ?";

        try (Connection connection = DriverManager.getConnection(connectionString);
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, accountNumber);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                try {
                    UUID id = UUID.fromString(resultSet.getString("id"));
                    String accountNumberDB = resultSet.getString("accountnumber");
                    String pinCode = resultSet.getString("pincode");
                    BigDecimal balanceAmount = resultSet.getBigDecimal("balance");
                    CurrencyType currency = CurrencyType.valueOf(resultSet.getString("currency"));

                    Money balance = new Money(balanceAmount, currency);
                    List<Transaction> transactions = loadTransactions(id, connection);
                    return new Account(id, accountNumberDB, pinCode, balance, transactions);
                } catch (Exception ex) {
                    throw new DataMappingException("Failed to map account data from the database.", ex);
                }
            }
        }
        return null;
    }

    public <T> List<T> loadTransactionsMapper(UUID accountId, Connection connection, Class<T> type) throws SQLException {
        List<T> transactions = new ArrayList<>();
        String transactionQuery = "SELECT * FROM transactions WHERE accountid = ?";

        if (connection == null) {
            throw new SQLException("Database connection is null.");
        }

        if (!(type == Transaction.class || type == TransactionDTO.class)) {
            throw new IllegalArgumentException("Unsupported type: " + type.getName());
        }

        try (PreparedStatement transactionStatement = connection.prepareStatement(transactionQuery)) {
            transactionStatement.setObject(1, accountId);
            try (ResultSet transactionResultSet = transactionStatement.executeQuery()) {
                while (transactionResultSet.next()) {
                    UUID transactionId = UUID.fromString(transactionResultSet.getString("id"));
                    BigDecimal amount = transactionResultSet.getBigDecimal("amount");
                    CurrencyType transactionCurrency = CurrencyType.valueOf(transactionResultSet.getString("currency"));
                    TransactionType typeValue = TransactionType.valueOf(transactionResultSet.getString("type"));
                    Instant date = transactionResultSet.getTimestamp("date").toInstant();
                    Money usedMoney = new Money(amount, transactionCurrency);

                    if (type == Transaction.class) {
                        transactions.add(type.cast(new Transaction(transactionId, typeValue, usedMoney, date, accountId.toString())));
                    } else if (type == TransactionDTO.class) {
                        transactions.add(type.cast(new TransactionDTO(transactionId, typeValue, usedMoney, date, accountId)));
                    }
                }
            }
        }
        return transactions;
    }

    public List<Transaction> loadTransactions(UUID accountId, Connection connection) throws SQLException {
        return loadTransactionsMapper(accountId, connection, Transaction.class);
    }

    public List<TransactionDTO> loadTransactionsDTO(UUID accountId, Connection connection) throws SQLException {
        return loadTransactionsMapper(accountId, connection, TransactionDTO.class);
    }

    public void save(Account account) {
        String query = "INSERT INTO Accounts (Id, AccountNumber, PinCode, Balance, Currency) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(connectionString);
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setObject(1, account.id);
            statement.setString(2, account.accountNumber.toString());
            statement.setString(3, account.pinCode);
            statement.setBigDecimal(4, account.balance.getAmount());
            statement.setString(5, account.balance.getCurrency().name());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseOperationException("Failed to save account to the database.", ex);
        }
    }

    public void update(Account account) throws SQLException {
        String query = "UPDATE Accounts SET Balance = ? WHERE AccountNumber = ?";

        try (Connection connection = DriverManager.getConnection(connectionString);
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setBigDecimal(1, account.balance.getAmount());
            statement.setString(2, account.accountNumber.toString());
            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new AccountNotFoundException(account.accountNumber.toString());
            }
        }
    }

    public void delete(String accountNumber) throws SQLException {
        String query = "DELETE FROM Accounts WHERE AccountNumber = @AccountNumber";

        try (Connection connection = DriverManager.getConnection(connectionString);
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, accountNumber);
            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new AccountNotFoundException(accountNumber);
            }
        }
    }

    public boolean verifyAccountPin(String accountNumber, String pin) throws SQLException {
        String query = "SELECT pincode FROM Accounts WHERE accountnumber = ?";

        try (Connection connection = DriverManager.getConnection(connectionString);
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, accountNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    System.out.println("No account found for number: " + accountNumber);
                    throw new AccountNotFoundException(accountNumber);
                }

                String storedPin = resultSet.getString("PinCode");

                if (!storedPin.equals(pin)) {
                    throw new InvalidPinCodeException();
                }
                return true;
            }
        }
    }

    public boolean CheckAccountExistenceByNumber(String accountNumber) {
        String query = "SELECT * FROM accounts WHERE accountnumber = ? LIMIT 1";


        try (Connection connection = DriverManager.getConnection(connectionString)) {
            if (connection == null) {
                throw new SQLException("Database connection is null!");
            }

            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, accountNumber);

                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException e) {
            throw new DataMappingException("Error checking account existence for number: " + accountNumber, e);
        }
    }


}
