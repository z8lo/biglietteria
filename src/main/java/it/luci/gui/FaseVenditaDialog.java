package it.luci.gui;

import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import it.luci.model.FaseVendita;

public class FaseVenditaDialog extends JDialog {
    private boolean confirmed = false;
    private FaseVendita faseVendita;
    private int idEvento;
    
    private JComboBox<FaseVendita.TipoFase> tipoFaseCombo;
    private JTextField dataInizioField;
    private JTextField dataFineField;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public FaseVenditaDialog(Frame parent, FaseVendita faseVendita, int idEvento) {
        super(parent, "Gestione Fase Vendita", true);
        this.faseVendita = faseVendita;
        this.idEvento = idEvento;
        
        initializeComponents();
        
        if (faseVendita != null) {
            loadFaseVenditaData();
        }
    }
    
    private void initializeComponents() {
        setSize(450, 250);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Tipo Fase
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        mainPanel.add(new JLabel("Tipo Fase:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        tipoFaseCombo = new JComboBox<>(FaseVendita.TipoFase.values());
        mainPanel.add(tipoFaseCombo, gbc);
        
        // Data Inizio
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("Data Inizio (dd/MM/yyyy HH:mm):"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        dataInizioField = new JTextField(20);
        mainPanel.add(dataInizioField, gbc);
        
        // Data Fine
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("Data Fine (dd/MM/yyyy HH:mm):"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        dataFineField = new JTextField(20);
        mainPanel.add(dataFineField, gbc);
        
        // Pulsanti
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> {
            if (validateAndSave()) {
                confirmed = true;
                setVisible(false);
            }
        });
        
        JButton cancelButton = new JButton("Annulla");
        cancelButton.addActionListener(e -> {
            confirmed = false;
            setVisible(false);
        });
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.insets = new Insets(20, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
    }
    
    private void loadFaseVenditaData() {
        tipoFaseCombo.setSelectedItem(faseVendita.getTipoFase());
        dataInizioField.setText(faseVendita.getDataInizio().format(FORMATTER));
        dataFineField.setText(faseVendita.getDataFine().format(FORMATTER));
    }
    
    private boolean validateAndSave() {
        FaseVendita.TipoFase tipoFase = (FaseVendita.TipoFase) tipoFaseCombo.getSelectedItem();
        String dataInizioStr = dataInizioField.getText().trim();
        String dataFineStr = dataFineField.getText().trim();
        
        if (dataInizioStr.isEmpty() || dataFineStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tutte le date sono obbligatorie", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        LocalDateTime dataInizio, dataFine;
        try {
            dataInizio = LocalDateTime.parse(dataInizioStr, FORMATTER);
            dataFine = LocalDateTime.parse(dataFineStr, FORMATTER);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Formato data non valido. Utilizzare: dd/MM/yyyy HH:mm", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (dataInizio.isAfter(dataFine)) {
            JOptionPane.showMessageDialog(this, "La data di inizio deve essere precedente alla data di fine", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (faseVendita == null) {
            faseVendita = new FaseVendita();
        }
        
        faseVendita.setIdEvento(idEvento);
        faseVendita.setTipoFase(tipoFase);
        faseVendita.setDataInizio(dataInizio);
        faseVendita.setDataFine(dataFine);
        
        return true;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public FaseVendita getFaseVendita() {
        return faseVendita;
    }
}
