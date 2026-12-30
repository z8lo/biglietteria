package it.luci.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import it.luci.controller.AuthController;
import it.luci.controller.ClienteController;
import it.luci.model.Abbonamento;
import it.luci.model.Biglietto;
import it.luci.model.Evento;
import it.luci.model.FaseVendita;
import it.luci.model.Settore;
import it.luci.model.Stadio;
import it.luci.model.Utente;

public class ClienteMainFrame extends JFrame {
    private final AuthController authController;
    private final ClienteController clienteController;
    private final Utente utenteCorrente;
    
    private JTabbedPane tabbedPane;
    private DefaultTableModel eventiTableModel;
    private DefaultTableModel bigliettiAcquistatiModel;
    private DefaultTableModel bigliettiRicevutiModel;
    private JTable eventiTable;
    
    public ClienteMainFrame(AuthController authController) {
        this.authController = authController;
        this.clienteController = new ClienteController();
        this.utenteCorrente = authController.getUtenteCorrente();
        
        initializeComponents();
        loadData();
    }
    
    private void initializeComponents() {
        setTitle("Sistema Biglietteria - Cliente: " + utenteCorrente.getNomeCompleto());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        
        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        fileMenu.add(logoutItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
        
        // Tabbed pane principale
        tabbedPane = new JTabbedPane();
        
        // Tab Eventi
        JPanel eventiPanel = createEventiPanel();
        tabbedPane.addTab("Eventi Disponibili", eventiPanel);
        
        // Tab Abbonamenti
        JPanel abbonamentiPanel = createAbbonamentiPanel();
        tabbedPane.addTab("I Miei Abbonamenti", abbonamentiPanel);
        
        // Tab Storico Ordini
        JPanel storicoPanel = createStoricoPanel();
        tabbedPane.addTab("Storico Ordini", storicoPanel);
        
        add(tabbedPane);
    }
    
    private JPanel createEventiPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Titolo
        JLabel titleLabel = new JLabel("Eventi Disponibili", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Tabella eventi
        String[] columns = {"ID", "Nome Evento", "Data/Ora", "Stadio", "Prezzo Base", "Fase Attiva"};
        eventiTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        eventiTable = new JTable(eventiTableModel);
        eventiTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(eventiTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Panel pulsanti
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton acquistaBigliettoButton = new JButton("Acquista Biglietto");
        acquistaBigliettoButton.addActionListener(e -> acquistaBiglietto());
        buttonPanel.add(acquistaBigliettoButton);
        
        JButton acquistaPerTerziButton = new JButton("Acquista per Terzi");
        acquistaPerTerziButton.addActionListener(e -> acquistaBigliettoPerTerzi());
        buttonPanel.add(acquistaPerTerziButton);
        
        JButton refreshButton = new JButton("Aggiorna");
        refreshButton.addActionListener(e -> loadEventi());
        buttonPanel.add(refreshButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createAbbonamentiPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Titolo
        JLabel titleLabel = new JLabel("I Miei Abbonamenti", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Lista abbonamenti
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> abbonamentiList = new JList<>(listModel);
        
        try {
            List<Abbonamento> abbonamenti = clienteController.getAbbonamentiCliente(utenteCorrente.getIdUtente());
            if (abbonamenti.isEmpty()) {
                listModel.addElement("Nessun abbonamento sottoscritto");
            } else {
                for (Abbonamento abbonamento : abbonamenti) {
                    // Recupera dettagli settore e stadio per informazioni complete
                    try {
                        Optional<Settore> settore = clienteController.getSettoreById(abbonamento.getIdSettore());
                        if (settore.isPresent()) {
                            Optional<Stadio> stadio = clienteController.getStadioById(settore.get().getIdStadio());
                            String stadioNome = stadio.isPresent() ? stadio.get().getNome() : "Stadio sconosciuto";
                            
                            // Calcola posti disponibili rimanenti per questo settore/stagione
                            int postiDisponibili = clienteController.getDisponibilitaAbbonamentiSettore(
                                abbonamento.getIdSettore(), abbonamento.getStagione());
                            
                            String infoAbbonamento = String.format(
                                "ID: %d - %s, Settore: %s, Stagione: %s (Posti disponibili: %d)",
                                abbonamento.getIdAbbonamento(),
                                stadioNome,
                                settore.get().getNomeSettore(),
                                abbonamento.getStagione(),
                                postiDisponibili
                            );
                            listModel.addElement(infoAbbonamento);
                        } else {
                            listModel.addElement("Abbonamento ID: " + abbonamento.getIdAbbonamento() + 
                                " - Settore sconosciuto, Stagione: " + abbonamento.getStagione());
                        }
                    } catch (Exception e) {
                        listModel.addElement("Abbonamento ID: " + abbonamento.getIdAbbonamento() + 
                            " - Errore nel caricamento dettagli");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento abbonamenti: " + e.getMessage());
            listModel.addElement("Errore nel caricamento abbonamenti");
        }
        
        JScrollPane scrollPane = new JScrollPane(abbonamentiList);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Pulsante per nuovo abbonamento
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton nuovoAbbonamentoButton = new JButton("Nuovo Abbonamento");
        nuovoAbbonamentoButton.addActionListener(e -> nuovoAbbonamento());
        buttonPanel.add(nuovoAbbonamentoButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createStoricoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Titolo
        JLabel titleLabel = new JLabel("Storico Ordini", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Tabbed pane per separare biglietti acquistati e ricevuti
        JTabbedPane storicoTabs = new JTabbedPane();
        
        // Tab Biglietti Acquistati
        String[] acquistaticColumns = {"ID", "Evento", "Settore", "Prezzo", "Data Acquisto", "Per"};
        bigliettiAcquistatiModel = new DefaultTableModel(acquistaticColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable bigliettiAcquistatiTable = new JTable(bigliettiAcquistatiModel);
        storicoTabs.addTab("Biglietti Acquistati", new JScrollPane(bigliettiAcquistatiTable));
        
        // Tab Biglietti Ricevuti
        String[] ricevutiColumns = {"ID", "Evento", "Settore", "Prezzo", "Data Acquisto", "Acquistato da"};
        bigliettiRicevutiModel = new DefaultTableModel(ricevutiColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable bigliettiRicevutiTable = new JTable(bigliettiRicevutiModel);
        storicoTabs.addTab("Biglietti Ricevuti", new JScrollPane(bigliettiRicevutiTable));
        
        panel.add(storicoTabs, BorderLayout.CENTER);
        
        // Pulsante aggiorna
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Aggiorna Storico");
        refreshButton.addActionListener(e -> loadStorico());
        buttonPanel.add(refreshButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadData() {
        loadEventi();
        loadStorico();
    }
    
    private void loadEventi() {
        eventiTableModel.setRowCount(0);
        
        try {
            List<Evento> eventi = clienteController.getEventiProssimi();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (Evento evento : eventi) {
                // Ottieni fase attiva
                Optional<FaseVendita> faseAttiva = clienteController.getFaseAttivaByEvento(evento.getIdEvento());
                String fase = faseAttiva.isPresent() ? faseAttiva.get().getTipoFase().name() : "Nessuna";
                
                // Ottieni nome stadio
                String nomeStadio = "Stadio sconosciuto";
                try {
                    Optional<Stadio> stadio = clienteController.getStadioById(evento.getIdStadio());
                    if (stadio.isPresent()) {
                        nomeStadio = stadio.get().getNome();
                    }
                } catch (Exception ex) {
                    // In caso di errore, usa il fallback con ID
                    nomeStadio = "Stadio ID: " + evento.getIdStadio();
                }
                
                Object[] row = {
                    evento.getIdEvento(),
                    evento.getNomeEvento(),
                    evento.getDataOra().format(formatter),
                    nomeStadio,
                    "€" + evento.getPrezzoBigliettoBase(),
                    fase
                };
                eventiTableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento eventi: " + e.getMessage());
        }
    }
    
    private void loadStorico() {
        // Carica biglietti acquistati
        bigliettiAcquistatiModel.setRowCount(0);
        try {
            List<Biglietto> biglietti = clienteController.getBigliettiAcquistati(utenteCorrente.getIdUtente());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            for (Biglietto biglietto : biglietti) {
                String destinatario;
                if (biglietto.isBigliettoPerTerzi()) {
                    try {
                        Optional<Utente> titolare = clienteController.getUtenteById(biglietto.getIdTitolare());
                        destinatario = titolare.isPresent() ? titolare.get().getNomeCompleto() : "Utente sconosciuto";
                    } catch (RuntimeException e) {
                        if (e.getCause() instanceof it.luci.exceptions.DatabaseException) {
                            JOptionPane.showMessageDialog(this, "Errore di database nel caricamento utente: " + e.getCause().getMessage());
                        }
                        destinatario = "Errore nel caricamento";
                    } catch (Exception ex) {
                        destinatario = "Errore nel caricamento";
                    }
                } else {
                    destinatario = "Me stesso";
                }
                
                // Recupera nomi di evento e settore
                String nomeEvento = "Evento sconosciuto";
                String nomeSettore = "Settore sconosciuto";
                
                try {
                    Optional<Evento> evento = clienteController.getEventoById(biglietto.getIdEvento());
                    if (evento.isPresent()) {
                        nomeEvento = evento.get().getNomeEvento();
                    }
                    
                    Optional<Settore> settore = clienteController.getSettoreById(biglietto.getIdSettore());
                    if (settore.isPresent()) {
                        nomeSettore = settore.get().getNomeSettore();
                    }
                } catch (Exception ex) {
                    // Usa i fallback già impostati
                }
                
                Object[] row = {
                    biglietto.getIdBiglietto(),
                    nomeEvento,
                    nomeSettore,
                    "€" + biglietto.getPrezzoFinale(),
                    biglietto.getDataAcquisto().format(formatter),
                    destinatario
                };
                bigliettiAcquistatiModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento biglietti acquistati: " + e.getMessage());
        }
        
        // Carica biglietti ricevuti
        bigliettiRicevutiModel.setRowCount(0);
        try {
            List<Biglietto> biglietti = clienteController.getBigliettiRicevuti(utenteCorrente.getIdUtente());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (Biglietto biglietto : biglietti) {
                // Ottieni nome dell'acquirente
                String nomeAcquirente = "Sconosciuto";
                try {
                    Optional<Utente> acquirente = clienteController.getUtenteById(biglietto.getIdAcquirente());
                    if (acquirente.isPresent()) {
                        nomeAcquirente = acquirente.get().getNomeCompleto();
                    }
                } catch (RuntimeException e) {
                    if (e.getCause() instanceof it.luci.exceptions.DatabaseException) {
                        JOptionPane.showMessageDialog(this, "Errore di database nel caricamento utente: " + e.getCause().getMessage());
                    }
                    nomeAcquirente = "Utente ID: " + biglietto.getIdAcquirente();
                } catch (Exception ex) {
                    nomeAcquirente = "Utente ID: " + biglietto.getIdAcquirente();
                }
                
                // Ottieni nome dell'evento
                String nomeEvento = "Evento ID: " + biglietto.getIdEvento();
                try {
                    Optional<Evento> evento = clienteController.getEventoById(biglietto.getIdEvento());
                    if (evento.isPresent()) {
                        nomeEvento = evento.get().getNomeEvento();
                    }
                } catch (Exception ex) {
                    // Mantieni il nome di default
                }
                
                // Ottieni nome del settore
                String nomeSettore = "Settore ID: " + biglietto.getIdSettore();
                try {
                    Optional<Settore> settore = clienteController.getSettoreById(biglietto.getIdSettore());
                    if (settore.isPresent()) {
                        nomeSettore = settore.get().getNomeSettore();
                    }
                } catch (Exception ex) {
                    // Mantieni il nome di default
                }
                
                Object[] row = {
                    biglietto.getIdBiglietto(),
                    nomeEvento,
                    nomeSettore,
                    "€" + biglietto.getPrezzoFinale(),
                    biglietto.getDataAcquisto().format(formatter),
                    nomeAcquirente
                };
                bigliettiRicevutiModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento biglietti ricevuti: " + e.getMessage());
        }
    }
    
    private void acquistaBiglietto() {
        int selectedRow = eventiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona un evento");
            return;
        }
        
        int idEvento = (Integer) eventiTableModel.getValueAt(selectedRow, 0);
        
        try {
            // Mostra dialog per selezione settore
            Optional<Evento> evento = clienteController.getEventoById(idEvento);
            if (evento.isEmpty()) return;
            
            List<Settore> settori = clienteController.getSettoriByStadio(evento.get().getIdStadio());
            if (settori.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nessun settore disponibile");
                return;
            }
            
            // Crea array personalizzato con posti disponibili
            String[] settoriOptions = new String[settori.size()];
            for (int i = 0; i < settori.size(); i++) {
                Settore settore = settori.get(i);
                int postiDisponibili = clienteController.getCapienzaResidua(idEvento, settore.getIdSettore());
                settoriOptions[i] = settore.getNomeSettore() + " (Posti disponibili: " + postiDisponibili + ")";
            }

            String selectedSettoreStr = (String) JOptionPane.showInputDialog(this, "Seleziona un settore:", "Selezione Settore", 
                JOptionPane.QUESTION_MESSAGE, null, settoriOptions, settoriOptions[0]);
            
            if (selectedSettoreStr != null) {
                // Trova il settore corrispondente dall'indice selezionato
                int selectedIndex = -1;
                for (int i = 0; i < settoriOptions.length; i++) {
                    if (settoriOptions[i].equals(selectedSettoreStr)) {
                        selectedIndex = i;
                        break;
                    }
                }
                
                if (selectedIndex == -1) return;
                
                Settore settore = settori.get(selectedIndex);
                
                // Verifica posti disponibili usando la funzione SQL check_capienza_residua
                int postiDisponibili = clienteController.getCapienzaResidua(idEvento, settore.getIdSettore());
                if (postiDisponibili <= 0) {
                    JOptionPane.showMessageDialog(this, "Nessun posto disponibile per questo settore");
                    return;
                }
                
                // Mostra conferma con posti disponibili
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Confermi l'acquisto del biglietto per:\n" +
                    "Evento: " + evento.get().getNomeEvento() + "\n" +
                    "Settore: " + settore.getNomeSettore() + "\n" +
                    "Prezzo: €" + evento.get().getPrezzoBigliettoBase() + "\n" +
                    "Posti disponibili: " + postiDisponibili + "?",
                    "Conferma Acquisto", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = clienteController.acquistaBiglietto(utenteCorrente.getIdUtente(), idEvento, settore.getIdSettore());
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Biglietto acquistato con successo!");
                        loadStorico();
                    } else {
                        JOptionPane.showMessageDialog(this, "Errore durante l'acquisto");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }
    
    private void acquistaBigliettoPerTerzi() {
        int selectedRow = eventiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona un evento");
            return;
        }
        
        int idEvento = (Integer) eventiTableModel.getValueAt(selectedRow, 0);
        
        // Chiedi email del destinatario
        String email = JOptionPane.showInputDialog(this, "Inserisci l'email del destinatario:");
        if (email == null || email.trim().isEmpty()) return;
        
        try {
            // Valida email
            Optional<Utente> destinatario = clienteController.validaEmailCliente(email.trim());
            if (destinatario.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email non trovata o non appartiene a un cliente");
                return;
            }
            
            // Mostra dialog per selezione settore
            Optional<Evento> evento = clienteController.getEventoById(idEvento);
            if (evento.isEmpty()) return;
             List<Settore> settori = clienteController.getSettoriByStadio(evento.get().getIdStadio());
            if (settori.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nessun settore disponibile");
                return;
            }

            // Crea array personalizzato con posti disponibili
            String[] settoriOptions = new String[settori.size()];
            for (int i = 0; i < settori.size(); i++) {
                Settore settore = settori.get(i);
                int postiDisponibili = clienteController.getCapienzaResidua(idEvento, settore.getIdSettore());
                settoriOptions[i] = settore.getNomeSettore() + " (Posti disponibili: " + postiDisponibili + ")";
            }

            String selectedSettoreStr = (String) JOptionPane.showInputDialog(this, "Seleziona un settore:", "Selezione Settore", 
                JOptionPane.QUESTION_MESSAGE, null, settoriOptions, settoriOptions[0]);
            
            if (selectedSettoreStr != null) {
                // Trova il settore corrispondente dall'indice selezionato
                int selectedIndex = -1;
                for (int i = 0; i < settoriOptions.length; i++) {
                    if (settoriOptions[i].equals(selectedSettoreStr)) {
                        selectedIndex = i;
                        break;
                    }
                }
                
                if (selectedIndex == -1) return;
                
                Settore settore = settori.get(selectedIndex);
                
                // Verifica posti disponibili
                int postiDisponibili = clienteController.getCapienzaResidua(idEvento, settore.getIdSettore());
                if (postiDisponibili <= 0) {
                    JOptionPane.showMessageDialog(this, "Nessun posto disponibile per questo settore");
                    return;
                }
                
                // Mostra conferma con posti disponibili
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Confermi l'acquisto del biglietto per:\n" +
                    "Destinatario: " + destinatario.get().getNomeCompleto() + "\n" +
                    "Evento: " + evento.get().getNomeEvento() + "\n" +
                    "Settore: " + settore.getNomeSettore() + "\n" +
                    "Prezzo: €" + evento.get().getPrezzoBigliettoBase() + "\n" +
                    "Posti disponibili: " + postiDisponibili + "?",
                    "Conferma Acquisto per Terzi", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = clienteController.acquistaBigliettoPerTerzi(
                        utenteCorrente.getIdUtente(), idEvento, settore.getIdSettore(), destinatario.get().getIdUtente());
                    
                    if (success) {
                        JOptionPane.showMessageDialog(this, 
                            "Biglietto acquistato con successo per " + destinatario.get().getNomeCompleto() + "!");
                        loadStorico();
                    } else {
                        JOptionPane.showMessageDialog(this, "Errore durante l'acquisto");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }
    
    private void nuovoAbbonamento() {
        try {
            // Carica tutti gli stadi
            List<Stadio> stadi = clienteController.getAllStadi();
            if (stadi.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nessuno stadio disponibile");
                return;
            }
            
            // Selezione stadio
            Stadio selectedStadio = (Stadio) JOptionPane.showInputDialog(this, 
                "Seleziona uno stadio:", "Selezione Stadio", 
                JOptionPane.QUESTION_MESSAGE, null, stadi.toArray(), stadi.get(0));
            
            if (selectedStadio == null) return;
            
            // Inserimento stagione
            String stagione = JOptionPane.showInputDialog(this, "Inserisci la stagione (es. 2024/2025):", "2024/2025");
            if (stagione == null || stagione.trim().isEmpty()) return;
            
            // Carica settori dello stadio selezionato con posti disponibili per abbonamenti
            List<Settore> settori = clienteController.getSettoriByStadio(selectedStadio.getIdStadio());
            if (settori.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nessun settore disponibile per questo stadio");
                return;
            }
            
            // Crea array personalizzato con posti disponibili per abbonamenti
            String[] settoriOptions = new String[settori.size()];
            for (int i = 0; i < settori.size(); i++) {
                Settore settore = settori.get(i);
                int postiDisponibili = clienteController.getDisponibilitaAbbonamentiSettore(
                    settore.getIdSettore(), stagione.trim());
                settoriOptions[i] = settore.getNomeSettore() + " (Posti disponibili: " + postiDisponibili + ")";
            }

            // Selezione settore
            String selectedSettoreStr = (String) JOptionPane.showInputDialog(this, 
                "Seleziona un settore:", "Selezione Settore", 
                JOptionPane.QUESTION_MESSAGE, null, settoriOptions, settoriOptions[0]);
            
            if (selectedSettoreStr == null) return;
            
            // Trova il settore corrispondente dall'indice selezionato
            int selectedIndex = -1;
            for (int i = 0; i < settoriOptions.length; i++) {
                if (settoriOptions[i].equals(selectedSettoreStr)) {
                    selectedIndex = i;
                    break;
                }
            }
            
            if (selectedIndex == -1) return;
            
            Settore selectedSettore = settori.get(selectedIndex);
            
            // Verifica posti disponibili per abbonamenti
            int postiDisponibili = clienteController.getDisponibilitaAbbonamentiSettore(
                selectedSettore.getIdSettore(), stagione.trim());
            
            if (postiDisponibili <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "Nessun posto disponibile per abbonamenti in questo settore per la stagione " + stagione.trim() +
                    "\nTutti i posti sono già stati sottoscritti.");
                return;
            }
            
            // Conferma abbonamento con informazioni sui posti disponibili
            int confirm = JOptionPane.showConfirmDialog(this,
                "Confermi l'abbonamento per:\nStadio: " + selectedStadio.getNome() + 
                "\nSettore: " + selectedSettore.getNomeSettore() + 
                "\nStagione: " + stagione + 
                "\n\nPosti disponibili: " + postiDisponibili + "?",
                "Conferma Abbonamento", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = clienteController.sottoscriviAbbonamento(
                    utenteCorrente.getIdUtente(), 
                    selectedSettore.getIdSettore(), 
                    stagione.trim());
                
                if (success) {
                    JOptionPane.showMessageDialog(this, "Abbonamento sottoscritto con successo!");
                    // Ricarica la scheda abbonamenti
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, "Errore durante la sottoscrizione dell'abbonamento");
                }
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void logout() {
        authController.logout();
        SelezioneRuoloFrame selezioneFrame = new SelezioneRuoloFrame();
        selezioneFrame.setVisible(true);
        dispose();
    }
}
