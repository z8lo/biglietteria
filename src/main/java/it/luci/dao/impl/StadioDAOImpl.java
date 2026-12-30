package it.luci.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.luci.dao.StadioDAO;
import it.luci.db.DatabaseConnection;
import it.luci.model.Stadio;
import it.luci.exceptions.DatabaseException;

public class StadioDAOImpl implements StadioDAO {
    @Override
    public Optional<Stadio> findById(int id) throws SQLException {
        String sql = "SELECT * FROM Stadi WHERE id_stadio = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToStadio(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findById", e));
        }
    }
    
    @Override
    public List<Stadio> findAll() throws SQLException {
        String sql = "SELECT * FROM Stadi ORDER BY nome";
        List<Stadio> stadi = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                stadi.add(mapResultSetToStadio(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findAll", e));
        }
        return stadi;
    }
    
    @Override
    public boolean save(Stadio stadio) throws SQLException {
        String sql = "INSERT INTO Stadi (nome, citta, indirizzo) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, stadio.getNome());
            stmt.setString(2, stadio.getCitta());
            stmt.setString(3, stadio.getIndirizzo());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    stadio.setIdStadio(generatedKeys.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in save", e));
        }
    }
    
    @Override
    public boolean update(Stadio stadio) throws SQLException {
        String sql = "UPDATE Stadi SET nome = ?, citta = ?, indirizzo = ? WHERE id_stadio = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, stadio.getNome());
            stmt.setString(2, stadio.getCitta());
            stmt.setString(3, stadio.getIndirizzo());
            stmt.setInt(4, stadio.getIdStadio());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in update", e));
        }
    }
    
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Stadi WHERE id_stadio = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in delete", e));
        }
    }
    
    private Stadio mapResultSetToStadio(ResultSet rs) throws SQLException {
        Stadio stadio = new Stadio();
        stadio.setIdStadio(rs.getInt("id_stadio"));
        stadio.setNome(rs.getString("nome"));
        stadio.setCitta(rs.getString("citta"));
        stadio.setIndirizzo(rs.getString("indirizzo"));
        return stadio;
    }
}
