package com.pcservice;

import com.pcservice.db.DatabaseConnection;
import com.pcservice.ui.WelcomeFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        DatabaseConnection.initializeDatabase();

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Използва системния Look & Feel, ако Nimbus не е наличен
        }

        SwingUtilities.invokeLater(() -> new WelcomeFrame().setVisible(true));
    }
}
