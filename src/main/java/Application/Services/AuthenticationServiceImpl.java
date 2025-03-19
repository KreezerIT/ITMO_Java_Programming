package Application.Services;

import Application.Interfaces.AuthenticationService;
import Core.Exceptions.InvalidInputException;
import Infrastructure.Configs.AppConfig;

import java.sql.SQLException;

public class AuthenticationServiceImpl implements AuthenticationService {
    private final AccountServiceImpl accountServiceImpl;
    private final String adminPassword;

    public AuthenticationServiceImpl(String adminPassword, AccountServiceImpl accountServiceImpl) {
        if (adminPassword == null || adminPassword.isEmpty()) {
            throw new InvalidInputException(adminPassword, "The admin password cannot be null or empty.");
        }
        this.adminPassword = adminPassword;
        this.accountServiceImpl = accountServiceImpl;
    }

    public AuthenticationServiceImpl(AccountServiceImpl accountServiceImpl) {
        this(AppConfig.getAdminPassword(), accountServiceImpl);
    }

    public boolean authenticateUser(String accountNumber, String pin) throws SQLException {
        return accountServiceImpl.verifyPin(accountNumber, pin);
    }

    public boolean authenticateAdmin(String inputPassword) {
        return adminPassword.equals(inputPassword);
    }
}
