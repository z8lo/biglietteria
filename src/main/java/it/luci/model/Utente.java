package it.luci.model;

public class Utente {
    private int idUtente;
    private String username;
    private String passwordHash;
    private String nome;
    private String cognome;
    private String email;
    private String codiceFiscale;
    private TipoRuolo ruolo;
    
    public enum TipoRuolo {
        CLIENTE, GESTORE
    }
    
    // Costruttori
    public Utente() {}
    
    public Utente(String username, String passwordHash, String nome, String cognome, 
                  String email, String codiceFiscale, TipoRuolo ruolo) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.codiceFiscale = codiceFiscale;
        this.ruolo = ruolo;
    }
    
    // Getters e Setters
    public int getIdUtente() { return idUtente; }
    public void setIdUtente(int idUtente) { this.idUtente = idUtente; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getCognome() { return cognome; }
    public void setCognome(String cognome) { this.cognome = cognome; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getCodiceFiscale() { return codiceFiscale; }
    public void setCodiceFiscale(String codiceFiscale) { this.codiceFiscale = codiceFiscale; }
    
    public TipoRuolo getRuolo() { return ruolo; }
    public void setRuolo(TipoRuolo ruolo) { this.ruolo = ruolo; }
    
    public String getNomeCompleto() {
        return nome + " " + cognome;
    }
    
    @Override
    public String toString() {
        return nome + " " + cognome + " (" + email + ")";
    }
}
