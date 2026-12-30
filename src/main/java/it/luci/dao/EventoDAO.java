package it.luci.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import it.luci.model.Evento;

public interface EventoDAO {
    Optional<Evento> findById(int id) throws SQLException;
    List<Evento> findAll() throws SQLException;
    List<Evento> findByGestore(int idGestore) throws SQLException;
    List<Evento> findEventiProssimi() throws SQLException;
    List<Evento> findEventiDisponibili(int idCliente) throws SQLException;
    boolean save(Evento evento) throws SQLException;
    boolean update(Evento evento) throws SQLException;
    boolean delete(int id) throws SQLException;
}
