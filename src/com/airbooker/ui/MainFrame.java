package com.airbooker.ui;

import com.airbooker.model.User;
import com.airbooker.util.UITheme;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private User currentUser;
    private JTabbedPane tabs;
    private FlightSearchPanel flightSearchPanel;
    private MyBookingsPanel myBookingsPanel;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("AirBooker Pro — " + user.getUsername());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 780);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_MAIN);
        root.add(buildTopBar(), BorderLayout.NORTH);

        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(UITheme.BG_MAIN);

        flightSearchPanel = new FlightSearchPanel(currentUser, this);
        myBookingsPanel   = new MyBookingsPanel(currentUser);

        tabs.addTab("🏠  Home",             new HomePage(currentUser, this));
        tabs.addTab("🔍  Search Flights",   flightSearchPanel);
        tabs.addTab("📋  My Bookings",      myBookingsPanel);

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.PRIMARY);
        bar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Left: logo
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        left.setOpaque(false);
        JLabel logo = new JLabel("✈  AirBooker Pro");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        left.add(logo);
        bar.add(left, BorderLayout.WEST);

        // Right: user info + logout
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        right.setOpaque(false);

        JLabel roleBadge = new JLabel(currentUser.getRole());
        roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleBadge.setForeground(UITheme.PRIMARY);
        roleBadge.setBackground(new Color(255, 220, 80));
        roleBadge.setOpaque(true);
        roleBadge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        JLabel userLbl = new JLabel("👤  " + currentUser.getUsername());
        userLbl.setFont(UITheme.FONT_NORMAL);
        userLbl.setForeground(new Color(200, 220, 255));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(UITheme.FONT_BOLD);
        logoutBtn.setBackground(UITheme.ACCENT);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setPreferredSize(new Dimension(90, 30));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        right.add(roleBadge);
        right.add(userLbl);
        right.add(logoutBtn);
        bar.add(right, BorderLayout.EAST);

        logoutBtn.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                dispose();
                new LandingFrame().setVisible(true);
            }
        });
        return bar;
    }

    /** Called from HomePage quick search */
    public void switchToSearch(String from, String to, String date) {
        tabs.setSelectedIndex(1); // Search tab
        flightSearchPanel.setSearchCriteria(from, to, date);
    }

    /** Called after successful booking — switches to bookings tab */
    public void switchToBookings() {
        tabs.setSelectedIndex(2);
        myBookingsPanel.refresh();
    }
}
