package com.airbooker.ui;

import com.airbooker.dao.FlightDAO;
import com.airbooker.model.Flight;
import com.airbooker.model.User;
import com.airbooker.util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FlightSearchPanel extends JPanel {

    private User currentUser;
    private MainFrame mainFrame;
    private FlightDAO flightDAO = new FlightDAO();

    private JComboBox<String> sourceCombo, destCombo;
    private JLabel dateDisplayBtn;
    private LocalDate selectedDate;
    private JTable flightTable;
    private DefaultTableModel tableModel;
    private List<Flight> currentFlights;
    private JLabel statusLbl;

    private static final String[] CITIES = {
        "Any City","Delhi","Mumbai","Bangalore","Chennai",
        "Kolkata","Hyderabad","Pune","Ahmedabad","Jaipur",
        "Lucknow","Goa","Kochi","Chandigarh","Bhopal",
        "Indore","Patna","Nagpur","Surat","Vadodara"
    };

    public FlightSearchPanel(User user, MainFrame mainFrame) {
        this.currentUser = user;
        this.mainFrame   = mainFrame;
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_MAIN);
        buildUI();
    }

    private void buildUI() {
        add(buildSearchBar(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
        loadFlights("", "", "");
    }

    private JPanel buildSearchBar() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.BG_CARD);
        outer.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.PRIMARY));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        row.setBackground(UITheme.BG_CARD);

        row.add(makeLabel("From:"));
        sourceCombo = makeCombo();
        row.add(sourceCombo);

        JLabel swapBtn = new JLabel(" ⇌ ");
        swapBtn.setFont(new Font("Segoe UI", Font.BOLD, 22));
        swapBtn.setForeground(UITheme.PRIMARY);
        swapBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        swapBtn.setToolTipText("Swap cities");
        row.add(swapBtn);

        row.add(makeLabel("To:"));
        destCombo = makeCombo();
        row.add(destCombo);

        row.add(makeLabel("Date:"));
        dateDisplayBtn = new JLabel("  Any Date  ▼  ");
        dateDisplayBtn.setFont(UITheme.FONT_BOLD);
        dateDisplayBtn.setForeground(UITheme.PRIMARY);
        dateDisplayBtn.setOpaque(true);
        dateDisplayBtn.setBackground(Color.WHITE);
        dateDisplayBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.PRIMARY, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        dateDisplayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dateDisplayBtn.setToolTipText("Click to pick travel date");
        row.add(dateDisplayBtn);

        JButton clearDate = new JButton("✕");
        clearDate.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        clearDate.setForeground(UITheme.TEXT_MUTED);
        clearDate.setBackground(UITheme.BG_CARD);
        clearDate.setBorderPainted(false);
        clearDate.setFocusPainted(false);
        clearDate.setToolTipText("Clear date");
        row.add(clearDate);

        JButton searchBtn = UITheme.primaryButton("🔍 Search");
        searchBtn.setPreferredSize(new Dimension(115, 36));
        row.add(searchBtn);

        JButton allBtn = new JButton("Show All");
        allBtn.setFont(UITheme.FONT_BOLD);
        allBtn.setBackground(new Color(108, 117, 125));
        allBtn.setForeground(Color.WHITE);
        allBtn.setBorderPainted(false);
        allBtn.setFocusPainted(false);
        allBtn.setPreferredSize(new Dimension(100, 36));
        allBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        row.add(allBtn);

        outer.add(row, BorderLayout.CENTER);

        // Events
        dateDisplayBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showDatePicker(); }
        });
        clearDate.addActionListener(e -> {
            selectedDate = null;
            dateDisplayBtn.setText("  Any Date  ▼  ");
        });
        swapBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int si = sourceCombo.getSelectedIndex();
                int di = destCombo.getSelectedIndex();
                sourceCombo.setSelectedIndex(di);
                destCombo.setSelectedIndex(si);
            }
        });
        searchBtn.addActionListener(e -> doSearch());
        allBtn.addActionListener(e -> resetAll());
        return outer;
    }

    private void showDatePicker() {
        DatePickerDialog dp = new DatePickerDialog(
            SwingUtilities.getWindowAncestor(this), selectedDate);
        dp.setVisible(true);
        LocalDate picked = dp.getSelectedDate();
        if (picked != null) {
            selectedDate = picked;
            dateDisplayBtn.setText("  " + picked.format(
                DateTimeFormatter.ofPattern("dd MMM yyyy")) + "  ▼  ");
        }
    }

    private void doSearch() {
        String src  = getCity(sourceCombo);
        String dest = getCity(destCombo);
        String date = selectedDate != null
            ? selectedDate.format(DateTimeFormatter.ISO_DATE) : "";
        loadFlights(src, dest, date);
    }

    private void resetAll() {
        sourceCombo.setSelectedIndex(0);
        destCombo.setSelectedIndex(0);
        selectedDate = null;
        dateDisplayBtn.setText("  Any Date  ▼  ");
        loadFlights("", "", "");
    }

    /** Called from HomePage quick search */
    public void setSearchCriteria(String from, String to, String date) {
        setComboCity(sourceCombo, from);
        setComboCity(destCombo, to);
        if (date != null && !date.isEmpty()) {
            try {
                selectedDate = LocalDate.parse(date);
                dateDisplayBtn.setText("  " + selectedDate.format(
                    DateTimeFormatter.ofPattern("dd MMM yyyy")) + "  ▼  ");
            } catch (Exception ignored) {}
        }
        loadFlights(from, to, date != null ? date : "");
    }

    private JPanel buildTableArea() {
        String[] cols = {"#","Flight","Airline","From","To","Departure","Arrival",
                         "Economy (₹)","Business (₹)","Eco Seats","Biz Seats","Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 11; }
        };
        flightTable = new JTable(tableModel);
        UITheme.applyTableStyle(flightTable);
        flightTable.setRowHeight(38);

        flightTable.getColumn("Action").setCellRenderer(new BookBtnRenderer());
        flightTable.getColumn("Action").setCellEditor(
            new BookBtnEditor(new JCheckBox(), row -> bookFlight(row)));
        flightTable.getColumn("Action").setPreferredWidth(110);
        flightTable.getColumn("Action").setMaxWidth(120);
        flightTable.getColumn("#").setMaxWidth(40);

        flightTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.ROW_ALT);
                if ((col == 9 || col == 10) && val != null) {
                    try {
                        int seats = Integer.parseInt(val.toString());
                        if (seats == 0)      setForeground(UITheme.ACCENT);
                        else if (seats <= 5) setForeground(new Color(255, 140, 0));
                        else                 setForeground(UITheme.ACCENT_GREEN);
                        setFont(UITheme.FONT_BOLD);
                    } catch (Exception ex) { setForeground(UITheme.TEXT_DARK); setFont(UITheme.FONT_NORMAL); }
                } else {
                    setForeground(UITheme.TEXT_DARK); setFont(UITheme.FONT_NORMAL);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(flightTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_MAIN);
        bar.setBorder(BorderFactory.createEmptyBorder(5, 16, 5, 16));
        statusLbl = new JLabel("Loading...");
        statusLbl.setFont(UITheme.FONT_SMALL);
        statusLbl.setForeground(UITheme.TEXT_MUTED);
        bar.add(statusLbl, BorderLayout.WEST);

        JLabel leg = new JLabel(
            "<html><font color='green'>●</font> Available &nbsp;"
          + "<font color='orange'>●</font> Low (&le;5) &nbsp;"
          + "<font color='red'>●</font> Full</html>");
        leg.setFont(UITheme.FONT_SMALL);
        bar.add(leg, BorderLayout.EAST);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(scroll, BorderLayout.CENTER);
        wrap.add(bar,    BorderLayout.SOUTH);
        return wrap;
    }

    private void loadFlights(String src, String dest, String date) {
        statusLbl.setText("Searching...");
        tableModel.setRowCount(0);
        SwingWorker<List<Flight>, Void> w = new SwingWorker<>() {
            protected List<Flight> doInBackground() {
                if (src.isEmpty() && dest.isEmpty() && date.isEmpty())
                    return flightDAO.getAllFlights();
                return flightDAO.searchFlights(src, dest, date.isEmpty() ? null : date);
            }
            protected void done() {
                try {
                    currentFlights = get();
                    tableModel.setRowCount(0);
                    int i = 1;
                    for (Flight f : currentFlights) {
                        tableModel.addRow(new Object[]{
                            i++, f.getFlightName(),
                            f.getAirline() != null ? f.getAirline() : "",
                            f.getSource(), f.getDestination(),
                            f.getDepartureTime(),
                            f.getArrivalTime() != null ? f.getArrivalTime() : "",
                            String.format("%.0f", f.getEconomyPrice()),
                            String.format("%.0f", f.getBusinessPrice()),
                            f.getEconomySeats(), f.getBusinessSeats(),
                            "Book Now"
                        });
                    }
                    statusLbl.setText(currentFlights.size() + " flight"
                        + (currentFlights.size() != 1 ? "s" : "") + " found");
                    if (currentFlights.isEmpty())
                        JOptionPane.showMessageDialog(FlightSearchPanel.this,
                            "No flights found for this route/date.",
                            "No Results", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    statusLbl.setText("Error loading flights");
                    ex.printStackTrace();
                }
            }
        };
        w.execute();
    }

    private void bookFlight(int row) {
        if (currentFlights == null || row < 0 || row >= currentFlights.size()) return;
        Flight f = currentFlights.get(row);
        if (f.getEconomySeats() == 0 && f.getBusinessSeats() == 0) {
            JOptionPane.showMessageDialog(this, "This flight is fully booked!",
                "No Seats Available", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new SeatSelectionDialog(SwingUtilities.getWindowAncestor(this),
            currentUser, f, () -> mainFrame.switchToBookings()).setVisible(true);
    }

    private String getCity(JComboBox<String> cb) {
        String v = (String) cb.getSelectedItem();
        return (v == null || v.equals("Any City")) ? "" : v;
    }

    private void setComboCity(JComboBox<String> cb, String city) {
        if (city == null || city.isEmpty()) { cb.setSelectedIndex(0); return; }
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).equalsIgnoreCase(city)) { cb.setSelectedIndex(i); return; }
        }
    }

    private JLabel makeLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.FONT_BOLD);
        l.setForeground(UITheme.TEXT_DARK);
        return l;
    }

    private JComboBox<String> makeCombo() {
        JComboBox<String> cb = new JComboBox<>(CITIES);
        cb.setFont(UITheme.FONT_NORMAL);
        cb.setPreferredSize(new Dimension(150, 34));
        return cb;
    }

    static class BookBtnRenderer extends JButton implements TableCellRenderer {
        public BookBtnRenderer() { setOpaque(true); setFocusPainted(false); setBorderPainted(false); }
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            boolean full = false;
            try {
                full = Integer.parseInt(t.getValueAt(row, 9).toString()) == 0
                    && Integer.parseInt(t.getValueAt(row, 10).toString()) == 0;
            } catch (Exception ignored) {}
            if (full) { setText("Full"); setBackground(new Color(200,200,200)); setForeground(Color.DARK_GRAY); }
            else      { setText("Book Now"); setBackground(UITheme.PRIMARY); setForeground(Color.WHITE); }
            setFont(UITheme.FONT_BOLD);
            return this;
        }
    }

    static class BookBtnEditor extends DefaultCellEditor {
        private JButton btn; private boolean clicked; private int currentRow;
        private java.util.function.IntConsumer action;
        public BookBtnEditor(JCheckBox cb, java.util.function.IntConsumer action) {
            super(cb); this.action = action;
            btn = new JButton("Book Now");
            btn.setFont(UITheme.FONT_BOLD); btn.setBackground(UITheme.PRIMARY);
            btn.setForeground(Color.WHITE); btn.setBorderPainted(false); btn.setFocusPainted(false);
            btn.addActionListener(e -> fireEditingStopped());
        }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
            currentRow = row; clicked = true; return btn;
        }
        public Object getCellEditorValue() {
            if (clicked) action.accept(currentRow); clicked = false; return "Book Now";
        }
    }
}
