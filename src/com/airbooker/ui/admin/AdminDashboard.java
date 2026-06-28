package com.airbooker.ui.admin;

import com.airbooker.dao.BookingDAO;
import com.airbooker.dao.FlightDAO;
import com.airbooker.dao.UserDAO;
import com.airbooker.model.Booking;
import com.airbooker.model.Flight;
import com.airbooker.model.User;
import com.airbooker.util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {

    private User adminUser;
    private BookingDAO bookingDAO = new BookingDAO();
    private FlightDAO  flightDAO  = new FlightDAO();
    private UserDAO    userDAO    = new UserDAO();

    private JTabbedPane tabs;

    // Dashboard stats labels
    private JLabel statBookingsToday, statRevToday, statTotalRev, statTotalUsers;

    // Bookings table
    private JTable bookingsTable;
    private DefaultTableModel bookingsModel;
    private List<Booking> allBookings;

    // Flights table
    private JTable flightsTable;
    private DefaultTableModel flightsModel;
    private List<Flight> allFlights;

    public AdminDashboard(User admin) {
        this.adminUser = admin;
        setTitle("AirBooker Pro — Admin Panel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_MAIN);
        root.add(buildTopBar(), BorderLayout.NORTH);

        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("📊  Dashboard",      buildDashboardPanel());
        tabs.addTab("📋  All Bookings",   buildBookingsPanel());
        tabs.addTab("✈  Manage Flights",  buildFlightsPanel());
        tabs.addTab("➕  Add Flight",     buildAddFlightPanel());

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        // Load data
        refreshStats();
        refreshBookings();
        refreshFlights();
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(17, 34, 64));
        bar.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        JLabel logo = new JLabel("✈ AirBooker Pro — Admin");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        bar.add(logo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel adminLbl = new JLabel("🔑 Admin: " + adminUser.getUsername());
        adminLbl.setFont(UITheme.FONT_NORMAL);
        adminLbl.setForeground(new Color(200, 220, 255));
        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(90, 32));
        right.add(adminLbl);
        right.add(logoutBtn);
        bar.add(right, BorderLayout.EAST);

        logoutBtn.addActionListener(e -> {
            dispose();
            new com.airbooker.ui.LandingFrame().setVisible(true);
        });
        return bar;
    }

    // ======================== DASHBOARD ========================

    private JPanel buildDashboardPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_MAIN);
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UITheme.PRIMARY);
        p.add(title, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        statBookingsToday = new JLabel("...");
        statRevToday      = new JLabel("...");
        statTotalRev      = new JLabel("...");
        statTotalUsers    = new JLabel("...");

        stats.add(statCard("📅 Bookings Today", statBookingsToday, new Color(13, 110, 253)));
        stats.add(statCard("💰 Revenue Today",  statRevToday,      UITheme.ACCENT_GREEN));
        stats.add(statCard("💵 Total Revenue",  statTotalRev,      UITheme.BUSINESS_CLR));
        stats.add(statCard("👥 Total Users",    statTotalUsers,    UITheme.ACCENT));

        p.add(stats, BorderLayout.CENTER);

        JButton refreshBtn = UITheme.primaryButton("⟳ Refresh Stats");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        bottom.add(refreshBtn);
        p.add(bottom, BorderLayout.SOUTH);
        refreshBtn.addActionListener(e -> refreshStats());

        return p;
    }

    private JPanel statCard(String title, JLabel valueLbl, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel strip = new JLabel();
        strip.setOpaque(true);
        strip.setBackground(color);
        strip.setPreferredSize(new Dimension(6, 0));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_BOLD);
        titleLbl.setForeground(UITheme.TEXT_MUTED);
        titleLbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        top.add(strip, BorderLayout.WEST);
        top.add(titleLbl, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLbl.setForeground(color);
        valueLbl.setBorder(BorderFactory.createEmptyBorder(14, 6, 0, 0));
        card.add(valueLbl, BorderLayout.CENTER);
        return card;
    }

    private void refreshStats() {
        SwingWorker<int[], Void> worker = new SwingWorker<>() {
            double revToday, revTotal;
            int bookToday, users;
            protected int[] doInBackground() {
                bookToday = bookingDAO.getTotalBookingsToday();
                revToday  = bookingDAO.getTodayRevenue();
                revTotal  = bookingDAO.getTotalRevenue();
                users     = userDAO.getTotalUsers();
                return null;
            }
            protected void done() {
                statBookingsToday.setText(String.valueOf(bookToday));
                statRevToday.setText("₹" + String.format("%,.0f", revToday));
                statTotalRev.setText("₹" + String.format("%,.0f", revTotal));
                statTotalUsers.setText(String.valueOf(users));
            }
        };
        worker.execute();
    }

    // ======================== ALL BOOKINGS ========================

    private JPanel buildBookingsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_MAIN);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.BG_CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        JLabel lbl = new JLabel("All Bookings");
        lbl.setFont(UITheme.FONT_TITLE);
        lbl.setForeground(UITheme.PRIMARY);
        topBar.add(lbl, BorderLayout.WEST);
        JButton ref = UITheme.primaryButton("⟳ Refresh");
        topBar.add(ref, BorderLayout.EAST);
        p.add(topBar, BorderLayout.NORTH);

        String[] cols = {"#","Booking ID","User ID","Flight","Airline","Route","Departure","Class","Seats","Seat Nos","Amount","Passenger","Payment","Status","Time"};
        bookingsModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        bookingsTable = new JTable(bookingsModel);
        UITheme.applyTableStyle(bookingsTable);
        bookingsTable.setRowHeight(34);
        bookingsTable.setDefaultRenderer(Object.class, new StatusColorRenderer());

        JScrollPane scroll = new JScrollPane(bookingsTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        p.add(scroll, BorderLayout.CENTER);
        ref.addActionListener(e -> refreshBookings());
        return p;
    }

    private void refreshBookings() {
        SwingWorker<List<Booking>, Void> w = new SwingWorker<>() {
            protected List<Booking> doInBackground() { return bookingDAO.getAllBookings(); }
            protected void done() {
                try {
                    allBookings = get();
                    bookingsModel.setRowCount(0);
                    int i = 1;
                    for (Booking b : allBookings) {
                        bookingsModel.addRow(new Object[]{
                            i++, "#"+b.getBookingId(), b.getUserId(), b.getFlightName(),
                            b.getAirline()!=null?b.getAirline():"",
                            b.getSource()+" → "+b.getDestination(),
                            b.getDepartureTime(), b.getSeatClass(), b.getSeatsBooked(),
                            b.getSeatNumbers()!=null?b.getSeatNumbers():"",
                            "₹"+String.format("%.0f",b.getTotalPrice()),
                            b.getPassengerName()!=null?b.getPassengerName():"",
                            b.getPaymentMethod()!=null?b.getPaymentMethod():"",
                            b.getStatus(), b.getBookingTime()
                        });
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    // ======================== FLIGHTS ========================

    private JPanel buildFlightsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UITheme.BG_MAIN);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.BG_CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        JLabel lbl = new JLabel("All Flights");
        lbl.setFont(UITheme.FONT_TITLE);
        lbl.setForeground(UITheme.PRIMARY);
        topBar.add(lbl, BorderLayout.WEST);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton ref = UITheme.primaryButton("⟳ Refresh");
        JButton del = UITheme.dangerButton("🗑 Delete Selected");
        btns.add(del);
        btns.add(ref);
        topBar.add(btns, BorderLayout.EAST);
        p.add(topBar, BorderLayout.NORTH);

        String[] cols = {"#","ID","Flight","Airline","From","To","Departure","Arrival","Eco Price","Biz Price","Eco Seats","Biz Seats"};
        flightsModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        flightsTable = new JTable(flightsModel);
        UITheme.applyTableStyle(flightsTable);
        flightsTable.setRowHeight(34);
        flightsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        flightsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.ROW_ALT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(flightsTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        p.add(scroll, BorderLayout.CENTER);

        ref.addActionListener(e -> refreshFlights());
        del.addActionListener(e -> deleteSelectedFlight());
        return p;
    }

    private void refreshFlights() {
        SwingWorker<List<Flight>, Void> w = new SwingWorker<>() {
            protected List<Flight> doInBackground() { return flightDAO.getAllFlights(); }
            protected void done() {
                try {
                    allFlights = get();
                    flightsModel.setRowCount(0);
                    int i = 1;
                    for (Flight f : allFlights) {
                        flightsModel.addRow(new Object[]{
                            i++, f.getFlightId(), f.getFlightName(), f.getAirline(),
                            f.getSource(), f.getDestination(),
                            f.getDepartureTime(), f.getArrivalTime(),
                            "₹"+String.format("%.0f",f.getEconomyPrice()),
                            "₹"+String.format("%.0f",f.getBusinessPrice()),
                            f.getEconomySeats(), f.getBusinessSeats()
                        });
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void deleteSelectedFlight() {
        int row = flightsTable.getSelectedRow();
        if (row < 0 || allFlights == null || row >= allFlights.size()) {
            JOptionPane.showMessageDialog(this, "Please select a flight to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Flight f = allFlights.get(row);
        int conf = JOptionPane.showConfirmDialog(this,
            "Delete flight " + f.getFlightName() + " (" + f.getSource() + " → " + f.getDestination() + ")?\nThis will also delete all associated bookings!",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf != JOptionPane.YES_OPTION) return;

        SwingWorker<Boolean, Void> w = new SwingWorker<>() {
            protected Boolean doInBackground() { return flightDAO.deleteFlight(f.getFlightId()); }
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "Flight deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        refreshFlights();
                        refreshBookings();
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    // ======================== ADD FLIGHT ========================

    private JPanel buildAddFlightPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.BG_MAIN);
        outer.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = UITheme.card();
        card.setLayout(new GridBagLayout());

        JLabel title = new JLabel("Add New Flight");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.PRIMARY);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridwidth = 4;
        gc.gridx = 0; gc.gridy = 0;
        card.add(title, gc);
        gc.gridwidth = 1;

        JTextField fName = UITheme.styledField(14), airline = UITheme.styledField(14);
        JTextField src   = UITheme.styledField(14), dest    = UITheme.styledField(14);
        JTextField depT  = UITheme.styledField(14), arrT    = UITheme.styledField(14);
        JTextField ecoP  = UITheme.styledField(14), bizP    = UITheme.styledField(14);
        JTextField ecoS  = UITheme.styledField(14), bizS    = UITheme.styledField(14);
        ecoS.setText("90");
        bizS.setText("20");

        Object[][] rows = {
            {"Flight Name *", fName,    "Airline *",  airline},
            {"Source *",      src,      "Destination *", dest},
            {"Departure (YYYY-MM-DD HH:MM:SS) *", depT, "Arrival (YYYY-MM-DD HH:MM:SS)", arrT},
            {"Economy Price (₹) *", ecoP, "Business Price (₹) *", bizP},
            {"Economy Seats", ecoS,    "Business Seats", bizS}
        };

        for (int r = 0; r < rows.length; r++) {
            Object[] row = rows[r];
            gc.gridy = r + 1;
            gc.gridx = 0; gc.weightx = 0;
            card.add(UITheme.styledLabel((String) row[0]), gc);
            gc.gridx = 1; gc.weightx = 0.5;
            card.add((JComponent) row[1], gc);
            gc.gridx = 2; gc.weightx = 0;
            card.add(UITheme.styledLabel((String) row[2]), gc);
            gc.gridx = 3; gc.weightx = 0.5;
            card.add((JComponent) row[3], gc);
        }

        gc.gridy = rows.length + 1; gc.gridx = 0; gc.gridwidth = 4; gc.weightx = 1;
        gc.insets = new Insets(18, 8, 6, 8);
        JButton addBtn = UITheme.successButton("✚ Add Flight");
        addBtn.setPreferredSize(new Dimension(160, 40));
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setOpaque(false);
        btnPanel.add(addBtn);
        card.add(btnPanel, gc);

        outer.add(card, BorderLayout.NORTH);

        addBtn.addActionListener(e -> {
            try {
                Flight f = new Flight();
                f.setFlightName(fName.getText().trim());
                f.setAirline(airline.getText().trim());
                f.setSource(src.getText().trim());
                f.setDestination(dest.getText().trim());
                f.setDepartureTime(depT.getText().trim());
                f.setArrivalTime(arrT.getText().trim());
                f.setEconomyPrice(Double.parseDouble(ecoP.getText().trim()));
                f.setBusinessPrice(Double.parseDouble(bizP.getText().trim()));
                f.setEconomySeats(Integer.parseInt(ecoS.getText().trim()));
                f.setBusinessSeats(Integer.parseInt(bizS.getText().trim()));

                if (f.getFlightName().isEmpty() || f.getSource().isEmpty() || f.getDestination().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all required fields (*)", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                SwingWorker<Boolean, Void> w = new SwingWorker<>() {
                    protected Boolean doInBackground() { return flightDAO.addFlight(f); }
                    protected void done() {
                        try {
                            if (get()) {
                                JOptionPane.showMessageDialog(AdminDashboard.this, "Flight added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                                fName.setText(""); airline.setText(""); src.setText(""); dest.setText("");
                                depT.setText(""); arrT.setText(""); ecoP.setText(""); bizP.setText("");
                                ecoS.setText("90"); bizS.setText("20");
                                refreshFlights();
                                tabs.setSelectedIndex(2);
                            }
                        } catch (Exception ex) { ex.printStackTrace(); }
                    }
                };
                w.execute();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for price and seats.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return outer;
    }

    // ======================== Renderer ========================

    static class StatusColorRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
            if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.ROW_ALT);
            String v = val == null ? "" : val.toString();
            if ("CONFIRMED".equals(v)) {
                setForeground(UITheme.ACCENT_GREEN);
                setFont(UITheme.FONT_BOLD);
            } else if ("CANCELLED".equals(v)) {
                setForeground(UITheme.ACCENT);
                setFont(UITheme.FONT_BOLD);
            } else {
                setForeground(UITheme.TEXT_DARK);
                setFont(UITheme.FONT_NORMAL);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return c;
        }
    }
}
