package com.pcservice.ui;

import com.pcservice.model.Client;
import com.pcservice.repository.ClientRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClientsPanel extends JPanel {

    private static final String[] COLUMNS = {"ID", "Име и фамилия", "Телефон", "Имейл"};

    private final MainFrame mainFrame;
    private final ClientRepository clientRepository;

    private final JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel countLabel;

    private List<Client> currentClients = new ArrayList<>();

    public ClientsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.clientRepository = new ClientRepository();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 14, 12, 14));

        // Горна лента за търсене (SELECT WHERE)
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.add(new JLabel("Търсене на клиент:"));
        searchField = new JTextField(24);
        searchField.setToolTipText("Търси по име, телефон или имейл");
        searchField.addActionListener(e -> loadClients());
        filterPanel.add(searchField);

        JButton searchBtn = new JButton("Търси");
        searchBtn.addActionListener(e -> loadClients());
        filterPanel.add(searchBtn);

        JButton clearBtn = new JButton("Изчисти");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadClients();
        });
        filterPanel.add(clearBtn);

        // Таблица с клиенти
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        int[] widths = {50, 240, 160, 260};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.setComponentPopupMenu(buildContextMenu());

        // Долна лента с CRUD бутони
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        JButton addBtn = new JButton("+ Нов клиент");
        JButton editBtn = new JButton("Редактирай");
        JButton deleteBtn = new JButton("Изтрий");
        JButton refreshBtn = new JButton("Опресни");

        addBtn.addActionListener(e -> onAddClient());
        editBtn.addActionListener(e -> onEditClient());
        deleteBtn.addActionListener(e -> onDeleteClient());
        refreshBtn.addActionListener(e -> loadClients());

        buttonsPanel.add(addBtn);
        buttonsPanel.add(editBtn);
        buttonsPanel.add(deleteBtn);
        buttonsPanel.add(refreshBtn);

        countLabel = new JLabel();
        countLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        countLabel.setForeground(new Color(24, 54, 96));

        bottomPanel.add(buttonsPanel, BorderLayout.WEST);
        bottomPanel.add(countLabel, BorderLayout.EAST);

        add(filterPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadClients();
    }

    private JPopupMenu buildContextMenu() {
        JPopupMenu popup = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("Редактирай клиента");
        editItem.addActionListener(e -> onEditClient());
        JMenuItem deleteItem = new JMenuItem("Изтрий клиента");
        deleteItem.addActionListener(e -> onDeleteClient());
        popup.add(editItem);
        popup.add(deleteItem);
        return popup;
    }

    public void loadClients() {
        String keyword = searchField.getText();
        if (keyword == null || keyword.isBlank()) {
            currentClients = clientRepository.findAll();
        } else {
            currentClients = clientRepository.search(keyword);
        }

        tableModel.setRowCount(0);
        for (Client client : currentClients) {
            tableModel.addRow(new Object[]{
                client.getId(),
                client.getFullName(),
                client.getPhone(),
                client.getEmail()
            });
        }

        countLabel.setText("Общо клиенти: " + currentClients.size());
        mainFrame.setStatusText("Заредени са " + currentClients.size() + " клиенти.");
    }

    private void onAddClient() {
        ClientDialog dialog = new ClientDialog(mainFrame, null);
        dialog.setVisible(true);
        Client created = dialog.getSavedClient();
        if (created != null) {
            clientRepository.insert(created);
            loadClients();
            mainFrame.setStatusText("Добавен е клиент: " + created.getFullName());
        }
    }

    private void onEditClient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Изберете клиент от таблицата за редакция.", "Информация", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Client selectedClient = currentClients.get(table.convertRowIndexToModel(selectedRow));
        ClientDialog dialog = new ClientDialog(mainFrame, selectedClient);
        dialog.setVisible(true);
        Client updated = dialog.getSavedClient();
        if (updated != null) {
            clientRepository.update(updated);
            loadClients();
            mainFrame.refreshOrders();
            mainFrame.setStatusText("Клиент #" + updated.getId() + " беше обновен.");
        }
    }

    private void onDeleteClient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Изберете клиент от таблицата за изтриване.", "Информация", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Client selectedClient = currentClients.get(table.convertRowIndexToModel(selectedRow));
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Изтриването на клиент \"" + selectedClient.getFullName() + "\" ще изтрие и всички негови поръчки.\nПродължаване?",
                "Потвърждение",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            clientRepository.delete(selectedClient.getId());
            loadClients();
            mainFrame.refreshOrders();
            mainFrame.setStatusText("Клиент \"" + selectedClient.getFullName() + "\" беше изтрит.");
        }
    }
}
