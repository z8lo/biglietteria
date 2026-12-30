package it.luci.model;

public class Abbonamento {
    private int idAbbonamento;
    private int idCliente;
    private int idSettore;
    private String stagione;
    
    // Costruttori
    public Abbonamento() {}
    
    public Abbonamento(int idCliente, int idSettore, String stagione) {
        this.idCliente = idCliente;
        this.idSettore = idSettore;
        this.stagione = stagione;
    }
    
    // Getters e Setters
    public int getIdAbbonamento() { return idAbbonamento; }
    public void setIdAbbonamento(int idAbbonamento) { this.idAbbonamento = idAbbonamento; }
    
    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    
    public int getIdSettore() { return idSettore; }
    public void setIdSettore(int idSettore) { this.idSettore = idSettore; }
    
    public String getStagione() { return stagione; }
    public void setStagione(String stagione) { this.stagione = stagione; }
    
    @Override
    public String toString() {
        return "Abbonamento Stagione " + stagione + " - Settore ID: " + idSettore;
    }
}
