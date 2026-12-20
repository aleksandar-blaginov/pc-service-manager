package com.pcservice.ui;

import com.pcservice.model.RepairOrder;
import com.pcservice.util.CsvExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private static final Color PRIMARY_DARK = new Color(24, 54, 96);

    private final JLabel statusLabel;
    private final JProgressBar progressBar;
    private final JTabbedPane tabbedPane;
    private final OrdersPanel ordersPanel;
    private final ClientsPanel clientsPanel;

    public MainFrame() {
        setTitle("ByteFix — Управление на компютърен сервиз");
        setSize(1080, 680);
        setMinimumSize(new Dimension(900, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon appIcon = WelcomeFrame.loadIcon("/images/logo.png", 32, 32);
        if (appIcon != null) {
            setIconImage(appIcon.getImage());
        }

        // Създаваме statusLabel и progressBar ПЪРВИ, защото панелите ги ползват при зареждане
        statusLabel = new JLabel("Готово");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(200, 18));
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);

        setJMenuBar(buildMenuBar());

        JPanel root = new JPanel(new BorderLayout());

        // Горна лента с лого и заглавие
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(PRIMARY_DARK);
        topBar.setBorder(new EmptyBorder(10, 16, 10, 16));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setOpaque(false);
        if (appIcon != null) {
            brandPanel.add(new JLabel(appIcon));
        }
        JLabel brandTitle = new JLabel("ByteFix Service — Контролен панел");
        brandTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        brandTitle.setForeground(Color.WHITE);
        brandPanel.add(brandTitle);

        JButton backButton = new JButton("Начален екран");
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            dispose();
            new WelcomeFrame().setVisible(true);
        });

        topBar.add(brandPanel, BorderLayout.WEST);
        topBar.add(backButton, BorderLayout.EAST);

        // Табове с реалните панели
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));

        ImageIcon ordersIcon = WelcomeFrame.loadIcon("/images/orders.png", 18, 18);
        ImageIcon clientsIcon = WelcomeFrame.loadIcon("/images/clients.png", 18, 18);

        ordersPanel = new OrdersPanel(this);
        clientsPanel = new ClientsPanel(this);

        // Добавяме бутона за CSV експорт в панела с поръчки
        JButton exportBtn = new JButton("Експорт CSV");
        exportBtn.addActionListener(e -> startCsvExport());
        ordersPanel.getBottomLeftButtons().add(exportBtn);

        tabbedPane.addTab("Поръчки за ремонт", ordersIcon, ordersPanel);
        tabbedPane.addTab("Клиенти", clientsIcon, clientsPanel);

        // Долна статус лента
        JPanel statusBar = new JPanel(new BorderLayout(12, 0));
        statusBar.setBorder(new EmptyBorder(6, 14, 6, 14));
        statusBar.setBackground(new Color(235, 240, 246));
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(progressBar, BorderLayout.EAST);

        root.add(topBar, BorderLayout.NORTH);
        root.add(tabbedPane, BorderLayout.CENTER);
        root.add(statusBar, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");

        JMenuItem exportItem = new JMenuItem("Експорт на поръчки (CSV)...");
        exportItem.addActionListener(e -> startCsvExport());

        JMenuItem homeItem = new JMenuItem("Начален екран");
        homeItem.addActionListener(e -> {
            dispose();
            new WelcomeFrame().setVisible(true);
        });

        JMenuItem exitItem = new JMenuItem("Изход");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(exportItem);
        fileMenu.add(homeItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Помощ");
        JMenuItem aboutItem = new JMenuItem("За програмата");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "ByteFix Service v1.0\nНастолно приложение за управление на компютърен сервиз.\nТехнологии: Java, Swing, Maven, SQLite.",
                "За програмата",
                JOptionPane.INFORMATION_MESSAGE,
                WelcomeFrame.loadIcon("/images/logo.png", 48, 48)
        ));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private void startCsvExport() {
        List<RepairOrder> ordersToExport = new ArrayList<>(ordersPanel.getCurrentOrders());
        if (ordersToExport.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Няма поръчки за експорт.", "CSV експорт", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Запазване на поръчки като CSV");
        chooser.setSelectedFile(new File("repair_orders.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV файлове (*.csv)", "csv"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            progressBar.setValue(0);
            progressBar.setVisible(true);
            setStatusText("Експортиране на поръчки в CSV...");
            new CsvExporter(this, ordersToExport, file).execute();
        }
    }

    public void refreshOrders() {
        ordersPanel.loadOrders();
    }

    public void setStatusText(String text) {
        statusLabel.setText(text);
    }

    public JProgressBar getProgressBar() {
        return progressBar;
    }
} 
