package it.luci.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import it.luci.controller.ClienteController;
import it.luci.model.Abbonamento;
import it.luci.model.Settore;
import it.luci.model.Stadio;
import it.luci.model.Utente;

public class AbbonamentiDialog extends JDialog {
    private final ClienteController clienteController;
    private final Utente cliente;
    private JTable abbonamentiTable;
    private DefaultTableModel abbonamentiTableModel;
    private JComboBox<Stadio> stadioComboBox;
    private JComboBox<Settore> settoreComboBox;
    private JTextField stagioneField;

    public AbbonamentiDialog(JFrame parent, ClienteController clienteController, Utente cliente) {
        super(parent, "Gestione Abbonamenti", true);
        this.clienteController = clienteController;
        this.cliente = cliente;
        
        initializeComponents();
        loadData();
    }

    private void initializeComponents() {
        setSize(800, 600);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // Panel superiore - Form per nuovo abbonamento
        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.NORTH);

        // Panel centrale - Tabella abbonamenti esistenti
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // Panel inferiore - Bottoni
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Nuovo Abbonamento"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Stadio
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Stadio:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        stadioComboBox = new JComboBox<>();
        stadioComboBox.addActionListener(e -> loadSettori());
        panel.add(stadioComboBox, gbc);

        // Settore
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Settore:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        settoreComboBox = new JComboBox<>();
        panel.add(settoreComboBox, gbc);

        // Stagione
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Stagione:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        stagioneField = new JTextField("2024/2025", 15);
        panel.add(stagioneField, gbc);

        // Bottone Sottoscrivi
        gbc.gridx = 2; gbc.gridy = 1;
        JButton sottoscriviButton = new JButton("Sottoscrivi Abbonamento");
        sottoscriviButton.addActionListener(e -> sottoscriviAbbonamento());
        panel.add(sottoscriviButton, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("I Miei Abbonamenti"));

        // Tabella
        String[] columnNames = {"ID", "Stadio", "Settore", "Stagione", "Capienza Max"};
        abbonamentiTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        abbonamentiTable = new JTable(abbonamentiTableModel);
        abbonamentiTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(abbonamentiTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());

        JButton cancellaButton = new JButton("Cancella Abbonamento");
        cancellaButton.addActionListener(e -> cancellaAbbonamento());
        panel.add(cancellaButton);

        JButton chiudiButton = new JButton("Chiudi");
        chiudiButton.addActionListener(e -> dispose());
        panel.add(chiudiButton);

        return panel;
    }

    private void loadData() {
        // Carica stadi
        try {
            List<Stadio> stadi = clienteController.getAllStadi();
            stadioComboBox.removeAllItems();
            for (Stadio stadio : stadi) {
                stadioComboBox.addItem(stadio);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore caricamento stadi: " + e.getMessage());
        }

        // Carica abbonamenti esistenti
        loadAbbonamenti();
    }

    private void loadSettori() {
        Stadio selectedStadio = (Stadio) stadioComboBox.getSelectedItem();
        if (selectedStadio == null) return;

        try {
            List<Settore> settori = clienteController.getSettoriByStadio(selectedStadio.getIdStadio());
            settoreComboBox.removeAllItems();
            for (Settore settore : settori) {
                settoreComboBox.addItem(settore);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore caricamento settori: " + e.getMessage());
        }
    }

    private void loadAbbonamenti() {
        abbonamentiTableModel.setRowCount(0);
        try {
            List<Abbonamento> abbonamenti = clienteController.getAbbonamentiCliente(cliente.getIdUtente());
            for (Abbonamento abbonamento : abbonamenti) {
                try {
                    Optional<Settore> settoreOpt = clienteController.getSettoreById(abbonamento.getIdSettore());
                    if (settoreOpt.isPresent()) {
                        Settore settore = settoreOpt.get();
                        Optional<Stadio> stadioOpt = clienteController.getStadioById(settore.getIdStadio());
                        String stadioNome = stadioOpt.isPresent() ? stadioOpt.get().getNome() : "Stadio sconosciuto";
                        Object[] row = {
                            abbonamento.getIdAbbonamento(),
                            stadioNome,
                            settore.getNomeSettore(),
                            abbonamento.getStagione(),
                            settore.getCapienzaMassima()
                        };
                        abbonamentiTableModel.addRow(row);
                    }
                } catch (RuntimeException e) {
                    if (e.getCause() instanceof it.luci.exceptions.DatabaseException) {
                        JOptionPane.showMessageDialog(this, "Errore di database nel caricamento abbonamento: " + e.getCause().getMessage());
                    } else if (e.getCause() instanceof it.luci.exceptions.AbbonamentoNotFoundException) {
                        JOptionPane.showMessageDialog(this, "Abbonamento non trovato: " + e.getCause().getMessage());
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Errore generico nel caricamento abbonamento: " + ex.getMessage());
                }
            }
        } catch (RuntimeException e) {
            if (e.getCause() instanceof it.luci.exceptions.DatabaseException) {
                JOptionPane.showMessageDialog(this, "Errore di database nel caricamento abbonamenti: " + e.getCause().getMessage());
            } else if (e.getCause() instanceof it.luci.exceptions.AbbonamentoNotFoundException) {
                JOptionPane.showMessageDialog(this, "Abbonamento non trovato: " + e.getCause().getMessage());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore caricamento abbonamenti: " + e.getMessage());
        }
    }

    private void sottoscriviAbbonamento() {
        Settore selectedSettore = (Settore) settoreComboBox.getSelectedItem();
        String stagione = stagioneField.getText().trim();

        if (selectedSettore == null || stagione.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleziona settore e inserisci stagione");
            return;
        }

        try {
            boolean success = clienteController.sottoscriviAbbonamento(
                cliente.getIdUtente(), 
                selectedSettore.getIdSettore(), 
                stagione
            );

            if (success) {
                JOptionPane.showMessageDialog(this, "Abbonamento sottoscritto con successo!");
                loadAbbonamenti();
            } else {
                JOptionPane.showMessageDialog(this, "Errore durante la sottoscrizione");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
        }
    }

    private void cancellaAbbonamento() {
        int selectedRow = abbonamentiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleziona un abbonamento da cancellare");
            return;
        }
        int idAbbonamento = (Integer) abbonamentiTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Sei sicuro di voler cancellare questo abbonamento?", 
            "Conferma Cancellazione", 
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = clienteController.cancellaAbbonamento(idAbbonamento);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Abbonamento cancellato con successo!");
                    loadAbbonamenti();
                } else {
                    JOptionPane.showMessageDialog(this, "Errore durante la cancellazione");
                }
            } catch (RuntimeException e) {
                if (e.getCause() instanceof it.luci.exceptions.DatabaseException) {
                    JOptionPane.showMessageDialog(this, "Errore di database durante la cancellazione: " + e.getCause().getMessage());
                } else if (e.getCause() instanceof it.luci.exceptions.AbbonamentoNotFoundException) {
                    JOptionPane.showMessageDialog(this, "Abbonamento non trovato: " + e.getCause().getMessage());
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Errore: " + e.getMessage());
            }
        }
    }
}
