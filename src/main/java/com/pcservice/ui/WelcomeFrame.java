package com.pcservice.ui;

import com.pcservice.repository.ClientRepository;
import com.pcservice.repository.RepairOrderRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URL;

public class WelcomeFrame extends JFrame {

    private static final Color PRIMARY_DARK = new Color(24, 54, 96);
    private static final Color ACCENT_BLUE = new Color(33, 118, 189);
    private static final Color BG_LIGHT = new Color(244, 247, 251);

    public WelcomeFrame() {
        setTitle("ByteFix — Компютърен сервиз");
        setSize(520, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        ImageIcon logoIcon = loadIcon("/images/logo.png", 96, 96);
        if (logoIcon != null) {
            setIconImage(logoIcon.getImage());
        }

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_LIGHT);

        // Горен цветен банер
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_DARK);
        headerPanel.setBorder(new EmptyBorder(24, 20, 24, 20));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        if (logoIcon != null) {
            JLabel logoLabel = new JLabel(logoIcon);
            logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            headerPanel.add(logoLabel);
            headerPanel.add(Box.createVerticalStrut(12));
        }

        JLabel titleLabel = new JLabel("ByteFix Service");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Информационна система за компютърен сервиз");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(200, 220, 240));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitleLabel);

        // Централна част със статистика от базата
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(BG_LIGHT);
        centerPanel.setBorder(new EmptyBorder(24, 32, 24, 32));
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        int activeOrders = new RepairOrderRepository().countActiveOrders();
        int totalClients = new ClientRepository().findAll().size();

        JLabel statsLabel = new JLabel(
                String.format("Активни ремонти: %d   |   Регистрирани клиенти: %d", activeOrders, totalClients)
        );
        statsLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statsLabel.setForeground(PRIMARY_DARK);
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton enterButton = new JButton("Вход в системата");
        enterButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        enterButton.setBackground(ACCENT_BLUE);
        enterButton.setForeground(Color.WHITE);
        enterButton.setFocusPainted(false);
        enterButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        enterButton.setPreferredSize(new Dimension(220, 42));
        enterButton.setMaximumSize(new Dimension(220, 42));
        enterButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        enterButton.addActionListener(e -> {
            dispose();
            new MainFrame().setVisible(true);
        });

        centerPanel.add(statsLabel);
        centerPanel.add(Box.createVerticalStrut(24));
        centerPanel.add(enterButton);

        root.add(headerPanel, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    public static ImageIcon loadIcon(String resourcePath, int width, int height) {
        URL url = WelcomeFrame.class.getResource(resourcePath);
        if (url == null) {
            return null;
        }
        Image scaled = new ImageIcon(url).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
