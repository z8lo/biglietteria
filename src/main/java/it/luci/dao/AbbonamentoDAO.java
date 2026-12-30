package it.luci.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import it.luci.model.Abbonamento;

public interface AbbonamentoDAO {
    Optional<Abbonamento> findById(int id) throws SQLException;
    List<Abbonamento> findByCliente(int idCliente) throws SQLException;
    List<Abbonamento> findBySettoreEStagione(int idSettore, String stagione) throws SQLException;
    boolean save(Abbonamento abbonamento) throws SQLException;
    boolean update(Abbonamento abbonamento) throws SQLException;
    boolean delete(int id) throws SQLException;
    boolean isClienteAbbonato(int idCliente, int idEvento) throws SQLException;
    int getDisponibilitaAbbonamentiSettore(int idSettore, String stagione) throws SQLException;
}
