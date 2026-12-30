package it.luci.gui;

import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import it.luci.model.Settore;

public class SettoreDialog extends JDialog {
    private boolean confirmed = false;
    private Settore settore;
    private int idStadio;
    
    private JTextField nomeSettoreField;
    private JTextField capienzaField;
    
    public SettoreDialog(Frame parent, Settore settore, int idStadio) {
        super(parent, "Gestione Settore", true);
        this.settore = settore;
        this.idStadio = idStadio;
        
        initializeComponents();
        
        if (settore != null) {
            loadSettoreData();
        }
    }
    
    private void initializeComponents() {
        setSize(400, 200);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Nome Settore
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        mainPanel.add(new JLabel("Nome Settore:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        nomeSettoreField = new JTextField(20);
        mainPanel.add(nomeSettoreField, gbc);
        
        // Capienza Massima
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("Capienza Massima:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        capienzaField = new JTextField(20);
        mainPanel.add(capienzaField, gbc);
        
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
        
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.insets = new Insets(20, 5, 5, 5);
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
    }
    
    private void loadSettoreData() {
        nomeSettoreField.setText(settore.getNomeSettore());
        capienzaField.setText(String.valueOf(settore.getCapienzaMassima()));
    }
    
    private boolean validateAndSave() {
        String nomeSettore = nomeSettoreField.getText().trim();
        String capienzaStr = capienzaField.getText().trim();
        
        if (nomeSettore.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Il nome del settore è obbligatorio", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        int capienza;
        try {
            capienza = Integer.parseInt(capienzaStr);
            if (capienza <= 0) {
                JOptionPane.showMessageDialog(this, "La capienza deve essere un numero positivo", "Errore", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La capienza deve essere un numero valido", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (settore == null) {
            settore = new Settore();
        }
        
        settore.setIdStadio(idStadio);
        settore.setNomeSettore(nomeSettore);
        settore.setCapienzaMassima(capienza);
        
        return true;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Settore getSettore() {
        return settore;
    }
}
