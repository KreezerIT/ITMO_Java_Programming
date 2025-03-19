package Application.Interfaces;

import java.sql.SQLException;

public interface IdentificationService {
    boolean isRegistered(String identifier) throws SQLException;
}
