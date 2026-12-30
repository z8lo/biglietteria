package it.luci.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.luci.dao.FaseVenditaDAO;
import it.luci.db.DatabaseConnection;
import it.luci.model.FaseVendita;
import it.luci.exceptions.DatabaseException;

public class FaseVenditaDAOImpl implements FaseVenditaDAO {
    @Override
    public Optional<FaseVendita> findById(int id) throws SQLException {
        String sql = "SELECT * FROM FasiVendita WHERE id_fase = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToFaseVendita(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findById", e));
        }
    }
    
    @Override
    public List<FaseVendita> findByEvento(int idEvento) throws SQLException {
        String sql = "SELECT * FROM FasiVendita WHERE id_evento = ? ORDER BY data_inizio";
        List<FaseVendita> fasi = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEvento);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                fasi.add(mapResultSetToFaseVendita(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findByEvento", e));
        }
        return fasi;
    }
    
    @Override
    public Optional<FaseVendita> findFaseAttivaByEvento(int idEvento) throws SQLException {
        String sql = "SELECT * FROM FasiVendita WHERE id_evento = ? AND NOW() BETWEEN data_inizio AND data_fine";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idEvento);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToFaseVendita(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findFaseAttivaByEvento", e));
        }
    }
    
    @Override
    public boolean save(FaseVendita fase) throws SQLException {
        String sql = "INSERT INTO FasiVendita (id_evento, tipo_fase, data_inizio, data_fine) VALUES (?, ?::TIPO_FASE, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, fase.getIdEvento());
            stmt.setString(2, fase.getTipoFase().name());
            stmt.setTimestamp(3, Timestamp.valueOf(fase.getDataInizio()));
            stmt.setTimestamp(4, Timestamp.valueOf(fase.getDataFine()));
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    fase.setIdFase(generatedKeys.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in save", e));
        }
    }
    
    @Override
    public boolean update(FaseVendita fase) throws SQLException {
        String sql = "UPDATE FasiVendita SET id_evento = ?, tipo_fase = ?::TIPO_FASE, data_inizio = ?, data_fine = ? WHERE id_fase = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, fase.getIdEvento());
            stmt.setString(2, fase.getTipoFase().name());
            stmt.setTimestamp(3, Timestamp.valueOf(fase.getDataInizio()));
            stmt.setTimestamp(4, Timestamp.valueOf(fase.getDataFine()));
            stmt.setInt(5, fase.getIdFase());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in update", e));
        }
    }
    
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM FasiVendita WHERE id_fase = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in delete", e));
        }
    }
    
    private FaseVendita mapResultSetToFaseVendita(ResultSet rs) throws SQLException {
        FaseVendita fase = new FaseVendita();
        fase.setIdFase(rs.getInt("id_fase"));
        fase.setIdEvento(rs.getInt("id_evento"));
        fase.setTipoFase(FaseVendita.TipoFase.valueOf(rs.getString("tipo_fase")));
        fase.setDataInizio(rs.getTimestamp("data_inizio").toLocalDateTime());
        fase.setDataFine(rs.getTimestamp("data_fine").toLocalDateTime());
        return fase;
    }
}
