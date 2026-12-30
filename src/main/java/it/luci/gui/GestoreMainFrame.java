package it.luci.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import it.luci.controller.AuthController;
import it.luci.controller.GestoreController;
import it.luci.model.Evento;
import it.luci.model.FaseVendita;
import it.luci.model.Settore;
import it.luci.model.Stadio;
import it.luci.model.Utente;

public class GestoreMainFrame extends JFrame {
    private final AuthController authController;
    private final GestoreController gestoreController;
    private final Utente utenteCorrente;
    
    private JTabbedPane tabbedPane;
    private DefaultTableModel stadiTableModel;
    private DefaultTableModel settoriTableModel;
    private DefaultTableModel eventiTableModel;
    private DefaultTableModel fasiTableModel;
    
    public GestoreMainFrame(AuthController authController) {
        this.authController = authController;
        this.gestoreController = new GestoreController();
        this.utenteCorrente = authController.getUtenteCorrente();
        
        initializeComponents();
        loadData();
    }
    
    private void initializeComponents() {
        setTitle("Sistema Biglietteria - Gestore: " + utenteCorrente.getNomeCompleto());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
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
        
        // Tab Stadi
        JPanel stadiPanel = createStadiPanel();
        tabbedPane.addTab("Gestione Stadi", stadiPanel);
        
        // Tab Eventi
        JPanel eventiPanel = createEventiPanel();
        tabbedPane.addTab("Gestione Eventi", eventiPanel);
        
        // Tab Fasi Vendita
        JPanel fasiPanel = createFasiPanel();
        tabbedPane.addTab("Fasi di Vendita", fasiPanel);
        
        add(tabbedPane);
    }
    
    private JPanel createStadiPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Titolo
        JLabel titleLabel = new JLabel("Gestione Stadi e Settori", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Split pane per stadi e settori
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        // Panel stadi (sinistra)
        JPanel stadiLeftPanel = new JPanel(new BorderLayout());
        stadiLeftPanel.setBorder(BorderFactory.createTitledBorder("Stadi"));
        
        String[] stadiColumns = {"ID", "Nome", "Città", "Indirizzo"};
        stadiTableModel = new DefaultTableModel(stadiColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable stadiTable = new JTable(stadiTableModel);
        stadiTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stadiTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSettoriForSelectedStadio(stadiTable);
            }
        });
        
        stadiLeftPanel.add(new JScrollPane(stadiTable), BorderLayout.CENTER);
        
        // Pulsanti stadi
        JPanel stadiButtonPanel = new JPanel(new FlowLayout());
        JButton nuovoStadioButton = new JButton("Nuovo Stadio");
        nuovoStadioButton.addActionListener(e -> nuovoStadio());
        JButton modificaStadioButton = new JButton("Modifica");
        modificaStadioButton.addActionListener(e -> modificaStadio(stadiTable));
        JButton eliminaStadioButton = new JButton("Elimina");
        eliminaStadioButton.addActionListener(e -> eliminaStadio(stadiTable));
        
        stadiButtonPanel.add(nuovoStadioButton);
        stadiButtonPanel.add(modificaStadioButton);
        stadiButtonPanel.add(eliminaStadioButton);
        stadiLeftPanel.add(stadiButtonPanel, BorderLayout.SOUTH);
        
        // Panel settori (destra)
        JPanel settoriRightPanel = new JPanel(new BorderLayout());
        settoriRightPanel.setBorder(BorderFactory.createTitledBorder("Settori"));
        
        String[] settoriColumns = {"ID", "Nome Settore", "Capienza"};
        settoriTableModel = new DefaultTableModel(settoriColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable settoriTable = new JTable(settoriTableModel);
        settoriTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        settoriRightPanel.add(new JScrollPane(settoriTable), BorderLayout.CENTER);
        
        // Pulsanti settori
        JPanel settoriButtonPanel = new JPanel(new FlowLayout());
        JButton nuovoSettoreButton = new JButton("Nuovo Settore");
        nuovoSettoreButton.addActionListener(e -> nuovoSettore(stadiTable));
        JButton modificaSettoreButton = new JButton("Modifica");
        modificaSettoreButton.addActionListener(e -> modificaSettore(settoriTable));
        JButton eliminaSettoreButton = new JButton("Elimina");
        eliminaSettoreButton.addActionListener(e -> eliminaSettore(settoriTable));
        
        settoriButtonPanel.add(nuovoSettoreButton);
        settoriButtonPanel.add(modificaSettoreButton);
        settoriButtonPanel.add(eliminaSettoreButton);
        settoriRightPanel.add(settoriButtonPanel, BorderLayout.SOUTH);
        
        splitPane.setLeftComponent(stadiLeftPanel);
        splitPane.setRightComponent(settoriRightPanel);
        splitPane.setDividerLocation(500);
        
        panel.add(splitPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createEventiPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Titolo
        JLabel titleLabel = new JLabel("Gestione Eventi", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Tabella eventi
        String[] eventiColumns = {"ID", "Nome Evento", "Stadio", "Data/Ora", "Stagione", "Prezzo Base"};
        eventiTableModel = new DefaultTableModel(eventiColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable eventiTable = new JTable(eventiTableModel);
        eventiTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        panel.add(new JScrollPane(eventiTable), BorderLayout.CENTER);
        
        // Pulsanti
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton nuovoEventoButton = new JButton("Nuovo Evento");
        nuovoEventoButton.addActionListener(e -> nuovoEvento());
        JButton modificaEventoButton = new JButton("Modifica");
        modificaEventoButton.addActionListener(e -> modificaEvento(eventiTable));
        JButton eliminaEventoButton = new JButton("Elimina");
        eliminaEventoButton.addActionListener(e -> eliminaEvento(eventiTable));
        JButton refreshButton = new JButton("Aggiorna");
        refreshButton.addActionListener(e -> loadEventi());
        
        buttonPanel.add(nuovoEventoButton);
        buttonPanel.add(modificaEventoButton);
        buttonPanel.add(eliminaEventoButton);
        buttonPanel.add(refreshButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createFasiPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Titolo
        JLabel titleLabel = new JLabel("Gestione Fasi di Vendita", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Tabella fasi
        String[] fasiColumns = {"ID", "Evento", "Tipo Fase", "Data Inizio", "Data Fine"};
        fasiTableModel = new DefaultTableModel(fasiColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable fasiTable = new JTable(fasiTableModel);
        fasiTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        panel.add(new JScrollPane(fasiTable), BorderLayout.CENTER);
        
        // Pulsanti
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton nuovaFaseButton = new JButton("Nuova Fase");
        nuovaFaseButton.addActionListener(e -> nuovaFase());
        JButton modificaFaseButton = new JButton("Modifica");
        modificaFaseButton.addActionListener(e -> modificaFase(fasiTable));
        JButton eliminaFaseButton = new JButton("Elimina");
        eliminaFaseButton.addActionListener(e -> eliminaFase(fasiTable));
        JButton refreshButton = new JButton("Aggiorna");
        refreshButton.addActionListener(e -> loadFasi());
        
        buttonPanel.add(nuovaFaseButton);
        buttonPanel.add(modificaFaseButton);
        buttonPanel.add(eliminaFaseButton);
        buttonPanel.add(refreshButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void loadData() {
        loadStadi();
        loadEventi();
        loadFasi();
    }
    
    private void loadStadi() {
        stadiTableModel.setRowCount(0);
        try {
            List<Stadio> stadi = gestoreController.getAllStadi();
            for (Stadio stadio : stadi) {
                Object[] row = {
                    stadio.getIdStadio(),
                    stadio.getNome(),
                    stadio.getCitta(),
                    stadio.getIndirizzo()
                };
                stadiTableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento stadi: " + e.getMessage());
        }
    }
    
    private void loadSettoriForSelectedStadio(JTable stadiTable) {
        settoriTableModel.setRowCount(0);
        int selectedRow = stadiTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int idStadio = (Integer) stadiTableModel.getValueAt(selectedRow, 0);
        
        try {
            List<Settore> settori = gestoreController.getSettoriByStadio(idStadio);
            for (Settore settore : settori) {
                Object[] row = {
                    settore.getIdSettore(),
                    settore.getNomeSettore(),
                    settore.getCapienzaMassima()
                };
                settoriTableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento settori: " + e.getMessage());
        }
    }
    
    private void loadEventi() {
        eventiTableModel.setRowCount(0);
        try {
            List<Evento> eventi = gestoreController.getEventiByGestore(utenteCorrente.getIdUtente());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (Evento evento : eventi) {
                Object[] row = {
                    evento.getIdEvento(),
                    evento.getNomeEvento(),
                    "Stadio ID: " + evento.getIdStadio(),
                    evento.getDataOra().format(formatter),
                    evento.getStagione(),
                    "€" + evento.getPrezzoBigliettoBase()
                };
                eventiTableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento eventi: " + e.getMessage());
        }
    }
    
    private void loadFasi() {
        fasiTableModel.setRowCount(0);
        try {
            List<Evento> eventi = gestoreController.getEventiByGestore(utenteCorrente.getIdUtente());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (Evento evento : eventi) {
                List<FaseVendita> fasi = gestoreController.getFasiByEvento(evento.getIdEvento());
                for (FaseVendita fase : fasi) {
                    Object[] row = {
                        fase.getIdFase(),
                        evento.getNomeEvento(),
                        fase.getTipoFase().name(),
                        fase.getDataInizio().format(formatter),
                        fase.getDataFine().format(formatter)
                    };
                    fasiTableModel.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento fasi: " + e.getMessage());
        }
    }
    
    // Metodi per gestione stadi
    private void nuovoStadio() {
        StadioDialog dialog = new StadioDialog(this, null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try {
                Stadio stadio = dialog.getStadio();
                if (gestoreController.salvaStadio(stadio)) {
                    JOptionPane.showMessageDialog(this, "Stadio creato con successo!");
                    loadStadi();
                } else {
                    JOptionPane.showMessageDialog(this, "Errore nella creazione dello stadio");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
            }
        }
    }
    
    private void modificaStadio(JTable stadiTable) {
        int selectedRow = stadiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona uno stadio da modificare");
            return;
        }
        
        int idStadio = (Integer) stadiTableModel.getValueAt(selectedRow, 0);
        try {
            Optional<Stadio> stadio = gestoreController.getStadioById(idStadio);
            if (stadio.isPresent()) {
                StadioDialog dialog = new StadioDialog(this, stadio.get());
                dialog.setVisible(true);
                if (dialog.isConfirmed()) {
                    Stadio stadioModificato = dialog.getStadio();
                    if (gestoreController.salvaStadio(stadioModificato)) {
                        JOptionPane.showMessageDialog(this, "Stadio modificato con successo!");
                        loadStadi();
                    } else {
                        JOptionPane.showMessageDialog(this, "Errore nella modifica dello stadio");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }
    
    private void eliminaStadio(JTable stadiTable) {
        int selectedRow = stadiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona uno stadio da eliminare");
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, "Sei sicuro di voler eliminare lo stadio?", 
            "Conferma eliminazione", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            int idStadio = (Integer) stadiTableModel.getValueAt(selectedRow, 0);
            try {
                if (gestoreController.eliminaStadio(idStadio)) {
                    JOptionPane.showMessageDialog(this, "Stadio eliminato con successo!");
                    loadStadi();
                } else {
                    JOptionPane.showMessageDialog(this, "Errore nell'eliminazione dello stadio");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
            }
        }
    }
    
    // Metodi per gestione settori
    private void nuovoSettore(JTable stadiTable) {
        int selectedRow = stadiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona prima uno stadio");
            return;
        }
        
        int idStadio = (Integer) stadiTableModel.getValueAt(selectedRow, 0);
        SettoreDialog dialog = new SettoreDialog(this, null, idStadio);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try {
                Settore settore = dialog.getSettore();
                if (gestoreController.salvaSettore(settore)) {
                    JOptionPane.showMessageDialog(this, "Settore creato con successo!");
                    loadSettori(idStadio);
                } else {
                    JOptionPane.showMessageDialog(this, "Errore nella creazione del settore");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
            }
        }
    }
    
    private void modificaSettore(JTable settoriTable) {
        int selectedRow = settoriTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona un settore da modificare");
            return;
        }
        
        int idSettore = (Integer) settoriTableModel.getValueAt(selectedRow, 0);
        try {
            Optional<Settore> settore = gestoreController.getSettoreById(idSettore);
            if (settore.isPresent()) {
                SettoreDialog dialog = new SettoreDialog(this, settore.get(), settore.get().getIdStadio());
                dialog.setVisible(true);
                if (dialog.isConfirmed()) {
                    Settore settoreModificato = dialog.getSettore();
                    if (gestoreController.salvaSettore(settoreModificato)) {
                        JOptionPane.showMessageDialog(this, "Settore modificato con successo!");
                        loadSettori(settoreModificato.getIdStadio());
                    } else {
                        JOptionPane.showMessageDialog(this, "Errore nella modifica del settore");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }
    
    private void eliminaSettore(JTable settoriTable) {
        int selectedRow = settoriTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona un settore da eliminare");
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, "Sei sicuro di voler eliminare il settore?", 
            "Conferma eliminazione", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            int idSettore = (Integer) settoriTableModel.getValueAt(selectedRow, 0);
            try {
                Optional<Settore> settore = gestoreController.getSettoreById(idSettore);
                if (settore.isPresent()) {
                    if (gestoreController.eliminaSettore(idSettore)) {
                        JOptionPane.showMessageDialog(this, "Settore eliminato con successo!");
                        loadSettori(settore.get().getIdStadio());
                    } else {
                        JOptionPane.showMessageDialog(this, "Errore nell'eliminazione del settore");
                    }
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
            }
        }
    }
    
    // Metodi per gestione eventi (implementazione semplificata)
    private void nuovoEvento() {
        try {
            // Carica stadi disponibili
            List<Stadio> stadi = gestoreController.getAllStadi();
            if (stadi.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nessuno stadio disponibile. Crea prima uno stadio.");
                return;
            }
            
            // Selezione stadio
            Stadio stadioSelezionato = (Stadio) JOptionPane.showInputDialog(this,
                "Seleziona uno stadio:", "Selezione Stadio",
                JOptionPane.QUESTION_MESSAGE, null, stadi.toArray(), stadi.get(0));
            
            if (stadioSelezionato == null) return;
            
            // Inserimento nome evento
            String nomeEvento = JOptionPane.showInputDialog(this, "Inserisci il nome dell'evento:");
            if (nomeEvento == null || nomeEvento.trim().isEmpty()) return;
            
            // Inserimento data e ora
            String dataOraStr = JOptionPane.showInputDialog(this, 
                "Inserisci data e ora (formato: yyyy-MM-dd HH:mm):", "2025-07-15 20:45");
            if (dataOraStr == null || dataOraStr.trim().isEmpty()) return;
            
            // Inserimento stagione
            String stagione = JOptionPane.showInputDialog(this, "Inserisci la stagione:", "2024/2025");
            if (stagione == null || stagione.trim().isEmpty()) return;
            
            // Inserimento prezzo base
            String prezzoStr = JOptionPane.showInputDialog(this, "Inserisci il prezzo base (€):", "50.00");
            if (prezzoStr == null || prezzoStr.trim().isEmpty()) return;
            
            // Validazione e parsing
            LocalDateTime dataOra;
            BigDecimal prezzoBase;
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                dataOra = LocalDateTime.parse(dataOraStr.trim(), formatter);
                prezzoBase = new BigDecimal(prezzoStr.trim());
                
                if (prezzoBase.compareTo(BigDecimal.ZERO) < 0) {
                    JOptionPane.showMessageDialog(this, "Il prezzo deve essere maggiore o uguale a zero");
                    return;
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Formato non valido per data/ora o prezzo");
                return;
            }
            
            // Crea e salva l'evento
            Evento nuovoEvento = new Evento(stadioSelezionato.getIdStadio(), nomeEvento.trim(), 
                dataOra, stagione.trim(), prezzoBase, utenteCorrente.getIdUtente());
            
            boolean success = gestoreController.salvaEvento(nuovoEvento);
            if (success) {
                JOptionPane.showMessageDialog(this, "Evento creato con successo!");
                loadData(); // Ricarica i dati
            } else {
                JOptionPane.showMessageDialog(this, "Errore durante la creazione dell'evento");
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }
    
    private void modificaEvento(JTable eventiTable) {
        int selectedRow = eventiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona un evento da modificare");
            return;
        }
        
        int idEvento = (Integer) eventiTableModel.getValueAt(selectedRow, 0);
        try {
            Optional<Evento> evento = gestoreController.getEventoById(idEvento);
            if (evento.isPresent()) {
                EventoDialog dialog = new EventoDialog(this, gestoreController, evento.get(), utenteCorrente.getIdUtente());
                dialog.setVisible(true);
                if (dialog.isConfermato()) {
                    JOptionPane.showMessageDialog(this, "Evento modificato con successo!");
                    loadEventi();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }
    
    private void eliminaEvento(JTable eventiTable) {
        int selectedRow = eventiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona un evento da eliminare");
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, "Sei sicuro di voler eliminare l'evento?", 
            "Conferma eliminazione", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            int idEvento = (Integer) eventiTableModel.getValueAt(selectedRow, 0);
            try {
                if (gestoreController.eliminaEvento(idEvento)) {
                    JOptionPane.showMessageDialog(this, "Evento eliminato con successo!");
                    loadEventi();
                } else {
                    JOptionPane.showMessageDialog(this, "Errore nell'eliminazione dell'evento");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
            }
        }
    }
    
    // Metodi per gestione fasi
    private void nuovaFase() {
        // Chiedi di selezionare un evento per la fase
        try {
            List<Evento> eventi = gestoreController.getAllEventi();
            if (eventi.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nessun evento disponibile. Crea prima un evento.");
                return;
            }
            
            Evento eventoSelezionato = (Evento) JOptionPane.showInputDialog(this,
                "Seleziona un evento:", "Selezione Evento",
                JOptionPane.QUESTION_MESSAGE, null, eventi.toArray(), eventi.get(0));
            
            if (eventoSelezionato == null) return;
            
            FaseVenditaDialog dialog = new FaseVenditaDialog(this, null, eventoSelezionato.getIdEvento());
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                FaseVendita fase = dialog.getFaseVendita();
                if (gestoreController.salvaFaseVendita(fase)) {
                    JOptionPane.showMessageDialog(this, "Fase di vendita creata con successo!");
                    loadFasi();
                } else {
                    JOptionPane.showMessageDialog(this, "Errore nella creazione della fase di vendita");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }
    
    private void modificaFase(JTable fasiTable) {
        int selectedRow = fasiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona una fase da modificare");
            return;
        }
        
        int idFase = (Integer) fasiTableModel.getValueAt(selectedRow, 0);
        try {
            Optional<FaseVendita> fase = gestoreController.getFaseById(idFase);
            if (fase.isPresent()) {
                FaseVenditaDialog dialog = new FaseVenditaDialog(this, fase.get(), fase.get().getIdEvento());
                dialog.setVisible(true);
                if (dialog.isConfirmed()) {
                    FaseVendita faseModificata = dialog.getFaseVendita();
                    if (gestoreController.salvaFaseVendita(faseModificata)) {
                        JOptionPane.showMessageDialog(this, "Fase di vendita modificata con successo!");
                        loadFasi();
                    } else {
                        JOptionPane.showMessageDialog(this, "Errore nella modifica della fase di vendita");
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }
    
    private void eliminaFase(JTable fasiTable) {
        int selectedRow = fasiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona una fase da eliminare");
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(this, "Sei sicuro di voler eliminare la fase di vendita?", 
            "Conferma eliminazione", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            int idFase = (Integer) fasiTableModel.getValueAt(selectedRow, 0);
            try {
                if (gestoreController.eliminaFaseVendita(idFase)) {
                    JOptionPane.showMessageDialog(this, "Fase di vendita eliminata con successo!");
                    loadFasi();
                } else {
                    JOptionPane.showMessageDialog(this, "Errore nell'eliminazione della fase di vendita");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
            }
        }
    }
    
    private void logout() {
        authController.logout();
        SelezioneRuoloFrame selezioneFrame = new SelezioneRuoloFrame();
        selezioneFrame.setVisible(true);
        dispose();
    }
    
    private void loadSettori(int idStadio) {
        settoriTableModel.setRowCount(0);
        
        try {
            List<Settore> settori = gestoreController.getSettoriByStadio(idStadio);
            for (Settore settore : settori) {
                Object[] row = {
                    settore.getIdSettore(),
                    settore.getNomeSettore(),
                    settore.getCapienzaMassima()
                };
                settoriTableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore nel caricamento settori: " + e.getMessage());
        }
    }
}
