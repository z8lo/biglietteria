package it.luci.model;

import java.time.LocalDateTime;

public class FaseVendita {
    private int idFase;
    private int idEvento;
    private TipoFase tipoFase;
    private LocalDateTime dataInizio;
    private LocalDateTime dataFine;
    
    public enum TipoFase {
        PRELAZIONE_ABBONATI, VENDITA_LIBERA
    }
    
    // Costruttori
    public FaseVendita() {}
    
    public FaseVendita(int idEvento, TipoFase tipoFase, LocalDateTime dataInizio, LocalDateTime dataFine) {
        this.idEvento = idEvento;
        this.tipoFase = tipoFase;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
    }
    
    // Getters e Setters
    public int getIdFase() { return idFase; }
    public void setIdFase(int idFase) { this.idFase = idFase; }
    
    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }
    
    public TipoFase getTipoFase() { return tipoFase; }
    public void setTipoFase(TipoFase tipoFase) { this.tipoFase = tipoFase; }
    
    public LocalDateTime getDataInizio() { return dataInizio; }
    public void setDataInizio(LocalDateTime dataInizio) { this.dataInizio = dataInizio; }
    
    public LocalDateTime getDataFine() { return dataFine; }
    public void setDataFine(LocalDateTime dataFine) { this.dataFine = dataFine; }
    
    public boolean isAttiva() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(dataInizio) && now.isBefore(dataFine);
    }
    
    @Override
    public String toString() {
        return tipoFase + " dal " + dataInizio + " al " + dataFine;
    }
}
