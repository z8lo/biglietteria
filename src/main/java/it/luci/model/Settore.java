package it.luci.model;

public class Settore {
    private int idSettore;
    private int idStadio;
    private String nomeSettore;
    private int capienzaMassima;
    
    // Costruttori
    public Settore() {}
    
    public Settore(int idStadio, String nomeSettore, int capienzaMassima) {
        this.idStadio = idStadio;
        this.nomeSettore = nomeSettore;
        this.capienzaMassima = capienzaMassima;
    }
    
    // Getters e Setters
    public int getIdSettore() { return idSettore; }
    public void setIdSettore(int idSettore) { this.idSettore = idSettore; }
    
    public int getIdStadio() { return idStadio; }
    public void setIdStadio(int idStadio) { this.idStadio = idStadio; }
    
    public String getNomeSettore() { return nomeSettore; }
    public void setNomeSettore(String nomeSettore) { this.nomeSettore = nomeSettore; }
    
    public int getCapienzaMassima() { return capienzaMassima; }
    public void setCapienzaMassima(int capienzaMassima) { this.capienzaMassima = capienzaMassima; }
    
    @Override
    public String toString() {
        return nomeSettore + " (Capienza: " + capienzaMassima + ")";
    }
}
