package it.luci.gui;

import it.luci.controller.AuthController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SelezioneRuoloFrame extends JFrame {
    private final AuthController authController;
    
    public SelezioneRuoloFrame() {
        this.authController = new AuthController();
        initializeComponents();
    }
    
    private void initializeComponents() {
        setTitle("Sistema di Biglietteria - Selezione Ruolo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Panel principale
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Titolo
        JLabel titleLabel = new JLabel("Benvenuto nel Sistema di Biglietteria", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        
        // Panel per i pulsanti
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 20));
        
        // Pulsante Cliente
        JButton clienteButton = new JButton("ACCEDI COME CLIENTE");
        clienteButton.setFont(new Font("Arial", Font.BOLD, 16));
        clienteButton.setPreferredSize(new Dimension(250, 50));
        clienteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                apriLoginFrame(false);
            }
        });
        
        // Pulsante Gestore
        JButton gestoreButton = new JButton("ACCEDI COME GESTORE");
        gestoreButton.setFont(new Font("Arial", Font.BOLD, 16));
        gestoreButton.setPreferredSize(new Dimension(250, 50));
        gestoreButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                apriLoginFrame(true);
            }
        });
        
        buttonPanel.add(clienteButton);
        buttonPanel.add(gestoreButton);
        
        // Aggiunge componenti al panel principale
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void apriLoginFrame(boolean isGestore) {
        LoginFrame loginFrame = new LoginFrame(authController, isGestore, this);
        loginFrame.setVisible(true);
        this.setVisible(false);
    }
    
    public void mostraFrame() {
        setVisible(true);
    }
}
