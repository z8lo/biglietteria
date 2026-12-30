package it.luci.controller;

import java.sql.SQLException;
import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;

import it.luci.dao.UtenteDAO;
import it.luci.dao.impl.UtenteDAOImpl;
import it.luci.model.Utente;

public class AuthController {
    private UtenteDAO utenteDAO;
    private Utente utenteCorrente;
    
    public AuthController() {
        this.utenteDAO = new UtenteDAOImpl();
    }
    
    /**
     * Effettua il login dell'utente
     */
    public boolean login(String username, String password) {
        try {
            Optional<Utente> utente = utenteDAO.findByUsername(username);
            if (utente.isPresent() && BCrypt.checkpw(password, utente.get().getPasswordHash())) {
                this.utenteCorrente = utente.get();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Errore durante il login: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Registra un nuovo utente
     */
    public boolean registraUtente(String username, String password, String nome, String cognome, 
                                 String email, String codiceFiscale, Utente.TipoRuolo ruolo) {
        try {
            // Verifica che username, email e codice fiscale non esistano già
            if (utenteDAO.existsByUsername(username)) {
                throw new IllegalArgumentException("Username già esistente");
            }
            if (utenteDAO.existsByEmail(email)) {
                throw new IllegalArgumentException("Email già esistente");
            }
            if (utenteDAO.existsByCodiceFiscale(codiceFiscale)) {
                throw new IllegalArgumentException("Codice fiscale già esistente");
            }
            
            // Hash della password
            String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
            
            // Crea e salva l'utente
            Utente nuovoUtente = new Utente(username, passwordHash, nome, cognome, email, codiceFiscale, ruolo);
            return utenteDAO.save(nuovoUtente);
            
        } catch (SQLException e) {
            System.err.println("Errore durante la registrazione: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Effettua il logout
     */
    public void logout() {
        this.utenteCorrente = null;
    }
    
    /**
     * Verifica se l'utente è autenticato
     */
    public boolean isAutenticato() {
        return utenteCorrente != null;
    }
    
    /**
     * Restituisce l'utente correntemente autenticato
     */
    public Utente getUtenteCorrente() {
        return utenteCorrente;
    }
    
    /**
     * Verifica se l'utente corrente è un cliente
     */
    public boolean isCliente() {
        return utenteCorrente != null && utenteCorrente.getRuolo() == Utente.TipoRuolo.CLIENTE;
    }
    
    /**
     * Verifica se l'utente corrente è un gestore
     */
    public boolean isGestore() {
        return utenteCorrente != null && utenteCorrente.getRuolo() == Utente.TipoRuolo.GESTORE;
    }
    
    /**
     * Trova un utente per email (per validazione biglietti per terzi)
     */
    public Optional<Utente> findUtenteByEmail(String email) {
        try {
            return utenteDAO.findByEmail(email);
        } catch (SQLException e) {
            System.err.println("Errore ricerca utente per email: " + e.getMessage());
            return Optional.empty();
        }
    }
}
