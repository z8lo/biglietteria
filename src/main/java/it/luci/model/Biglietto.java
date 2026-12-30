package it.luci.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Biglietto {
    private int idBiglietto;
    private int idEvento;
    private int idSettore;
    private int idAcquirente;
    private int idTitolare;
    private BigDecimal prezzoFinale;
    private LocalDateTime dataAcquisto;
    
    // Costruttori
    public Biglietto() {}
    
    public Biglietto(int idEvento, int idSettore, int idAcquirente, int idTitolare, BigDecimal prezzoFinale) {
        this.idEvento = idEvento;
        this.idSettore = idSettore;
        this.idAcquirente = idAcquirente;
        this.idTitolare = idTitolare;
        this.prezzoFinale = prezzoFinale;
        this.dataAcquisto = LocalDateTime.now();
    }
    
    // Getters e Setters
    public int getIdBiglietto() { return idBiglietto; }
    public void setIdBiglietto(int idBiglietto) { this.idBiglietto = idBiglietto; }
    
    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }
    
    public int getIdSettore() { return idSettore; }
    public void setIdSettore(int idSettore) { this.idSettore = idSettore; }
    
    public int getIdAcquirente() { return idAcquirente; }
    public void setIdAcquirente(int idAcquirente) { this.idAcquirente = idAcquirente; }
    
    public int getIdTitolare() { return idTitolare; }
    public void setIdTitolare(int idTitolare) { this.idTitolare = idTitolare; }
    
    public BigDecimal getPrezzoFinale() { return prezzoFinale; }
    public void setPrezzoFinale(BigDecimal prezzoFinale) { this.prezzoFinale = prezzoFinale; }
    
    public LocalDateTime getDataAcquisto() { return dataAcquisto; }
    public void setDataAcquisto(LocalDateTime dataAcquisto) { this.dataAcquisto = dataAcquisto; }
    
    public boolean isBigliettoPerTerzi() {
        return idAcquirente != idTitolare;
    }
    
    @Override
    public String toString() {
        return "Biglietto #" + idBiglietto + " - Evento: " + idEvento + " - Prezzo: €" + prezzoFinale;
    }
}
