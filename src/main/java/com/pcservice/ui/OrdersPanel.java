package com.pcservice.ui;

import com.pcservice.model.OrderStatus;
import com.pcservice.model.RepairOrder;
import com.pcservice.repository.ClientRepository;
import com.pcservice.repository.RepairOrderRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class OrdersPanel extends JPanel {

    private static final String[] COLUMNS = {
        "ID", "Клиент", "Тип", "Модел", "Описание на проблема", "Статус", "Цена (лв.)", "Дата"
    };

    private final MainFrame mainFrame;
    private final RepairOrderRepository orderRepository;
    private final ClientRepository clientRepository;

    private final JTextField searchField;
    private final JComboBox<String> statusFilterCombo;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel summaryLabel;
    private final JPanel bottomLeftButtons;

    private List<RepairOrder> currentOrders = new ArrayList<>();

    public OrdersPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.orderRepository = new RepairOrderRepository();
        this.clientRepository = new ClientRepository();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 14, 12, 14));

        // Горна лента за търсене и филтър (SELECT WHERE)
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.add(new JLabel("Търсене:"));
        searchField = new JTextField(22);
        searchField.setToolTipText("Търси по клиент, устройство, модел или проблем");
        searchField.addActionListener(e -> loadOrders());
        filterPanel.add(searchField);

        filterPanel.add(new JLabel("Статус:"));
        statusFilterCombo = new JComboBox<>(new String[]{
            "Всички",
            OrderStatus.RECEIVED.getLabel(),
            OrderStatus.IN_PROGRESS.getLabel(),
            OrderStatus.READY.getLabel(),
            OrderStatus.DELIVERED.getLabel()
        });
        statusFilterCombo.addActionListener(e -> loadOrders());
        filterPanel.add(statusFilterCombo);

        JButton searchBtn = new JButton("Търси");
        searchBtn.addActionListener(e -> loadOrders());
        filterPanel.add(searchBtn);

        JButton clearBtn = new JButton("Изчисти");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilterCombo.setSelectedIndex(0);
            loadOrders();
        });
        filterPanel.add(clearBtn);

        // Таблица с поръчки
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

        configureColumnWidths();
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
        table.setComponentPopupMenu(buildContextMenu());

        // Долна лента с CRUD бутони и обобщение
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomLeftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        JButton addBtn = new JButton("+ Нова поръчка");
        JButton editBtn = new JButton("Редактирай");
        JButton deleteBtn = new JButton("Изтрий");
        JButton refreshBtn = new JButton("Опресни");

        addBtn.addActionListener(e -> onAddOrder());
        editBtn.addActionListener(e -> onEditOrder());
        deleteBtn.addActionListener(e -> onDeleteOrder());
        refreshBtn.addActionListener(e -> loadOrders());

        bottomLeftButtons.add(addBtn);
        bottomLeftButtons.add(editBtn);
        bottomLeftButtons.add(deleteBtn);
        bottomLeftButtons.add(refreshBtn);

        summaryLabel = new JLabel();
        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        summaryLabel.setForeground(new Color(24, 54, 96));

        bottomPanel.add(bottomLeftButtons, BorderLayout.WEST);
        bottomPanel.add(summaryLabel, BorderLayout.EAST);

        add(filterPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadOrders();
    }

    private void configureColumnWidths() {
        int[] widths = {40, 145, 95, 165, 290, 90, 85, 90};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private JPopupMenu buildContextMenu() {
        JPopupMenu popup = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("Редактирай поръчката");
        editItem.addActionListener(e -> onEditOrder());
        JMenuItem deleteItem = new JMenuItem("Изтрий поръчката");
        deleteItem.addActionListener(e -> onDeleteOrder());
        popup.add(editItem);
        popup.add(deleteItem);
        return popup;
    }

    public void loadOrders() {
        String keyword = searchField.getText();
        String status = (String) statusFilterCombo.getSelectedItem();

        if ((keyword == null || keyword.isBlank()) && "Всички".equals(status)) {
            currentOrders = orderRepository.findAll();
        } else {
            currentOrders = orderRepository.search(keyword, status);
        }

        tableModel.setRowCount(0);
        double totalSum = 0.0;

        for (RepairOrder order : currentOrders) {
            totalSum += order.getPrice();
            tableModel.addRow(new Object[]{
                order.getId(),
                order.getClientName(),
                order.getDeviceType(),
                order.getDeviceModel(),
                order.getProblemDescription(),
                order.getStatus().getLabel(),
                String.format("%.2f", order.getPrice()),
                order.getCreatedDate().toString()
            });
        }

        summaryLabel.setText(String.format("Показани: %d поръчки  |  Общо: %.2f лв.", currentOrders.size(), totalSum));
        mainFrame.setStatusText("Заредени са " + currentOrders.size() + " поръчки.");
    }

    private void onAddOrder() {
        OrderDialog dialog = new OrderDialog(mainFrame, null, clientRepository);
        dialog.setVisible(true);
        RepairOrder created = dialog.getSavedOrder();
        if (created != null) {
            orderRepository.insert(created);
            loadOrders();
            mainFrame.setStatusText("Добавена е нова поръчка за " + created.getDeviceModel() + ".");
        }
    }

    private void onEditOrder() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Изберете поръчка от таблицата за редакция.", "Информация", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        RepairOrder selectedOrder = currentOrders.get(table.convertRowIndexToModel(selectedRow));
        OrderDialog dialog = new OrderDialog(mainFrame, selectedOrder, clientRepository);
        dialog.setVisible(true);
        RepairOrder updated = dialog.getSavedOrder();
        if (updated != null) {
            orderRepository.update(updated);
            loadOrders();
            mainFrame.setStatusText("Поръчка #" + updated.getId() + " беше обновена.");
        }
    }

    private void onDeleteOrder() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Изберете поръчка от таблицата за изтриване.", "Информация", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        RepairOrder selectedOrder = currentOrders.get(table.convertRowIndexToModel(selectedRow));
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Сигурни ли сте, че искате да изтриете поръчка #" + selectedOrder.getId() + " (" + selectedOrder.getDeviceModel() + ")?",
                "Потвърждение",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            orderRepository.delete(selectedOrder.getId());
            loadOrders();
            mainFrame.setStatusText("Поръчка #" + selectedOrder.getId() + " беше изтрита.");
        }
    }

    public List<RepairOrder> getCurrentOrders() {
        return currentOrders;
    }

    public JPanel getBottomLeftButtons() {
        return bottomLeftButtons;
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(getFont().deriveFont(Font.BOLD));

            if (!isSelected && value != null) {
                switch (value.toString()) {
                    case "Приета" ->
                        c.setForeground(new Color(25, 103, 210));
                    case "В процес" ->
                        c.setForeground(new Color(204, 102, 0));
                    case "Готова" ->
                        c.setForeground(new Color(24, 128, 56));
                    case "Предадена" ->
                        c.setForeground(new Color(100, 110, 120));
                    default ->
                        c.setForeground(Color.BLACK);
                }
            }
            return c;
        }
    }
}
