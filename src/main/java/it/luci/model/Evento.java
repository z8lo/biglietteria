package it.luci.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Evento {
    private int idEvento;
    private int idStadio;
    private String nomeEvento;
    private LocalDateTime dataOra;
    private String stagione;
    private BigDecimal prezzioBigliettoBase;
    private int idGestore; // Campo aggiunto per tracciare chi ha creato l'evento
    
    // Costruttori
    public Evento() {}
    
    public Evento(int idStadio, String nomeEvento, LocalDateTime dataOra, 
                  String stagione, BigDecimal prezzioBigliettoBase, int idGestore) {
        this.idStadio = idStadio;
        this.nomeEvento = nomeEvento;
        this.dataOra = dataOra;
        this.stagione = stagione;
        this.prezzioBigliettoBase = prezzioBigliettoBase;
        this.idGestore = idGestore;
    }
    
    // Getters e Setters
    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }
    
    public int getIdStadio() { return idStadio; }
    public void setIdStadio(int idStadio) { this.idStadio = idStadio; }
    
    public String getNomeEvento() { return nomeEvento; }
    public void setNomeEvento(String nomeEvento) { this.nomeEvento = nomeEvento; }
    
    public LocalDateTime getDataOra() { return dataOra; }
    public void setDataOra(LocalDateTime dataOra) { this.dataOra = dataOra; }
    
    public String getStagione() { return stagione; }
    public void setStagione(String stagione) { this.stagione = stagione; }
    
    public BigDecimal getPrezzoBigliettoBase() { return prezzioBigliettoBase; }
    public void setPrezzoBigliettoBase(BigDecimal prezzioBigliettoBase) { this.prezzioBigliettoBase = prezzioBigliettoBase; }
    
    public int getIdGestore() { return idGestore; }
    public void setIdGestore(int idGestore) { this.idGestore = idGestore; }
    
    @Override
    public String toString() {
        return nomeEvento + " - " + dataOra.toLocalDate() + " " + dataOra.toLocalTime();
    }
}
