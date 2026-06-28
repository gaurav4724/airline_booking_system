package com.airbooker;

import com.airbooker.ui.LandingFrame;
import com.airbooker.util.DBConnection;
import com.airbooker.util.UITheme;

import javax.swing.*;
import java.awt.*;

public class Main {

    public static void main(String[] args) {

        UITheme.setLookAndFeel();

        // Global Swing defaults
        UIManager.put("OptionPane.messageFont", UITheme.FONT_NORMAL);
        UIManager.put("OptionPane.buttonFont",  UITheme.FONT_BOLD);
        UIManager.put("Label.font",             UITheme.FONT_NORMAL);
        UIManager.put("TextField.font",         UITheme.FONT_NORMAL);
        UIManager.put("ComboBox.font",          UITheme.FONT_NORMAL);
        UIManager.put("Table.font",             UITheme.FONT_NORMAL);
        UIManager.put("TableHeader.font",       UITheme.FONT_BOLD);
        UIManager.put("TabbedPane.font",        UITheme.FONT_BOLD);
        UIManager.put("Button.font",            UITheme.FONT_BOLD);

        SwingUtilities.invokeLater(() -> {

            // Test DB connection
            String dbError = DBConnection.testConnection();
            if (dbError != null) {
                String html = "<html><b style='color:red'>⚠ Database Connection Failed!</b><br><br>"
                    + dbError.replace("\n", "<br>")
                    + "<br><br>Do you want to continue anyway?<br>"
                    + "<small>(App will open but DB features won't work)</small></html>";
                JLabel msg = new JLabel(html);
                msg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                JPanel panel = new JPanel(new BorderLayout());
                panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                panel.add(msg, BorderLayout.CENTER);

                int choice = JOptionPane.showConfirmDialog(null, panel,
                    "Database Error", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (choice != JOptionPane.YES_OPTION) System.exit(0);
            }

            // Launch landing page (public homepage — before login)
            new LandingFrame().setVisible(true);
        });
    }
}
