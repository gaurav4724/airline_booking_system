package com.airbooker.ui;

import com.airbooker.dao.BookingDAO;
import com.airbooker.dao.SeatDAO;
import com.airbooker.model.Booking;
import com.airbooker.model.Flight;
import com.airbooker.model.Seat;
import com.airbooker.model.User;
import com.airbooker.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class SeatSelectionDialog extends JDialog {

    private User currentUser;
    private Flight flight;
    private Runnable onSuccess;

    private JToggleButton[] seatButtons;
    private List<Seat> allSeats;
    private Set<String> selectedSeats = new LinkedHashSet<>();

    private JComboBox<String> classCombo;
    private JTextField passengerNameField, passengerAgeField;
    private JComboBox<String> paymentCombo;
    private JLabel totalLabel, selectedLabel;
    private JPanel seatMapPanel;

    private SeatDAO seatDAO       = new SeatDAO();
    private BookingDAO bookingDAO = new BookingDAO();

    public SeatSelectionDialog(Window parent, User user, Flight flight, Runnable onSuccess) {
        super(parent, "Book Flight — " + flight.getFlightName(), ModalityType.APPLICATION_MODAL);
        this.currentUser = user;
        this.flight      = flight;
        this.onSuccess   = onSuccess;
        setSize(900, 660);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_MAIN);

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(UITheme.PRIMARY);
        hdr.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel title = new JLabel("✈  " + flight.getFlightName()
            + "  —  " + flight.getSource() + "  →  " + flight.getDestination());
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(Color.WHITE);
        JLabel info = new JLabel(
            (flight.getAirline() != null ? flight.getAirline() : "")
            + "   |   " + flight.getDepartureTime()
            + "  →  " + (flight.getArrivalTime() != null ? flight.getArrivalTime() : ""));
        info.setFont(UITheme.FONT_SMALL);
        info.setForeground(new Color(180, 200, 230));
        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(info);
        hdr.add(left, BorderLayout.WEST);

        JPanel priceInfo = new JPanel(new GridLayout(2, 1, 0, 2));
        priceInfo.setOpaque(false);
        JLabel ep = new JLabel("Economy: ₹" + String.format("%.0f", flight.getEconomyPrice()));
        ep.setFont(UITheme.FONT_SMALL); ep.setForeground(new Color(200, 230, 200));
        JLabel bp = new JLabel("Business: ₹" + String.format("%.0f", flight.getBusinessPrice()));
        bp.setFont(UITheme.FONT_SMALL); bp.setForeground(new Color(220, 200, 255));
        priceInfo.add(ep); priceInfo.add(bp);
        hdr.add(priceInfo, BorderLayout.EAST);
        root.add(hdr, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(500);
        split.setDividerSize(4);
        split.setBorder(null);
        split.setLeftComponent(buildSeatMapPanel());
        split.setRightComponent(buildFormPanel());
        root.add(split, BorderLayout.CENTER);

        setContentPane(root);
        loadSeats("Economy");
    }

    private JPanel buildSeatMapPanel() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_MAIN);
        wrap.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 8));

        // Class selector
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.add(UITheme.styledLabel("Select Class:"));
        classCombo = new JComboBox<>(new String[]{"Economy", "Business"});
        classCombo.setFont(UITheme.FONT_NORMAL);
        classCombo.setPreferredSize(new Dimension(130, 32));
        top.add(classCombo);

        // Seat count labels
        JPanel seatInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        seatInfo.setOpaque(false);
        JLabel ecoInfo = new JLabel("Economy: " + flight.getEconomySeats() + " seats left");
        ecoInfo.setFont(UITheme.FONT_SMALL); ecoInfo.setForeground(UITheme.ACCENT_GREEN);
        JLabel bizInfo = new JLabel("Business: " + flight.getBusinessSeats() + " seats left");
        bizInfo.setFont(UITheme.FONT_SMALL); bizInfo.setForeground(UITheme.BUSINESS_CLR);
        seatInfo.add(ecoInfo); seatInfo.add(bizInfo);

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        legend.setOpaque(false);
        legend.add(legendItem(new Color(200, 220, 255), "Available"));
        legend.add(legendItem(UITheme.ACCENT, "Booked"));
        legend.add(legendItem(UITheme.ACCENT_GREEN, "Selected"));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);
        top.setAlignmentX(LEFT_ALIGNMENT);
        seatInfo.setAlignmentX(LEFT_ALIGNMENT);
        legend.setAlignmentX(LEFT_ALIGNMENT);
        topSection.add(top);
        topSection.add(seatInfo);
        topSection.add(legend);
        wrap.add(topSection, BorderLayout.NORTH);

        // Seat map grid
        seatMapPanel = new JPanel();
        seatMapPanel.setBackground(Color.WHITE);
        seatMapPanel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        JScrollPane scroll = new JScrollPane(seatMapPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        wrap.add(scroll, BorderLayout.CENTER);

        selectedLabel = new JLabel("No seats selected");
        selectedLabel.setFont(UITheme.FONT_SMALL);
        selectedLabel.setForeground(UITheme.TEXT_MUTED);
        selectedLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        wrap.add(selectedLabel, BorderLayout.SOUTH);

        classCombo.addActionListener(e -> {
            selectedSeats.clear();
            updateSelectedLabel();
            updateTotalPrice();
            loadSeats((String) classCombo.getSelectedItem());
        });

        return wrap;
    }

    private JPanel buildFormPanel() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_MAIN);
        wrap.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 16));

        JPanel card = UITheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel formTitle = new JLabel("Passenger Details");
        formTitle.setFont(UITheme.FONT_HEADER);
        formTitle.setForeground(UITheme.PRIMARY);
        formTitle.setAlignmentX(LEFT_ALIGNMENT);
        card.add(formTitle);
        card.add(Box.createVerticalStrut(14));

        card.add(formRow("Passenger Name(s) *",         passengerNameField = UITheme.styledField(16)));
        card.add(Box.createVerticalStrut(10));
        card.add(formRow("Age(s) (comma-separated) *",  passengerAgeField  = UITheme.styledField(16)));
        card.add(Box.createVerticalStrut(10));

        JLabel payLbl = UITheme.styledLabel("Payment Method");
        payLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(payLbl);
        card.add(Box.createVerticalStrut(4));
        paymentCombo = new JComboBox<>(new String[]{
            "UPI", "Credit Card", "Debit Card", "Net Banking", "Cash"});
        paymentCombo.setFont(UITheme.FONT_NORMAL);
        paymentCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        paymentCombo.setAlignmentX(LEFT_ALIGNMENT);
        card.add(paymentCombo);
        card.add(Box.createVerticalStrut(16));

        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(12));

        // Price summary
        JPanel pricePanel = new JPanel(new GridLayout(3, 2, 6, 6));
        pricePanel.setOpaque(false);
        pricePanel.setAlignmentX(LEFT_ALIGNMENT);
        pricePanel.add(makeGray("Economy:"));
        pricePanel.add(makeGray("₹" + String.format("%.0f", flight.getEconomyPrice()) + "/seat"));
        pricePanel.add(makeGray("Business:"));
        pricePanel.add(makeGray("₹" + String.format("%.0f", flight.getBusinessPrice()) + "/seat"));
        pricePanel.add(makeGray("Seats Selected:"));
        pricePanel.add(makeGray("0"));

        totalLabel = new JLabel("Total: ₹0");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(UITheme.ACCENT_GREEN);
        totalLabel.setAlignmentX(LEFT_ALIGNMENT);

        card.add(pricePanel);
        card.add(Box.createVerticalStrut(10));
        card.add(totalLabel);
        card.add(Box.createVerticalStrut(18));

        JButton confirmBtn = UITheme.successButton("✔  Confirm & Pay");
        confirmBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        confirmBtn.setAlignmentX(LEFT_ALIGNMENT);
        confirmBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        card.add(confirmBtn);
        card.add(Box.createVerticalStrut(8));

        JButton cancelBtn = UITheme.dangerButton("✕  Cancel");
        cancelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cancelBtn.setAlignmentX(LEFT_ALIGNMENT);
        card.add(cancelBtn);

        wrap.add(card, BorderLayout.CENTER);

        confirmBtn.addActionListener(e -> doBooking());
        cancelBtn.addActionListener(e -> dispose());
        return wrap;
    }

    private void loadSeats(String seatClass) {
        SwingWorker<List<Seat>, Void> w = new SwingWorker<>() {
            protected List<Seat> doInBackground() {
                return seatDAO.getSeatsByFlight(flight.getFlightId(), seatClass);
            }
            protected void done() {
                try {
                    allSeats = get();
                    renderSeatMap(allSeats, seatClass);
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void renderSeatMap(List<Seat> seats, String seatClass) {
        seatMapPanel.removeAll();
        boolean isBiz = "Business".equals(seatClass);
        int cols = isBiz ? 4 : 6;

        seatMapPanel.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 3, 3, 3);

        // Column headers
        String[] colLbls = isBiz
            ? new String[]{"A","B","C","D"}
            : new String[]{"A","B","C","D","E","F"};
        gc.gridy = 0; gc.gridx = 0;
        seatMapPanel.add(new JLabel(""), gc);
        for (int c = 0; c < cols; c++) {
            gc.gridx = c + 1;
            JLabel l = new JLabel(colLbls[c], SwingConstants.CENTER);
            l.setFont(UITheme.FONT_BOLD);
            l.setForeground(UITheme.TEXT_MUTED);
            l.setPreferredSize(new Dimension(42, 20));
            seatMapPanel.add(l, gc);
        }

        seatButtons = new JToggleButton[seats.size()];
        for (int i = 0; i < seats.size(); i++) {
            Seat s = seats.get(i);
            int row = i / cols, col = i % cols;
            gc.gridy = row + 1;
            if (col == 0) {
                gc.gridx = 0;
                JLabel rLbl = new JLabel(String.valueOf(row + 1), SwingConstants.CENTER);
                rLbl.setFont(UITheme.FONT_SMALL);
                rLbl.setForeground(UITheme.TEXT_MUTED);
                rLbl.setPreferredSize(new Dimension(22, 32));
                seatMapPanel.add(rLbl, gc);
            }
            gc.gridx = col + 1;

            JToggleButton btn = new JToggleButton(s.getSeatNumber());
            btn.setPreferredSize(new Dimension(44, 34));
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

            if (s.isBooked()) {
                btn.setBackground(UITheme.ACCENT);
                btn.setForeground(Color.WHITE);
                btn.setEnabled(false);
                btn.setToolTipText("Booked");
            } else {
                btn.setBackground(new Color(200, 220, 255));
                btn.setForeground(UITheme.PRIMARY);
                btn.setToolTipText("Available — Click to select");
                btn.addActionListener(e -> {
                    if (btn.isSelected()) {
                        selectedSeats.add(s.getSeatNumber());
                        btn.setBackground(UITheme.ACCENT_GREEN);
                        btn.setForeground(Color.WHITE);
                    } else {
                        selectedSeats.remove(s.getSeatNumber());
                        btn.setBackground(new Color(200, 220, 255));
                        btn.setForeground(UITheme.PRIMARY);
                    }
                    updateSelectedLabel();
                    updateTotalPrice();
                });
            }
            seatButtons[i] = btn;
            seatMapPanel.add(btn, gc);
        }
        seatMapPanel.revalidate();
        seatMapPanel.repaint();
    }

    private void updateSelectedLabel() {
        if (selectedSeats.isEmpty())
            selectedLabel.setText("No seats selected");
        else
            selectedLabel.setText("Selected: " + String.join(", ", selectedSeats)
                + "  (" + selectedSeats.size() + " seat" + (selectedSeats.size() != 1 ? "s)" : ")"));
    }

    private void updateTotalPrice() {
        double price = "Economy".equals(classCombo.getSelectedItem())
            ? flight.getEconomyPrice() : flight.getBusinessPrice();
        totalLabel.setText("Total: ₹" + String.format("%.0f", price * selectedSeats.size()));
    }

    private void doBooking() {
        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one seat!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String pName = passengerNameField.getText().trim();
        String pAge  = passengerAgeField.getText().trim();
        if (pName.isEmpty() || pAge.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter passenger name and age!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] seatNums = selectedSeats.toArray(new String[0]);
        String seatClass  = (String) classCombo.getSelectedItem();
        String payment    = (String) paymentCombo.getSelectedItem();
        double price      = "Economy".equals(seatClass)
            ? flight.getEconomyPrice() : flight.getBusinessPrice();
        double total      = price * seatNums.length;

        int confirm = JOptionPane.showConfirmDialog(this,
            String.format("<html><b>Confirm Booking?</b><br><br>"
                + "Flight: %s &nbsp;(%s → %s)<br>"
                + "Class: %s<br>Seats: %s<br>"
                + "Passenger: %s<br>Payment: %s<br><br>"
                + "<b style='color:green'>Total: ₹%.0f</b></html>",
                flight.getFlightName(), flight.getSource(), flight.getDestination(),
                seatClass, String.join(", ", seatNums), pName, payment, total),
            "Confirm Booking", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        final String finalPName = pName, finalPAge = pAge;

        SwingWorker<Integer, Void> worker = new SwingWorker<>() {
            protected Integer doInBackground() {
                return bookingDAO.bookTicketReturnId(
                    currentUser.getUserId(), flight.getFlightId(),
                    seatClass, seatNums, finalPName, finalPAge, payment);
            }
            protected void done() {
                try {
                    int bookingId = get();
                    if (bookingId > 0) {
                        dispose();
                        if (onSuccess != null) onSuccess.run();

                        // Show ticket printer dialog
                        Booking b = bookingDAO.getBookingById(bookingId);
                        if (b != null) {
                            Window topWindow = SwingUtilities.getWindowAncestor(
                                SeatSelectionDialog.this.getOwner());
                            new TicketPrinterDialog(
                                topWindow != null ? topWindow
                                    : SeatSelectionDialog.this.getOwner(), b
                            ).setVisible(true);
                        }
                    } else {
                        JOptionPane.showMessageDialog(SeatSelectionDialog.this,
                            "Booking failed! Seats may already be taken.\nPlease try again.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                        selectedSeats.clear();
                        loadSeats(seatClass);
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        worker.execute();
    }

    private JPanel formRow(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel l = UITheme.styledLabel(label);
        l.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(4)); p.add(field);
        return p;
    }

    private JLabel makeGray(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_MUTED);
        return l;
    }

    private JLabel legendItem(Color color, String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(UITheme.FONT_SMALL);
        l.setOpaque(true);
        l.setBackground(color);
        l.setForeground(color.equals(UITheme.ACCENT) || color.equals(UITheme.ACCENT_GREEN)
            ? Color.WHITE : UITheme.PRIMARY);
        l.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        return l;
    }
}
