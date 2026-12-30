package it.luci.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import it.luci.controller.GestoreController;
import it.luci.model.Evento;
import it.luci.model.Stadio;

public class EventoDialog extends JDialog {
    private final GestoreController gestoreController;
    private final Evento evento; // null per nuovo evento
    private final int idGestore; // ID del gestore che sta creando/modificando l'evento
    private boolean confermato = false;
    
    private JTextField nomeEventoField;
    private JTextField dataOraField;
    private JTextField stagioneField;
    private JTextField prezzoBaseField;
    private JComboBox<Stadio> stadioComboBox;
    
    public EventoDialog(JFrame parent, GestoreController gestoreController, Evento evento, int idGestore) {
        super(parent, evento == null ? "Nuovo Evento" : "Modifica Evento", true);
        this.gestoreController = gestoreController;
        this.evento = evento;
        this.idGestore = idGestore;
        
        initializeComponents();
        loadData();
        
        if (evento != null) {
            populateFields();
        }
    }
    
    private void initializeComponents() {
        setSize(500, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Nome evento
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("Nome Evento:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        nomeEventoField = new JTextField(30);
        formPanel.add(nomeEventoField, gbc);
        
        // Stadio
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Stadio:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        stadioComboBox = new JComboBox<>();
        formPanel.add(stadioComboBox, gbc);
        
        // Data e ora
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Data e Ora (yyyy-MM-dd HH:mm):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        dataOraField = new JTextField(30);
        dataOraField.setToolTipText("Formato: 2025-07-15 20:45");
        formPanel.add(dataOraField, gbc);
        
        // Stagione
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Stagione:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        stagioneField = new JTextField("2024/2025", 30);
        formPanel.add(stagioneField, gbc);
        
        // Prezzo base
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Prezzo Base (€):"), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        prezzoBaseField = new JTextField(30);
        formPanel.add(prezzoBaseField, gbc);
        
        add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton salvaButton = new JButton("Salva");
        salvaButton.addActionListener(e -> salvaEvento());
        JButton annullaButton = new JButton("Annulla");
        annullaButton.addActionListener(e -> dispose());
        
        buttonPanel.add(salvaButton);
        buttonPanel.add(annullaButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadData() {
        try {
            List<Stadio> stadi = gestoreController.getAllStadi();
            stadioComboBox.removeAllItems();
            for (Stadio stadio : stadi) {
                stadioComboBox.addItem(stadio);
            }
        } catch (RuntimeException e) {
            if (e.getCause() instanceof it.luci.exceptions.DatabaseException) {
                JOptionPane.showMessageDialog(this, "Errore di database nel caricamento stadi: " + e.getCause().getMessage());
            } else {
                JOptionPane.showMessageDialog(this, "Errore caricamento stadi: " + e.getMessage());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore caricamento stadi: " + e.getMessage());
        }
    }
    
    private void populateFields() {
        if (evento != null) {
            nomeEventoField.setText(evento.getNomeEvento());
            stagioneField.setText(evento.getStagione());
            prezzoBaseField.setText(evento.getPrezzoBigliettoBase().toString());
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            dataOraField.setText(evento.getDataOra().format(formatter));
            
            // Seleziona lo stadio corretto
            try {
                for (int i = 0; i < stadioComboBox.getItemCount(); i++) {
                    Stadio stadio = stadioComboBox.getItemAt(i);
                    if (stadio.getIdStadio() == evento.getIdStadio()) {
                        stadioComboBox.setSelectedIndex(i);
                        break;
                    }
                }
            } catch (Exception e) {
                System.err.println("Errore nel selezionare lo stadio: " + e.getMessage());
            }
        }
    }
    
    private void salvaEvento() {
        try {
            // Validazione input
            String nomeEvento = nomeEventoField.getText().trim();
            String dataOraStr = dataOraField.getText().trim();
            String stagione = stagioneField.getText().trim();
            String prezzoStr = prezzoBaseField.getText().trim();
            Stadio stadioSelezionato = (Stadio) stadioComboBox.getSelectedItem();
            
            if (nomeEvento.isEmpty() || dataOraStr.isEmpty() || stagione.isEmpty() || 
                prezzoStr.isEmpty() || stadioSelezionato == null) {
                JOptionPane.showMessageDialog(this, "Tutti i campi sono obbligatori");
                return;
            }
            
            // Parsing data
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime dataOra = LocalDateTime.parse(dataOraStr, formatter);
            
            // Parsing prezzo
            BigDecimal prezzoBase = new BigDecimal(prezzoStr);
            if (prezzoBase.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "Il prezzo deve essere maggiore o uguale a zero");
                return;
            }
            
            // Crea o aggiorna l'evento
            Evento eventoToSave;
            if (evento == null) {
                // Nuovo evento
                eventoToSave = new Evento(stadioSelezionato.getIdStadio(), nomeEvento, dataOra, stagione, prezzoBase, idGestore);
            } else {
                // Modifica evento esistente
                eventoToSave = evento;
                eventoToSave.setIdStadio(stadioSelezionato.getIdStadio());
                eventoToSave.setNomeEvento(nomeEvento);
                eventoToSave.setDataOra(dataOra);
                eventoToSave.setStagione(stagione);
                eventoToSave.setPrezzoBigliettoBase(prezzoBase);
            }
            
            boolean success = gestoreController.salvaEvento(eventoToSave);
            if (success) {
                confermato = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Errore durante il salvataggio");
            }
        } catch (RuntimeException e) {
            if (e.getCause() instanceof it.luci.exceptions.DatabaseException) {
                JOptionPane.showMessageDialog(this, "Errore di database durante il salvataggio: " + e.getCause().getMessage());
            } else {
                JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }
    
    public boolean isConfermato() {
        return confermato;
    }
}
