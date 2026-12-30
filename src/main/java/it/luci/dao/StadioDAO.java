package it.luci.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import it.luci.model.Stadio;

public interface StadioDAO {
    Optional<Stadio> findById(int id) throws SQLException;
    List<Stadio> findAll() throws SQLException;
    boolean save(Stadio stadio) throws SQLException;
    boolean update(Stadio stadio) throws SQLException;
    boolean delete(int id) throws SQLException;
}
