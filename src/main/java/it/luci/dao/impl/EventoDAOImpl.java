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

import it.luci.dao.EventoDAO;
import it.luci.db.DatabaseConnection;
import it.luci.exceptions.DatabaseException;
import it.luci.model.Evento;

public class EventoDAOImpl implements EventoDAO {
    @Override
    public Optional<Evento> findById(int id) throws SQLException {
        String sql = "SELECT * FROM Eventi WHERE id_evento = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToEvento(rs));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findById", e));
        }
    }
    
    @Override
    public List<Evento> findAll() throws SQLException {
        String sql = "SELECT * FROM Eventi ORDER BY data_ora DESC";
        List<Evento> eventi = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                eventi.add(mapResultSetToEvento(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findAll", e));
        }
        return eventi;
    }
    
    @Override
    public List<Evento> findByGestore(int idGestore) throws SQLException {
        try {
            return findAll();
        } catch (RuntimeException e) {
            if (e.getCause() instanceof DatabaseException) {
                throw e;
            }
            throw e;
        }
    }
    
    @Override
    public List<Evento> findEventiProssimi() throws SQLException {
        String sql = "SELECT * FROM Eventi WHERE data_ora > NOW() ORDER BY data_ora ASC LIMIT 10";
        List<Evento> eventi = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                eventi.add(mapResultSetToEvento(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findEventiProssimi", e));
        }
        return eventi;
    }
    
    @Override
    public List<Evento> findEventiDisponibili(int idCliente) throws SQLException {
        String sql = """
            SELECT DISTINCT e.* FROM Eventi e
            JOIN FasiVendita fv ON e.id_evento = fv.id_evento
            WHERE fv.data_inizio <= NOW() AND fv.data_fine >= NOW()
            AND e.data_ora > NOW()
            ORDER BY e.data_ora ASC
            """;
        List<Evento> eventi = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                eventi.add(mapResultSetToEvento(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in findEventiDisponibili", e));
        }
        return eventi;
    }
    
    @Override
    public boolean save(Evento evento) throws SQLException {
        String sql = "INSERT INTO Eventi (id_stadio, nome_evento, data_ora, stagione, prezzo_biglietto_base) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, evento.getIdStadio());
            stmt.setString(2, evento.getNomeEvento());
            stmt.setTimestamp(3, Timestamp.valueOf(evento.getDataOra()));
            stmt.setString(4, evento.getStagione());
            stmt.setBigDecimal(5, evento.getPrezzoBigliettoBase());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    evento.setIdEvento(generatedKeys.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in save", e));
        }
    }
    
    @Override
    public boolean update(Evento evento) throws SQLException {
        String sql = "UPDATE Eventi SET id_stadio = ?, nome_evento = ?, data_ora = ?, stagione = ?, prezzo_biglietto_base = ? WHERE id_evento = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, evento.getIdStadio());
            stmt.setString(2, evento.getNomeEvento());
            stmt.setTimestamp(3, Timestamp.valueOf(evento.getDataOra()));
            stmt.setString(4, evento.getStagione());
            stmt.setBigDecimal(5, evento.getPrezzoBigliettoBase());
            stmt.setInt(6, evento.getIdEvento());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in update", e));
        }
    }
    
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Eventi WHERE id_evento = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(new DatabaseException("Errore DB in delete", e));
        }
    }
    
    private Evento mapResultSetToEvento(ResultSet rs) throws SQLException {
        Evento evento = new Evento();
        evento.setIdEvento(rs.getInt("id_evento"));
        evento.setIdStadio(rs.getInt("id_stadio"));
        evento.setNomeEvento(rs.getString("nome_evento"));
        evento.setDataOra(rs.getTimestamp("data_ora").toLocalDateTime());
        evento.setStagione(rs.getString("stagione"));
        evento.setPrezzoBigliettoBase(rs.getBigDecimal("prezzo_biglietto_base"));
        return evento;
    }
}
