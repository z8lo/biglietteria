package it.luci.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.luci.dao.BigliettoDAO;
import it.luci.db.DatabaseConnection;
import it.luci.exceptions.DatabaseException;
import it.luci.model.Biglietto;

public class BigliettoDAOImpl implements BigliettoDAO {
    @Override
    public Optional<Biglietto> findById(int id) throws SQLException {
        String sql = "SELECT * FROM Biglietti WHERE id_biglietto = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToBiglietto(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findById", e));
        }
    }
    
    @Override
    public List<Biglietto> findByAcquirente(int idAcquirente) throws SQLException {
        String sql = "SELECT * FROM Biglietti WHERE id_acquirente = ? ORDER BY data_acquisto DESC";
        List<Biglietto> biglietti = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idAcquirente);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                biglietti.add(mapResultSetToBiglietto(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findByAcquirente", e));
        }
        return biglietti;
    }
    
    @Override
    public List<Biglietto> findByTitolare(int idTitolare) throws SQLException {
        String sql = "SELECT * FROM Biglietti WHERE id_titolare = ? ORDER BY data_acquisto DESC";
        List<Biglietto> biglietti = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idTitolare);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                biglietti.add(mapResultSetToBiglietto(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findByTitolare", e));
        }
        return biglietti;
    }
    
    @Override
    public List<Biglietto> findByEvento(int idEvento) throws SQLException {
        String sql = "SELECT * FROM Biglietti WHERE id_evento = ? ORDER BY data_acquisto DESC";
        List<Biglietto> biglietti = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEvento);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                biglietti.add(mapResultSetToBiglietto(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findByEvento", e));
        }
        return biglietti;
    }
    
    @Override
    public List<Biglietto> findBigliettiAcquistati(int idUtente) throws SQLException {
        String sql = "SELECT * FROM Biglietti WHERE id_acquirente = ? ORDER BY data_acquisto DESC";
        try {
            return findByAcquirente(idUtente);
        } catch (RuntimeException e) {
            if (e.getCause() instanceof DatabaseException) {
                throw e;
            }
            throw e;
        }
    }
    
    @Override
    public List<Biglietto> findBigliettiRicevuti(int idUtente) throws SQLException {
        String sql = "SELECT * FROM Biglietti WHERE id_titolare = ? AND id_acquirente != id_titolare ORDER BY data_acquisto DESC";
        List<Biglietto> biglietti = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idUtente);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                biglietti.add(mapResultSetToBiglietto(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findBigliettiRicevuti", e));
        }
        return biglietti;
    }
    
    @Override
    public boolean save(Biglietto biglietto) throws SQLException {
        String sql = "INSERT INTO Biglietti (id_evento, id_settore, id_acquirente, id_titolare, prezzo_finale) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, biglietto.getIdEvento());
            stmt.setInt(2, biglietto.getIdSettore());
            stmt.setInt(3, biglietto.getIdAcquirente());
            stmt.setInt(4, biglietto.getIdTitolare());
            stmt.setBigDecimal(5, biglietto.getPrezzoFinale());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    biglietto.setIdBiglietto(generatedKeys.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in save", e));
        }
    }
    
    @Override
    public boolean update(Biglietto biglietto) throws SQLException {
        String sql = "UPDATE Biglietti SET id_evento = ?, id_settore = ?, id_acquirente = ?, id_titolare = ?, prezzo_finale = ? WHERE id_biglietto = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, biglietto.getIdEvento());
            stmt.setInt(2, biglietto.getIdSettore());
            stmt.setInt(3, biglietto.getIdAcquirente());
            stmt.setInt(4, biglietto.getIdTitolare());
            stmt.setBigDecimal(5, biglietto.getPrezzoFinale());
            stmt.setInt(6, biglietto.getIdBiglietto());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in update", e));
        }
    }
    
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Biglietti WHERE id_biglietto = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in delete", e));
        }
    }
    
    private Biglietto mapResultSetToBiglietto(ResultSet rs) throws SQLException {
        Biglietto biglietto = new Biglietto();
        biglietto.setIdBiglietto(rs.getInt("id_biglietto"));
        biglietto.setIdEvento(rs.getInt("id_evento"));
        biglietto.setIdSettore(rs.getInt("id_settore"));
        biglietto.setIdAcquirente(rs.getInt("id_acquirente"));
        biglietto.setIdTitolare(rs.getInt("id_titolare"));
        biglietto.setPrezzoFinale(rs.getBigDecimal("prezzo_finale"));
        biglietto.setDataAcquisto(rs.getTimestamp("data_acquisto").toLocalDateTime());
        return biglietto;
    }
}
