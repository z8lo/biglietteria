package it.luci.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import it.luci.controller.AuthController;
import it.luci.model.Utente;

public class LoginFrame extends JFrame {
    private final AuthController authController;
    private final boolean isGestore;
    private final SelezioneRuoloFrame parentFrame;
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTabbedPane tabbedPane;
    
    // Campi per la registrazione
    private JTextField regUsernameField;
    private JPasswordField regPasswordField;
    private JPasswordField regConfirmPasswordField;
    private JTextField regNomeField;
    private JTextField regCognomeField;
    private JTextField regEmailField;
    private JTextField regCodiceFiscaleField;
    
    public LoginFrame(AuthController authController, boolean isGestore, SelezioneRuoloFrame parentFrame) {
        this.authController = authController;
        this.isGestore = isGestore;
        this.parentFrame = parentFrame;
        
        initializeComponents();
    }
    
    private void initializeComponents() {
        String ruolo = isGestore ? "Gestore" : "Cliente";
        setTitle("Login/Registrazione - " + ruolo);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Pannello principale con schede
        tabbedPane = new JTabbedPane();
        
        // Scheda Login
        JPanel loginPanel = createLoginPanel();
        tabbedPane.addTab("Login", loginPanel);
        
        // Scheda Registrazione
        JPanel registerPanel = createRegisterPanel();
        tabbedPane.addTab("Registrazione", registerPanel);
        
        add(tabbedPane);
        
        // Bottone Indietro
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backButton = new JButton("← Indietro");
        backButton.addActionListener(e -> {
            parentFrame.mostraFrame();
            dispose();
        });
        bottomPanel.add(backButton);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        panel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        usernameField = new JTextField(20);
        panel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Password:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        passwordField = new JPasswordField(20);
        panel.add(passwordField, gbc);
        
        // Pulsante Login
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.insets = new Insets(20, 5, 5, 5);
        JButton loginButton = new JButton("Accedi");
        loginButton.addActionListener(e -> effettuaLogin());
        panel.add(loginButton, gbc);
        
        return panel;
    }
    
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        int row = 0;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Username
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        regUsernameField = new JTextField(20);
        panel.add(regUsernameField, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        regPasswordField = new JPasswordField(20);
        panel.add(regPasswordField, gbc);
        
        // Conferma Password
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Conferma Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        regConfirmPasswordField = new JPasswordField(20);
        panel.add(regConfirmPasswordField, gbc);
        
        // Nome
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        regNomeField = new JTextField(20);
        panel.add(regNomeField, gbc);
        
        // Cognome
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Cognome:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        regCognomeField = new JTextField(20);
        panel.add(regCognomeField, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        regEmailField = new JTextField(20);
        panel.add(regEmailField, gbc);
        
        // Codice Fiscale
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Codice Fiscale:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        regCodiceFiscaleField = new JTextField(20);
        panel.add(regCodiceFiscaleField, gbc);
        
        // Pulsante Registrazione
        gbc.gridx = 1; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.insets = new Insets(20, 5, 5, 5);
        JButton registerButton = new JButton("Registrati");
        registerButton.addActionListener(e -> effettuaRegistrazione());
        panel.add(registerButton, gbc);
        
        return panel;
    }
    
    private void effettuaLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Inserisci username e password", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (authController.login(username, password)) {
            Utente utente = authController.getUtenteCorrente();
            
            // Verifica che il ruolo corrisponda
            boolean isCurrentUserGestore = utente.getRuolo() == Utente.TipoRuolo.GESTORE;
            if (isCurrentUserGestore != isGestore) {
                JOptionPane.showMessageDialog(this, "Ruolo non corretto per questa sezione", "Errore", JOptionPane.ERROR_MESSAGE);
                authController.logout();
                return;
            }
            
            // Apri la finestra appropriata
            if (isGestore) {
                GestoreMainFrame gestoreFrame = new GestoreMainFrame(authController);
                gestoreFrame.setVisible(true);
            } else {
                ClienteMainFrame clienteFrame = new ClienteMainFrame(authController);
                clienteFrame.setVisible(true);
            }
            
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Username o password errati", "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void effettuaRegistrazione() {
        String username = regUsernameField.getText().trim();
        String password = new String(regPasswordField.getPassword());
        String confirmPassword = new String(regConfirmPasswordField.getPassword());
        String nome = regNomeField.getText().trim();
        String cognome = regCognomeField.getText().trim();
        String email = regEmailField.getText().trim();
        String codiceFiscale = regCodiceFiscaleField.getText().trim().toUpperCase();
        
        // Validazioni
        if (username.isEmpty() || password.isEmpty() || nome.isEmpty() || 
            cognome.isEmpty() || email.isEmpty() || codiceFiscale.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tutti i campi sono obbligatori", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Le password non coincidono", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "La password deve essere di almeno 6 caratteri", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (codiceFiscale.length() != 16) {
            JOptionPane.showMessageDialog(this, "Il codice fiscale deve essere di 16 caratteri", "Errore", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Determina il ruolo
        Utente.TipoRuolo ruolo = isGestore ? Utente.TipoRuolo.GESTORE : Utente.TipoRuolo.CLIENTE;
        
        try {
            if (authController.registraUtente(username, password, nome, cognome, email, codiceFiscale, ruolo)) {
                JOptionPane.showMessageDialog(this, "Registrazione completata con successo!", "Successo", JOptionPane.INFORMATION_MESSAGE);
                
                // Passa alla scheda login
                tabbedPane.setSelectedIndex(0);
                
                // Pulisci i campi di registrazione
                clearRegistrationFields();
                
            } else {
                JOptionPane.showMessageDialog(this, "Errore durante la registrazione", "Errore", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearRegistrationFields() {
        regUsernameField.setText("");
        regPasswordField.setText("");
        regConfirmPasswordField.setText("");
        regNomeField.setText("");
        regCognomeField.setText("");
        regEmailField.setText("");
        regCodiceFiscaleField.setText("");
    }
}
