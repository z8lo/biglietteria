package it.luci.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import it.luci.model.Utente;

public interface UtenteDAO {
    Optional<Utente> findByUsername(String username) throws SQLException;
    Optional<Utente> findByEmail(String email) throws SQLException;
    Optional<Utente> findById(int id) throws SQLException;
    List<Utente> findByRuolo(Utente.TipoRuolo ruolo) throws SQLException;
    boolean save(Utente utente) throws SQLException;
    boolean update(Utente utente) throws SQLException;
    boolean delete(int id) throws SQLException;
    boolean existsByUsername(String username) throws SQLException;
    boolean existsByEmail(String email) throws SQLException;
    boolean existsByCodiceFiscale(String codiceFiscale) throws SQLException;
}
