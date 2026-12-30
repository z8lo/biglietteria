package it.luci.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.luci.dao.UtenteDAO;
import it.luci.db.DatabaseConnection;
import it.luci.model.Utente;
import it.luci.exceptions.DatabaseException;

public class UtenteDAOImpl implements UtenteDAO {
    @Override
    public Optional<Utente> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM utenti WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToUtente(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findByUsername", e));
        }
    }
    
    @Override
    public Optional<Utente> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM utenti WHERE email = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToUtente(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findByEmail", e));
        }
    }
    
    @Override
    public Optional<Utente> findById(int id) throws SQLException {
        String sql = "SELECT * FROM Utenti WHERE id_utente = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToUtente(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findById", e));
        }
    }
    
    @Override
    public List<Utente> findByRuolo(Utente.TipoRuolo ruolo) throws SQLException {
        String sql = "SELECT * FROM Utenti WHERE ruolo = ?::TIPO_RUOLO";
        List<Utente> utenti = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ruolo.name());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                utenti.add(mapResultSetToUtente(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findByRuolo", e));
        }
        return utenti;
    }
    
    @Override
    public boolean save(Utente utente) throws SQLException {
        String sql = "INSERT INTO Utenti (username, password_hash, nome, cognome, email, codice_fiscale, ruolo) VALUES (?, ?, ?, ?, ?, ?, ?::TIPO_RUOLO)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, utente.getUsername());
            stmt.setString(2, utente.getPasswordHash());
            stmt.setString(3, utente.getNome());
            stmt.setString(4, utente.getCognome());
            stmt.setString(5, utente.getEmail());
            stmt.setString(6, utente.getCodiceFiscale());
            stmt.setString(7, utente.getRuolo().name());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    utente.setIdUtente(generatedKeys.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in save", e));
        }
    }
    
    @Override
    public boolean update(Utente utente) throws SQLException {
        String sql = "UPDATE Utenti SET username = ?, password_hash = ?, nome = ?, cognome = ?, email = ?, codice_fiscale = ?, ruolo = ?::TIPO_RUOLO WHERE id_utente = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, utente.getUsername());
            stmt.setString(2, utente.getPasswordHash());
            stmt.setString(3, utente.getNome());
            stmt.setString(4, utente.getCognome());
            stmt.setString(5, utente.getEmail());
            stmt.setString(6, utente.getCodiceFiscale());
            stmt.setString(7, utente.getRuolo().name());
            stmt.setInt(8, utente.getIdUtente());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in update", e));
        }
    }
    
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Utenti WHERE id_utente = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in delete", e));
        }
    }
    
    @Override
    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Utenti WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in existsByUsername", e));
        }
    }
    
    @Override
    public boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Utenti WHERE email = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in existsByEmail", e));
        }
    }
    
    @Override
    public boolean existsByCodiceFiscale(String codiceFiscale) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Utenti WHERE codice_fiscale = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codiceFiscale);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in existsByCodiceFiscale", e));
        }
    }
    
    private Utente mapResultSetToUtente(ResultSet rs) throws SQLException {
        Utente utente = new Utente();
        utente.setIdUtente(rs.getInt("id_utente"));
        utente.setUsername(rs.getString("username"));
        utente.setPasswordHash(rs.getString("password_hash"));
        utente.setNome(rs.getString("nome"));
        utente.setCognome(rs.getString("cognome"));
        utente.setEmail(rs.getString("email"));
        utente.setCodiceFiscale(rs.getString("codice_fiscale"));
        utente.setRuolo(Utente.TipoRuolo.valueOf(rs.getString("ruolo")));
        return utente;
    }
}
