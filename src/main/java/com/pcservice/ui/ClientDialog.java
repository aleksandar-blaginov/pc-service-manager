package com.pcservice.ui;

import com.pcservice.model.Client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ClientDialog extends JDialog {

    private final JTextField fullNameField;
    private final JTextField phoneField;
    private final JTextField emailField;

    private final Client existingClient;
    private Client savedClient;

    public ClientDialog(Frame owner, Client existingClient) {
        super(owner, existingClient == null ? "Нов клиент" : "Редакция на клиент #" + existingClient.getId(), true);
        this.existingClient = existingClient;

        fullNameField = new JTextField(24);
        phoneField = new JTextField(24);
        emailField = new JTextField(24);

        if (existingClient != null) {
            fullNameField.setText(existingClient.getFullName());
            phoneField.setText(existingClient.getPhone());
            emailField.setText(existingClient.getEmail() != null ? existingClient.getEmail() : "");
        }

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(16, 18, 12, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(formPanel, gbc, 0, "Име и фамилия:", fullNameField);
        addRow(formPanel, gbc, 1, "Телефон:", phoneField);
        addRow(formPanel, gbc, 2, "Имейл:", emailField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton saveBtn = new JButton("Запази");
        JButton cancelBtn = new JButton("Отказ");

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        setLayout(new BorderLayout());
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(420, 210));
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void onSave() {
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (fullName.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Полетата 'Име и фамилия' и 'Телефон' са задължителни.", "Валидация", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Client client = new Client(fullName, phone, email);
        if (existingClient != null) {
            client.setId(existingClient.getId());
        }
        this.savedClient = client;
        dispose();
    }

    public Client getSavedClient() {
        return savedClient;
    }
}
