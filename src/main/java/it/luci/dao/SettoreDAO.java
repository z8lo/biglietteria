package it.luci.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import it.luci.model.Settore;

public interface SettoreDAO {
    Optional<Settore> findById(int id) throws SQLException;
    List<Settore> findByStadio(int idStadio) throws SQLException;
    List<Settore> findAll() throws SQLException;
    boolean save(Settore settore) throws SQLException;
    boolean update(Settore settore) throws SQLException;
    boolean delete(int id) throws SQLException;
    int getCapienzaResidua(int idEvento, int idSettore) throws SQLException;
}
