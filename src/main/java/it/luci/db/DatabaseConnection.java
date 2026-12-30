package it.luci.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final String DB_URL = env("DB_URL", "jdbc:postgresql://localhost:5432/ticketing");
    private static final String DB_USER = env("DB_USER", "biglietteria");
    private static final String DB_PASSWORD = env("DB_PASSWORD", "");
    
    private static String env(String k, String d) {
        String v = System.getenv(k);
        return v == null || v.isEmpty() ? d : v;
    }

    private static DatabaseConnection instance;
    private Connection connection;
    
    private DatabaseConnection() throws SQLException {
        try {
            // Carica il driver forzatamente
            Class.forName("org.postgresql.Driver");
            
            Properties props = new Properties();
            props.setProperty("user", DB_USER);
            props.setProperty("password", DB_PASSWORD);
            props.setProperty("ssl", "false");
            props.setProperty("autoReconnect", "true");
            
            System.out.println("Tentativo di connessione a: " + DB_URL);
            this.connection = DriverManager.getConnection(DB_URL, props);
            System.out.println("Connessione al database stabilita con successo!");
            
        } catch (ClassNotFoundException e) {
            System.err.println("Driver PostgreSQL non trovato nel classpath");
            e.printStackTrace();
            throw new SQLException("PostgreSQL Driver non trovato", e);
        } catch (SQLException e) {
            System.err.println("Errore di connessione al database: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.getConnection().isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    public Connection getConnection() {
        return connection;
    }
    
    public void closeConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
            System.out.println("Connessione al database chiusa.");
        }
    }
    
    // metodo per testare la connessione
    public static boolean testConnection() {
        try {
            DatabaseConnection dbConn = DatabaseConnection.getInstance();
            return !dbConn.getConnection().isClosed();
        } catch (SQLException e) {
            System.err.println("Test connessione fallito: " + e.getMessage());
            return false;
        }
    }
}
