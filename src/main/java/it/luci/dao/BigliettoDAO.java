package it.luci.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import it.luci.model.Biglietto;

public interface BigliettoDAO {
    Optional<Biglietto> findById(int id) throws SQLException;
    List<Biglietto> findByAcquirente(int idAcquirente) throws SQLException;
    List<Biglietto> findByTitolare(int idTitolare) throws SQLException;
    List<Biglietto> findByEvento(int idEvento) throws SQLException;
    List<Biglietto> findBigliettiAcquistati(int idUtente) throws SQLException;
    List<Biglietto> findBigliettiRicevuti(int idUtente) throws SQLException;
    boolean save(Biglietto biglietto) throws SQLException;
    boolean update(Biglietto biglietto) throws SQLException;
    boolean delete(int id) throws SQLException;
}
