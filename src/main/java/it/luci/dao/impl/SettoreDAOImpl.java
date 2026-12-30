package it.luci.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.luci.dao.SettoreDAO;
import it.luci.db.DatabaseConnection;
import it.luci.exceptions.DatabaseException;
import it.luci.model.Settore;

public class SettoreDAOImpl implements SettoreDAO {
    @Override
    public Optional<Settore> findById(int id) throws SQLException {
        String sql = "SELECT * FROM Settori WHERE id_settore = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToSettore(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findById", e));
        }
    }
    
    @Override
    public List<Settore> findByStadio(int idStadio) throws SQLException {
        String sql = "SELECT * FROM Settori WHERE id_stadio = ? ORDER BY nome_settore";
        List<Settore> settori = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idStadio);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                settori.add(mapResultSetToSettore(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findByStadio", e));
        }
        return settori;
    }
    
    @Override
    public List<Settore> findAll() throws SQLException {
        String sql = "SELECT * FROM Settori ORDER BY id_stadio, nome_settore";
        List<Settore> settori = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                settori.add(mapResultSetToSettore(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findAll", e));
        }
        return settori;
    }
    
    @Override
    public boolean save(Settore settore) throws SQLException {
        String sql = "INSERT INTO Settori (id_stadio, nome_settore, capienza_massima) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, settore.getIdStadio());
            stmt.setString(2, settore.getNomeSettore());
            stmt.setInt(3, settore.getCapienzaMassima());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    settore.setIdSettore(generatedKeys.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in save", e));
        }
    }
    
    @Override
    public boolean update(Settore settore) throws SQLException {
        String sql = "UPDATE Settori SET id_stadio = ?, nome_settore = ?, capienza_massima = ? WHERE id_settore = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, settore.getIdStadio());
            stmt.setString(2, settore.getNomeSettore());
            stmt.setInt(3, settore.getCapienzaMassima());
            stmt.setInt(4, settore.getIdSettore());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in update", e));
        }
    }
    
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Settori WHERE id_settore = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in delete", e));
        }
    }
    
    @Override
    public int getCapienzaResidua(int idEvento, int idSettore) throws SQLException {
        String sql = "SELECT check_capienza_residua(?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEvento);
            stmt.setInt(2, idSettore);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in getCapienzaResidua", e));
        }
    }
    
    private Settore mapResultSetToSettore(ResultSet rs) throws SQLException {
        Settore settore = new Settore();
        settore.setIdSettore(rs.getInt("id_settore"));
        settore.setIdStadio(rs.getInt("id_stadio"));
        settore.setNomeSettore(rs.getString("nome_settore"));
        settore.setCapienzaMassima(rs.getInt("capienza_massima"));
        return settore;
    }
}
