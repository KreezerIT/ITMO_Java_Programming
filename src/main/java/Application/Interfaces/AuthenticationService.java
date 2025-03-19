package Application.Interfaces;

import java.sql.SQLException;

public interface AuthenticationService {
    boolean authenticateUser(String accountNumber, String pin) throws SQLException;

    boolean authenticateAdmin(String inputPassword);
}
