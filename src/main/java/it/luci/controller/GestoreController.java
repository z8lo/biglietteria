package it.luci.controller;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import it.luci.dao.EventoDAO;
import it.luci.dao.FaseVenditaDAO;
import it.luci.dao.SettoreDAO;
import it.luci.dao.StadioDAO;
import it.luci.dao.impl.EventoDAOImpl;
import it.luci.dao.impl.FaseVenditaDAOImpl;
import it.luci.dao.impl.SettoreDAOImpl;
import it.luci.dao.impl.StadioDAOImpl;
import it.luci.model.Evento;
import it.luci.model.FaseVendita;
import it.luci.model.Settore;
import it.luci.model.Stadio;

public class GestoreController {
    private final EventoDAO eventoDAO;
    private final StadioDAO stadioDAO;
    private final SettoreDAO settoreDAO;
    private final FaseVenditaDAO faseVenditaDAO;
    
    public GestoreController() {
        this.eventoDAO = new EventoDAOImpl();
        this.stadioDAO = new StadioDAOImpl();
        this.settoreDAO = new SettoreDAOImpl();
        this.faseVenditaDAO = new FaseVenditaDAOImpl();
    }
    
    // === GESTIONE STADI ===
    
    public List<Stadio> getAllStadi() throws SQLException {
        return stadioDAO.findAll();
    }
    
    public boolean salvaStadio(Stadio stadio) throws SQLException {
        if (stadio.getIdStadio() == 0) {
            return stadioDAO.save(stadio);
        } else {
            return stadioDAO.update(stadio);
        }
    }
    
    public boolean eliminaStadio(int idStadio) throws SQLException {
        return stadioDAO.delete(idStadio);
    }
    
    public Optional<Stadio> getStadioById(int id) throws SQLException {
        return stadioDAO.findById(id);
    }
    
    // === GESTIONE SETTORI ===
    
    public List<Settore> getSettoriByStadio(int idStadio) throws SQLException {
        return settoreDAO.findByStadio(idStadio);
    }
    
    public boolean salvaSettore(Settore settore) throws SQLException {
        if (settore.getIdSettore() == 0) {
            return settoreDAO.save(settore);
        } else {
            return settoreDAO.update(settore);
        }
    }
    
    public boolean eliminaSettore(int idSettore) throws SQLException {
        return settoreDAO.delete(idSettore);
    }
    
    public Optional<Settore> getSettoreById(int id) throws SQLException {
        return settoreDAO.findById(id);
    }
    
    // === GESTIONE EVENTI ===
    
    public List<Evento> getAllEventi() throws SQLException {
        return eventoDAO.findAll();
    }
    
    public List<Evento> getEventiByGestore(int idGestore) throws SQLException {
        return eventoDAO.findByGestore(idGestore);
    }
    
    public boolean salvaEvento(Evento evento) throws SQLException {
        if (evento.getIdEvento() == 0) {
            return eventoDAO.save(evento);
        } else {
            return eventoDAO.update(evento);
        }
    }
    
    public boolean eliminaEvento(int idEvento) throws SQLException {
        return eventoDAO.delete(idEvento);
    }
    
    public Optional<Evento> getEventoById(int id) throws SQLException {
        return eventoDAO.findById(id);
    }
    
    // === GESTIONE FASI VENDITA ===
    
    public List<FaseVendita> getFasiByEvento(int idEvento) throws SQLException {
        return faseVenditaDAO.findByEvento(idEvento);
    }
    
    public boolean salvaFaseVendita(FaseVendita fase) throws SQLException {
        // Validazione: la data inizio deve essere prima della data fine
        if (fase.getDataInizio().isAfter(fase.getDataFine())) {
            throw new IllegalArgumentException("La data di inizio deve essere precedente alla data di fine");
        }
        
        if (fase.getIdFase() == 0) {
            return faseVenditaDAO.save(fase);
        } else {
            return faseVenditaDAO.update(fase);
        }
    }
    
    public boolean eliminaFaseVendita(int idFase) throws SQLException {
        return faseVenditaDAO.delete(idFase);
    }
    
    public Optional<FaseVendita> getFaseById(int id) throws SQLException {
        return faseVenditaDAO.findById(id);
    }
    
    // === UTILITÀ ===
    
    /**
     * Crea un evento completo con le fasi di vendita standard
     */
    public boolean creaEventoCompleto(Evento evento, LocalDateTime inizioPrelazione, 
                                    LocalDateTime finePrelazione, LocalDateTime inizioLibera, 
                                    LocalDateTime fineLibera) throws SQLException {
        try {
            // Salva l'evento
            if (!eventoDAO.save(evento)) {
                return false;
            }
            
            // Crea le fasi di vendita
            FaseVendita fasePrelazione = new FaseVendita(evento.getIdEvento(), 
                FaseVendita.TipoFase.PRELAZIONE_ABBONATI, inizioPrelazione, finePrelazione);
            
            FaseVendita faseLibera = new FaseVendita(evento.getIdEvento(), 
                FaseVendita.TipoFase.VENDITA_LIBERA, inizioLibera, fineLibera);
            
            return faseVenditaDAO.save(fasePrelazione) && faseVenditaDAO.save(faseLibera);
            
        } catch (SQLException e) {
            // In caso di errore, elimina l'evento se è stato creato
            if (evento.getIdEvento() > 0) {
                eventoDAO.delete(evento.getIdEvento());
            }
            throw e;
        }
    }
}
