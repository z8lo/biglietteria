package it.luci.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import it.luci.model.FaseVendita;

public interface FaseVenditaDAO {
    Optional<FaseVendita> findById(int id) throws SQLException;
    List<FaseVendita> findByEvento(int idEvento) throws SQLException;
    Optional<FaseVendita> findFaseAttivaByEvento(int idEvento) throws SQLException;
    boolean save(FaseVendita fase) throws SQLException;
    boolean update(FaseVendita fase) throws SQLException;
    boolean delete(int id) throws SQLException;
}
