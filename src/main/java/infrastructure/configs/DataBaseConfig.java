package infrastructure.configs;

import core.exceptions.DataMappingException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConfig {
    private static String url = "jdbc:postgresql://localhost:5432/postgres?user=postgres&password=POSTitmoGRES12100";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC Driver not found. Make sure it's in your classpath.", e);
        }
    }

    public static String getUrl() {
        return url;
    }

    public static void setUrl(String newUrl) {
        url = newUrl;
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(url);
        } catch (SQLException e) {
            throw new DataMappingException("Database connection error: " + e.getMessage(), e);
        }
    }
}
