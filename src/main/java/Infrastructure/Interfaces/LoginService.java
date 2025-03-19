package Infrastructure.Interfaces;

import java.sql.SQLException;

public interface LoginService {
    boolean loginUser(String accountNumber, String password) throws SQLException;

    boolean loginAdmin(String password);
}
