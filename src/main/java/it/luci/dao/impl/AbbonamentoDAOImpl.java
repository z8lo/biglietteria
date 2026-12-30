package it.luci.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.luci.dao.AbbonamentoDAO;
import it.luci.db.DatabaseConnection;
import it.luci.exceptions.AbbonamentoNotFoundException;
import it.luci.exceptions.DatabaseException;
import it.luci.model.Abbonamento;

public class AbbonamentoDAOImpl implements AbbonamentoDAO {
    @Override
    public Optional<Abbonamento> findById(int id) throws SQLException {
        String sql = "SELECT * FROM Abbonamenti WHERE id_abbonamento = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToAbbonamento(rs));
            }
            // Eccezione custom: abbonamento non trovato
            throw new RuntimeException(new AbbonamentoNotFoundException("Abbonamento non trovato con id: " + id));
        } catch (SQLException e) {
            // Eccezione custom: errore DB
            throw new RuntimeException(new DatabaseException("Errore DB in findById", e));
        }
    }

    @Override
    public List<Abbonamento> findByCliente(int idCliente) throws SQLException {
        String sql = "SELECT * FROM Abbonamenti WHERE id_cliente = ?";
        List<Abbonamento> abbonamenti = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                abbonamenti.add(mapResultSetToAbbonamento(rs));
            }
        } catch (SQLException e) {
            // Eccezione custom: errore DB
            throw new RuntimeException(new DatabaseException("Errore DB in findByCliente", e));
        }
        return abbonamenti;
    }

    @Override
    public List<Abbonamento> findBySettoreEStagione(int idSettore, String stagione) throws SQLException {
        String sql = "SELECT * FROM Abbonamenti WHERE id_settore = ? AND stagione = ?";
        List<Abbonamento> abbonamenti = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idSettore);
            stmt.setString(2, stagione);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                abbonamenti.add(mapResultSetToAbbonamento(rs));
            }
        } catch (SQLException e) {
            // Eccezione custom: errore DB
            throw new RuntimeException(new DatabaseException("Errore DB in findBySettoreEStagione", e));
        }
        return abbonamenti;
    }

    @Override
    public boolean save(Abbonamento abbonamento) throws SQLException {
        String sql = "INSERT INTO Abbonamenti (id_cliente, id_settore, stagione) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, abbonamento.getIdCliente());
            stmt.setInt(2, abbonamento.getIdSettore());
            stmt.setString(3, abbonamento.getStagione());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    abbonamento.setIdAbbonamento(generatedKeys.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in save", e));
        }
    }

    @Override
    public boolean update(Abbonamento abbonamento) throws SQLException {
        String sql = "UPDATE Abbonamenti SET id_cliente = ?, id_settore = ?, stagione = ? WHERE id_abbonamento = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, abbonamento.getIdCliente());
            stmt.setInt(2, abbonamento.getIdSettore());
            stmt.setString(3, abbonamento.getStagione());
            stmt.setInt(4, abbonamento.getIdAbbonamento());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in update", e));
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Abbonamenti WHERE id_abbonamento = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in delete", e));
        }
    }

    @Override
    public boolean isClienteAbbonato(int idCliente, int idEvento) throws SQLException {
        String sql = """
            SELECT EXISTS (
                SELECT 1 FROM Abbonamenti a
                JOIN Settori s ON a.id_settore = s.id_settore
                JOIN Eventi e ON s.id_stadio = e.id_stadio AND a.stagione = e.stagione
                WHERE a.id_cliente = ? AND e.id_evento = ?
            )
            """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCliente);
            stmt.setInt(2, idEvento);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getBoolean(1);
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in isClienteAbbonato", e));
        }
    }

    private Abbonamento mapResultSetToAbbonamento(ResultSet rs) throws SQLException {
        Abbonamento abbonamento = new Abbonamento();
        abbonamento.setIdAbbonamento(rs.getInt("id_abbonamento"));
        abbonamento.setIdCliente(rs.getInt("id_cliente"));
        abbonamento.setIdSettore(rs.getInt("id_settore"));
        abbonamento.setStagione(rs.getString("stagione"));
        return abbonamento;
    }

    @Override
    public int getDisponibilitaAbbonamentiSettore(int idSettore, String stagione) throws SQLException {
        String sql = """
            SELECT s.capienza_massima - COUNT(a.id_abbonamento) AS disponibilita
            FROM settori s
            LEFT JOIN abbonamenti a ON s.id_settore = a.id_settore AND a.stagione = ?
            WHERE s.id_settore = ?
            GROUP BY s.capienza_massima
            """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, stagione);
            stmt.setInt(2, idSettore);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("disponibilita");
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in getDisponibilitaAbbonamentiSettore", e));
        }
    }
}
