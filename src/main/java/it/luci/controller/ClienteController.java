package it.luci.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import it.luci.dao.AbbonamentoDAO;
import it.luci.dao.BigliettoDAO;
import it.luci.dao.EventoDAO;
import it.luci.dao.FaseVenditaDAO;
import it.luci.dao.SettoreDAO;
import it.luci.dao.StadioDAO;
import it.luci.dao.UtenteDAO;
import it.luci.dao.impl.AbbonamentoDAOImpl;
import it.luci.dao.impl.BigliettoDAOImpl;
import it.luci.dao.impl.EventoDAOImpl;
import it.luci.dao.impl.FaseVenditaDAOImpl;
import it.luci.dao.impl.SettoreDAOImpl;
import it.luci.dao.impl.StadioDAOImpl;
import it.luci.dao.impl.UtenteDAOImpl;
import it.luci.model.Abbonamento;
import it.luci.model.Biglietto;
import it.luci.model.Evento;
import it.luci.model.FaseVendita;
import it.luci.model.Settore;
import it.luci.model.Stadio;
import it.luci.model.Utente;

public class ClienteController {
    private final EventoDAO eventoDAO;
    private final SettoreDAO settoreDAO;
    private final StadioDAO stadioDAO;
    private final BigliettoDAO bigliettoDAO;
    private final AbbonamentoDAO abbonamentoDAO;
    private final FaseVenditaDAO faseVenditaDAO;
    private final UtenteDAO utenteDAO;
    
    public ClienteController() {
        this.eventoDAO = new EventoDAOImpl();
        this.settoreDAO = new SettoreDAOImpl();
        this.stadioDAO = new StadioDAOImpl();
        this.bigliettoDAO = new BigliettoDAOImpl();
        this.abbonamentoDAO = new AbbonamentoDAOImpl();
        this.faseVenditaDAO = new FaseVenditaDAOImpl();
        this.utenteDAO = new UtenteDAOImpl();
    }
    
    // === VISUALIZZAZIONE EVENTI ===
    
    public List<Evento> getEventiProssimi() throws SQLException {
        return eventoDAO.findEventiProssimi();
    }
    
    public List<Evento> getEventiDisponibili(int idCliente) throws SQLException {
        return eventoDAO.findEventiDisponibili(idCliente);
    }
    
    public Optional<Evento> getEventoById(int id) throws SQLException {
        return eventoDAO.findById(id);
    }
    
    // === GESTIONE ABBONAMENTI ===
    
    public List<Abbonamento> getAbbonamentiCliente(int idCliente) throws SQLException {
        return abbonamentoDAO.findByCliente(idCliente);
    }
    
    public boolean sottoscriviAbbonamento(int idCliente, int idSettore, String stagione) throws SQLException {
        Abbonamento abbonamento = new Abbonamento(idCliente, idSettore, stagione);
        return abbonamentoDAO.save(abbonamento);
    }
    
    public boolean cancellaAbbonamento(int idAbbonamento) throws SQLException {
        return abbonamentoDAO.delete(idAbbonamento);
    }
    
    public boolean acquistaAbbonamento(int idCliente, int idSettore, String stagione) throws SQLException {
        return sottoscriviAbbonamento(idCliente, idSettore, stagione);
    }
    
    public boolean isClienteAbbonato(int idCliente, int idEvento) throws SQLException {
        return abbonamentoDAO.isClienteAbbonato(idCliente, idEvento);
    }
    
    /**
     * Verifica la disponibilità per nuovi abbonamenti in un settore per una stagione
     */
    public int getDisponibilitaAbbonamentiSettore(int idSettore, String stagione) throws SQLException {
        return abbonamentoDAO.getDisponibilitaAbbonamentiSettore(idSettore, stagione);
    }
    
    // === GESTIONE STADI E SETTORI ===
    
    public List<Stadio> getAllStadi() throws SQLException {
        return stadioDAO.findAll();
    }
    
    public Optional<Stadio> getStadioById(int id) throws SQLException {
        return stadioDAO.findById(id);
    }
    
    // === GESTIONE BIGLIETTI ===
    
    public List<Biglietto> getBigliettiAcquistati(int idCliente) throws SQLException {
        return bigliettoDAO.findBigliettiAcquistati(idCliente);
    }
    
    public List<Biglietto> getBigliettiRicevuti(int idCliente) throws SQLException {
        return bigliettoDAO.findBigliettiRicevuti(idCliente);
    }
    
    /**
     * Acquista un biglietto per sé stesso
     */
    public boolean acquistaBiglietto(int idCliente, int idEvento, int idSettore) throws SQLException {
        return acquistaBigliettoPerTerzi(idCliente, idEvento, idSettore, idCliente);
    }
    
    /**
     * Acquista un biglietto per un'altra persona
     */
    public boolean acquistaBigliettoPerTerzi(int idAcquirente, int idEvento, int idSettore, int idTitolare) throws SQLException {
        // Ottieni i dettagli dell'evento per il prezzo
        Optional<Evento> evento = eventoDAO.findById(idEvento);
        if (evento.isEmpty()) {
            throw new IllegalArgumentException("Evento non trovato");
        }
        
        // Verifica che ci sia una fase di vendita attiva
        Optional<FaseVendita> faseAttiva = faseVenditaDAO.findFaseAttivaByEvento(idEvento);
        if (faseAttiva.isEmpty()) {
            throw new IllegalArgumentException("Nessuna fase di vendita attiva per questo evento");
        }
        
        // Verifica i diritti di accesso per la fase di prelazione
        if (faseAttiva.get().getTipoFase() == FaseVendita.TipoFase.PRELAZIONE_ABBONATI) {
            if (!abbonamentoDAO.isClienteAbbonato(idAcquirente, idEvento)) {
                throw new IllegalArgumentException("Fase riservata agli abbonati");
            }
        }
        
        // Verifica capienza residua
        int capienzaResidua = settoreDAO.getCapienzaResidua(idEvento, idSettore);
        if (capienzaResidua <= 0) {
            throw new IllegalArgumentException("Capienza esaurita per questo settore");
        }
        
        // Crea e salva il biglietto
        BigDecimal prezzo = evento.get().getPrezzoBigliettoBase();
        Biglietto biglietto = new Biglietto(idEvento, idSettore, idAcquirente, idTitolare, prezzo);
        
        return bigliettoDAO.save(biglietto);
    }
    
    // === UTILITÀ ===
    
    public List<Settore> getSettoriByStadio(int idStadio) throws SQLException {
        return settoreDAO.findByStadio(idStadio);
    }
    
    public Optional<Settore> getSettoreById(int id) throws SQLException {
        return settoreDAO.findById(id);
    }
    
    public int getCapienzaResidua(int idEvento, int idSettore) throws SQLException {
        return settoreDAO.getCapienzaResidua(idEvento, idSettore);
    }
    
    public Optional<FaseVendita> getFaseAttivaByEvento(int idEvento) throws SQLException {
        return faseVenditaDAO.findFaseAttivaByEvento(idEvento);
    }
    
    /**
     * Valida email cliente per acquisto biglietti per terzi
     */
    public Optional<Utente> validaEmailCliente(String email) throws SQLException {
        Optional<Utente> utente = utenteDAO.findByEmail(email);
        if (utente.isPresent() && utente.get().getRuolo() == Utente.TipoRuolo.CLIENTE) {
            return utente;
        }
        return Optional.empty();
    }
    
    /**
     * Ottiene un utente per ID
     */
    public Optional<Utente> getUtenteById(int id) throws SQLException {
        return utenteDAO.findById(id);
    }
}
