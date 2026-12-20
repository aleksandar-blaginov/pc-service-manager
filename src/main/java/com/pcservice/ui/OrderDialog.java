package com.pcservice.ui;

import com.pcservice.model.Client;
import com.pcservice.model.OrderStatus;
import com.pcservice.model.RepairOrder;
import com.pcservice.repository.ClientRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class OrderDialog extends JDialog {

    private static final String[] DEVICE_TYPES = {
        "Лаптоп", "Настолен ПК", "Монитор", "Компонент", "Друго"
    };

    private final JComboBox<Client> clientCombo;
    private final JComboBox<String> deviceTypeCombo;
    private final JTextField modelField;
    private final JTextArea problemArea;
    private final JComboBox<OrderStatus> statusCombo;
    private final JTextField priceField;
    private final JTextField dateField;

    private final RepairOrder existingOrder;
    private RepairOrder savedOrder;

    public OrderDialog(Frame owner, RepairOrder existingOrder, ClientRepository clientRepository) {
        super(owner, existingOrder == null ? "Нова поръчка за ремонт" : "Редакция на поръчка #" + existingOrder.getId(), true);
        this.existingOrder = existingOrder;

        List<Client> clients = clientRepository.findAll();
        clientCombo = new JComboBox<>(clients.toArray(new Client[0]));
        deviceTypeCombo = new JComboBox<>(DEVICE_TYPES);
        modelField = new JTextField(24);
        problemArea = new JTextArea(4, 24);
        problemArea.setLineWrap(true);
        problemArea.setWrapStyleWord(true);
        statusCombo = new JComboBox<>(OrderStatus.values());
        priceField = new JTextField(12);
        dateField = new JTextField(12);

        if (existingOrder != null) {
            selectClientById(existingOrder.getClientId());
            deviceTypeCombo.setSelectedItem(existingOrder.getDeviceType());
            modelField.setText(existingOrder.getDeviceModel());
            problemArea.setText(existingOrder.getProblemDescription());
            statusCombo.setSelectedItem(existingOrder.getStatus());
            priceField.setText(String.format("%.2f", existingOrder.getPrice()).replace(',', '.'));
            dateField.setText(existingOrder.getCreatedDate().toString());
        } else {
            statusCombo.setSelectedItem(OrderStatus.RECEIVED);
            priceField.setText("0.00");
            dateField.setText(LocalDate.now().toString());
        }

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(16, 18, 12, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(formPanel, gbc, 0, "Клиент:", clientCombo);
        addRow(formPanel, gbc, 1, "Тип устройство:", deviceTypeCombo);
        addRow(formPanel, gbc, 2, "Модел:", modelField);
        addRow(formPanel, gbc, 3, "Описание на проблема:", new JScrollPane(problemArea));
        addRow(formPanel, gbc, 4, "Статус:", statusCombo);
        addRow(formPanel, gbc, 5, "Цена (лв.):", priceField);
        addRow(formPanel, gbc, 6, "Дата (YYYY-MM-DD):", dateField);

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
        setMinimumSize(new Dimension(470, 390));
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

    private void selectClientById(int clientId) {
        for (int i = 0; i < clientCombo.getItemCount(); i++) {
            if (clientCombo.getItemAt(i).getId() == clientId) {
                clientCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void onSave() {
        Client selectedClient = (Client) clientCombo.getSelectedItem();
        if (selectedClient == null) {
            JOptionPane.showMessageDialog(this, "Няма избран клиент. Първо добавете клиент.", "Валидация", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String model = modelField.getText().trim();
        String problem = problemArea.getText().trim();
        if (model.isEmpty() || problem.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Полетата 'Модел' и 'Описание на проблема' са задължителни.", "Валидация", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            if (price < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Въведете валидна неотрицателна цена (напр. 85.50).", "Валидация", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Въведете дата във формат YYYY-MM-DD (напр. 2026-12-20).", "Валидация", JOptionPane.WARNING_MESSAGE);
            return;
        }

        RepairOrder order = new RepairOrder(
                selectedClient.getId(),
                (String) deviceTypeCombo.getSelectedItem(),
                model,
                problem,
                (OrderStatus) statusCombo.getSelectedItem(),
                price,
                date
        );
        if (existingOrder != null) {
            order.setId(existingOrder.getId());
        }
        this.savedOrder = order;
        dispose();
    }

    public RepairOrder getSavedOrder() {
        return savedOrder;
    }
}
