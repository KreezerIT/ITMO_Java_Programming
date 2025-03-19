package Infrastructure.Services;

import Application.Services.AccountServiceImpl;
import Application.Services.AuthenticationServiceImpl;
import Application.Services.IdentificationServiceImpl;
import Core.Exceptions.AccountNotFoundException;
import Infrastructure.Interfaces.LoginService;

import java.sql.SQLException;
import java.util.Objects;

public class LoginServiceImpl implements LoginService {
    private final AccountServiceImpl accountServiceImpl;
    private final IdentificationServiceImpl identificationServiceImpl;
    private final AuthenticationServiceImpl authenticationServiceImpl;

    public LoginServiceImpl(AccountServiceImpl accountServiceImpl, IdentificationServiceImpl identificationServiceImpl, AuthenticationServiceImpl authenticationServiceImpl) {
        this.accountServiceImpl = accountServiceImpl;
        this.identificationServiceImpl = identificationServiceImpl;
        this.authenticationServiceImpl = authenticationServiceImpl;
    }

    public LoginServiceImpl(AccountServiceImpl accountServiceImpl) {
        this.accountServiceImpl = accountServiceImpl;
        this.identificationServiceImpl = new IdentificationServiceImpl(accountServiceImpl);
        this.authenticationServiceImpl = new AuthenticationServiceImpl(accountServiceImpl);
    }

    public boolean loginUser(String accountNumber, String password) throws SQLException {
        Objects.requireNonNull(accountNumber, "Account number cannot be null");
        Objects.requireNonNull(password, "Password cannot be null");

        if (!identificationServiceImpl.isRegistered(accountNumber)) throw new AccountNotFoundException("Account not found");
        return authenticationServiceImpl.authenticateUser(accountNumber, password);
    }

    public boolean loginAdmin(String password) {
        Objects.requireNonNull(password, "Password cannot be null");
        return authenticationServiceImpl.authenticateAdmin(password);
    }
}