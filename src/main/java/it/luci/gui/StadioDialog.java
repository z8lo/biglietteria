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

import it.luci.model.Stadio;

public class StadioDialog extends JDialog {
    private boolean confirmed = false;
    private Stadio stadio;
    
    private JTextField nomeField;
    private JTextField cittaField;
    private JTextField indirizzoField;
    
    public StadioDialog(Frame parent, Stadio stadio) {
        super(parent, "Gestione Stadio", true);
        this.stadio = stadio;
        
        initializeComponents();
        
        if (stadio != null) {
            loadStadioData();
        }
    }
    
    private void initializeComponents() {
        setSize(400, 250);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Nome
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        mainPanel.add(new JLabel("Nome Stadio:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        nomeField = new JTextField(20);
        mainPanel.add(nomeField, gbc);
        
        // Città
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("Città:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        cittaField = new JTextField(20);
        mainPanel.add(cittaField, gbc);
        
        // Indirizzo
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("Indirizzo:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        indirizzoField = new JTextField(20);
        mainPanel.add(indirizzoField, gbc);
        
        // Pulsanti
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> {
            if (validateAndSave()) {
                confirmed = true;
                dispose();
            }
        });
        
        JButton cancelButton = new JButton("Annulla");
        cancelButton.addActionListener(e -> dispose());
        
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
    
    private void loadStadioData() {
        nomeField.setText(stadio.getNome());
        cittaField.setText(stadio.getCitta());
        indirizzoField.setText(stadio.getIndirizzo());
    }
    
    private boolean validateAndSave() {
        String nome = nomeField.getText().trim();
        String citta = cittaField.getText().trim();
        String indirizzo = indirizzoField.getText().trim();
        
        if (nome.isEmpty() || citta.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e città sono obbligatori", "Errore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (stadio == null) {
            stadio = new Stadio();
        }
        
        stadio.setNome(nome);
        stadio.setCitta(citta);
        stadio.setIndirizzo(indirizzo);
        
        return true;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Stadio getStadio() {
        return stadio;
    }
}
