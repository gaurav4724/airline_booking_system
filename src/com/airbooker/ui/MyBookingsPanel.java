package com.airbooker.ui;

import com.airbooker.dao.BookingDAO;
import com.airbooker.model.Booking;
import com.airbooker.model.User;
import com.airbooker.util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class MyBookingsPanel extends JPanel {

    private User currentUser;
    private BookingDAO bookingDAO = new BookingDAO();

    private JTable table;
    private DefaultTableModel tableModel;
    private List<Booking> bookings;
    private JLabel totalLabel;

    public MyBookingsPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);
        buildUI();
        refresh();
    }

    private void buildUI() {
        // ── Top bar ──────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.BG_CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JLabel title = new JLabel("📋  My Bookings");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.PRIMARY);
        topBar.add(title, BorderLayout.WEST);

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightTop.setOpaque(false);
        totalLabel = new JLabel("");
        totalLabel.setFont(UITheme.FONT_BOLD);
        totalLabel.setForeground(UITheme.ACCENT_GREEN);

        JButton refreshBtn = UITheme.primaryButton("⟳  Refresh");
        rightTop.add(totalLabel);
        rightTop.add(refreshBtn);
        topBar.add(rightTop, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ── Table ────────────────────────────────────────────────────────────
        String[] cols = {
            "#", "Booking ID", "Flight", "Airline", "Route",
            "Departure", "Class", "Seats", "Seat Numbers",
            "Amount (₹)", "Passenger", "Payment", "Status", "Booked At",
            "Print", "Cancel"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return c == 14 || c == 15;
            }
        };
        table = new JTable(tableModel);
        UITheme.applyTableStyle(table);
        table.setRowHeight(38);

        // Status color renderer for all columns
        table.setDefaultRenderer(Object.class, new StatusCellRenderer());

        // Print button column
        table.getColumn("Print").setCellRenderer(new ActionBtnRenderer("🖨 Print", UITheme.PRIMARY));
        table.getColumn("Print").setCellEditor(
            new ActionBtnEditor(new JCheckBox(), "🖨 Print", UITheme.PRIMARY, row -> printTicket(row)));
        table.getColumn("Print").setPreferredWidth(90);
        table.getColumn("Print").setMaxWidth(100);

        // Cancel button column
        table.getColumn("Cancel").setCellRenderer(new CancelBtnRenderer());
        table.getColumn("Cancel").setCellEditor(
            new ActionBtnEditor(new JCheckBox(), "Cancel", UITheme.ACCENT, row -> cancelBooking(row)));
        table.getColumn("Cancel").setPreferredWidth(90);
        table.getColumn("Cancel").setMaxWidth(100);

        table.getColumn("#").setMaxWidth(36);
        table.getColumn("Booking ID").setMaxWidth(80);
        table.getColumn("Flight").setMaxWidth(80);
        table.getColumn("Seats").setMaxWidth(50);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);

        refreshBtn.addActionListener(e -> refresh());
    }

    public void refresh() {
        SwingWorker<List<Booking>, Void> w = new SwingWorker<>() {
            protected List<Booking> doInBackground() {
                return bookingDAO.getUserBookings(currentUser.getUserId());
            }
            protected void done() {
                try {
                    bookings = get();
                    tableModel.setRowCount(0);
                    double total = 0;
                    int idx = 1;
                    for (Booking b : bookings) {
                        tableModel.addRow(new Object[]{
                            idx++,
                            "#" + b.getBookingId(),
                            b.getFlightName(),
                            b.getAirline() != null ? b.getAirline() : "",
                            b.getSource() + " → " + b.getDestination(),
                            b.getDepartureTime(),
                            b.getSeatClass(),
                            b.getSeatsBooked(),
                            b.getSeatNumbers() != null ? b.getSeatNumbers() : "",
                            String.format("%.0f", b.getTotalPrice()),
                            b.getPassengerName() != null ? b.getPassengerName() : "",
                            b.getPaymentMethod() != null ? b.getPaymentMethod() : "",
                            b.getStatus(),
                            b.getBookingTime(),
                            "Print",
                            "Cancel"
                        });
                        if ("CONFIRMED".equals(b.getStatus())) total += b.getTotalPrice();
                    }
                    totalLabel.setText("Total Spent: ₹" + String.format("%,.0f", total)
                        + "  |  " + bookings.size() + " booking" + (bookings.size() != 1 ? "s" : ""));
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void printTicket(int row) {
        if (bookings == null || row < 0 || row >= bookings.size()) return;
        Booking b = bookings.get(row);
        new TicketPrinterDialog(SwingUtilities.getWindowAncestor(this), b).setVisible(true);
    }

    private void cancelBooking(int row) {
        if (bookings == null || row < 0 || row >= bookings.size()) return;
        Booking b = bookings.get(row);
        if (!"CONFIRMED".equals(b.getStatus())) {
            JOptionPane.showMessageDialog(this,
                "This booking is already cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this,
            "<html><b>Cancel Booking #" + b.getBookingId() + "?</b><br><br>"
            + "Flight: " + b.getFlightName() + "<br>"
            + "Route: " + b.getSource() + " → " + b.getDestination() + "<br>"
            + "Seats: " + b.getSeatNumbers() + "<br>"
            + "Amount: ₹" + String.format("%.0f", b.getTotalPrice()) + "<br><br>"
            + "<font color='red'>This action cannot be undone.</font></html>",
            "Cancel Booking", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf != JOptionPane.YES_OPTION) return;

        SwingWorker<Boolean, Void> w = new SwingWorker<>() {
            protected Boolean doInBackground() {
                return bookingDAO.cancelBooking(b.getBookingId(), currentUser.getUserId());
            }
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(MyBookingsPanel.this,
                            "Booking #" + b.getBookingId() + " cancelled successfully.",
                            "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                        refresh();
                    } else {
                        JOptionPane.showMessageDialog(MyBookingsPanel.this,
                            "Could not cancel booking.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    // ── Renderers ────────────────────────────────────────────────────────────

    static class StatusCellRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(
                JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
            if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.ROW_ALT);
            String v = val == null ? "" : val.toString();
            if (col == 12) { // Status column
                if ("CONFIRMED".equals(v)) {
                    setForeground(UITheme.ACCENT_GREEN); setFont(UITheme.FONT_BOLD);
                } else {
                    setForeground(UITheme.ACCENT); setFont(UITheme.FONT_BOLD);
                }
            } else {
                setForeground(UITheme.TEXT_DARK); setFont(UITheme.FONT_NORMAL);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return c;
        }
    }

    static class ActionBtnRenderer extends JButton implements TableCellRenderer {
        private String label; private Color bg;
        public ActionBtnRenderer(String label, Color bg) {
            this.label = label; this.bg = bg;
            setOpaque(true); setFocusPainted(false); setBorderPainted(false);
        }
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            setText(label); setBackground(bg); setForeground(Color.WHITE);
            setFont(UITheme.FONT_BOLD); return this;
        }
    }

    static class CancelBtnRenderer extends JButton implements TableCellRenderer {
        public CancelBtnRenderer() { setOpaque(true); setFocusPainted(false); setBorderPainted(false); }
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            Object status = t.getValueAt(row, 12);
            if ("CONFIRMED".equals(status)) {
                setText("Cancel"); setBackground(UITheme.ACCENT); setForeground(Color.WHITE);
            } else {
                setText("—"); setBackground(UITheme.ROW_ALT); setForeground(UITheme.TEXT_MUTED);
            }
            setFont(UITheme.FONT_BOLD); return this;
        }
    }

    static class ActionBtnEditor extends DefaultCellEditor {
        private JButton btn; private boolean clicked; private int currentRow;
        private java.util.function.IntConsumer action;

        public ActionBtnEditor(JCheckBox cb, String label, Color bg,
                               java.util.function.IntConsumer action) {
            super(cb); this.action = action;
            btn = new JButton(label);
            btn.setBackground(bg); btn.setForeground(Color.WHITE);
            btn.setFont(UITheme.FONT_BOLD);
            btn.setBorderPainted(false); btn.setFocusPainted(false);
            btn.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(
                JTable t, Object v, boolean sel, int row, int col) {
            currentRow = row; clicked = true;
            // For cancel: disable if already cancelled
            if (col == 15) {
                Object status = t.getValueAt(row, 12);
                btn.setEnabled("CONFIRMED".equals(status));
            }
            return btn;
        }

        public Object getCellEditorValue() {
            if (clicked && btn.isEnabled()) action.accept(currentRow);
            clicked = false; return btn.getText();
        }
    }
}
