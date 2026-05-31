package com.sms;

import com.formdev.flatlaf.FlatLightLaf;
import com.sms.dao.DatabaseConnection;
import com.sms.view.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.util.logging.*;

/**
 * Application entry point.
 * Initialises FlatLaf L&F, validates DB connectivity, then launches the login screen.
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {

        // ── 1. Apply modern FlatLaf look-and-feel ─────────────────────────────
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc",          8);
            UIManager.put("Component.arc",        6);
            UIManager.put("TextComponent.arc",    6);
            UIManager.put("ScrollBar.thumbArc",   999);
            UIManager.put("ScrollBar.width",      10);
            UIManager.put("defaultFont",          new Font("Segoe UI", Font.PLAIN, 13));
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "FlatLaf L&F failed — using system default.", e);
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
        }

        // ── 2. Check database connectivity ────────────────────────────────────
        if (!DatabaseConnection.testConnection()) {
            int choice = JOptionPane.showOptionDialog(
                null,
                "<html><b>Cannot connect to MySQL database.</b><br><br>" +
                "Please ensure:<br>" +
                "• MySQL is running on localhost:3306<br>" +
                "• Database 'student_management_system' exists<br>" +
                "• Root password matches DatabaseConnection.java<br><br>" +
                "<i>Run database/schema.sql to create the database.</i></html>",
                "Database Connection Error",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.ERROR_MESSAGE,
                null,
                new String[]{"Open Anyway (Demo Mode)", "Exit"},
                "Exit"
            );
            if (choice != 0) {
                System.exit(0);
            }
        }

        // ── 3. Launch login frame on EDT ─────────────────────────────────────
        SwingUtilities.invokeLater(() -> {
            try {
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to launch application.", e);
                JOptionPane.showMessageDialog(null,
                    "Failed to start application:\n" + e.getMessage(),
                    "Startup Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
