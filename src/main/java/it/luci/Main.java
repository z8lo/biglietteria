package it.luci;

import it.luci.db.DatabaseConnection;
import it.luci.gui.SelezioneRuoloFrame;

public class Main {
    public static void main(String[] args) {
        // Test della connessione al database prima di avviare l'interfaccia
        System.out.println("Avvio applicazione Biglietteria...");
        
        if (!DatabaseConnection.testConnection()) {
            System.err.println("Impossibile connettersi al database. Verifica la configurazione.");
            System.exit(1);
        }
        
        // Avvia l'applicazione
        try {
            SelezioneRuoloFrame selezioneFrame = new SelezioneRuoloFrame();
            selezioneFrame.setVisible(true);
        } catch (Exception e) {
            System.err.println("Errore nell'avvio dell'interfaccia: " + e.getMessage());
            e.printStackTrace();
        }
    }
}