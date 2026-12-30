package it.luci.model;

public class Stadio {
    private int idStadio;
    private String nome;
    private String citta;
    private String indirizzo;
    
    // Costruttori
    public Stadio() {}
    
    public Stadio(String nome, String citta, String indirizzo) {
        this.nome = nome;
        this.citta = citta;
        this.indirizzo = indirizzo;
    }
    
    // Getters e Setters
    public int getIdStadio() { return idStadio; }
    public void setIdStadio(int idStadio) { this.idStadio = idStadio; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getCitta() { return citta; }
    public void setCitta(String citta) { this.citta = citta; }
    
    public String getIndirizzo() { return indirizzo; }
    public void setIndirizzo(String indirizzo) { this.indirizzo = indirizzo; }
    
    @Override
    public String toString() {
        return nome + " - " + citta;
    }
}
