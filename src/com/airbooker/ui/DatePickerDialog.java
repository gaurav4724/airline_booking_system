package com.airbooker.ui;

import com.airbooker.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class DatePickerDialog extends JDialog {

    private LocalDate selectedDate;
    private YearMonth currentYM;
    private JLabel monthYearLabel;
    private JPanel calGrid;

    public DatePickerDialog(Window parent, LocalDate initial) {
        super(parent, "Select Date", ModalityType.APPLICATION_MODAL);
        this.selectedDate = initial != null ? initial : LocalDate.now();
        this.currentYM    = YearMonth.from(this.selectedDate);
        setSize(320, 340);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        // ── Header: prev / month-year / next ─────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JButton prevBtn = navBtn("◀");
        JButton nextBtn = navBtn("▶");

        monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        monthYearLabel.setForeground(Color.WHITE);

        header.add(prevBtn, BorderLayout.WEST);
        header.add(monthYearLabel, BorderLayout.CENTER);
        header.add(nextBtn, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // ── Day-of-week labels ────────────────────────────────────────────
        JPanel dowPanel = new JPanel(new GridLayout(1, 7));
        dowPanel.setBackground(new Color(240, 245, 255));
        dowPanel.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String d : days) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setForeground(d.equals("Sun") ? UITheme.ACCENT : UITheme.TEXT_MUTED);
            dowPanel.add(l);
        }

        // ── Calendar grid ─────────────────────────────────────────────────
        calGrid = new JPanel(new GridLayout(6, 7, 4, 4));
        calGrid.setBackground(Color.WHITE);
        calGrid.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Color.WHITE);
        center.add(dowPanel, BorderLayout.NORTH);
        center.add(calGrid, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        // ── Footer: Today button ──────────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));
        JButton todayBtn = UITheme.primaryButton("Today");
        todayBtn.setPreferredSize(new Dimension(100, 32));
        JButton clearBtn = UITheme.dangerButton("Clear");
        clearBtn.setPreferredSize(new Dimension(80, 32));
        footer.add(todayBtn);
        footer.add(clearBtn);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        renderCalendar();

        prevBtn.addActionListener(e -> { currentYM = currentYM.minusMonths(1); renderCalendar(); });
        nextBtn.addActionListener(e -> { currentYM = currentYM.plusMonths(1);  renderCalendar(); });
        todayBtn.addActionListener(e -> { selectedDate = LocalDate.now(); currentYM = YearMonth.now(); renderCalendar(); dispose(); });
        clearBtn.addActionListener(e -> { selectedDate = null; dispose(); });
    }

    private void renderCalendar() {
        monthYearLabel.setText(currentYM.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        calGrid.removeAll();

        LocalDate today    = LocalDate.now();
        LocalDate firstDay = currentYM.atDay(1);
        int startDow = firstDay.getDayOfWeek().getValue() % 7; // Sun=0
        int daysInMonth = currentYM.lengthOfMonth();

        // Blank cells before first day
        for (int i = 0; i < startDow; i++) {
            calGrid.add(new JLabel(""));
        }

        // Day buttons
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentYM.atDay(day);
            JButton btn = new JButton(String.valueOf(day));
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setMargin(new Insets(2, 2, 2, 2));

            boolean isPast = date.isBefore(today);

            if (date.equals(selectedDate)) {
                btn.setBackground(UITheme.PRIMARY);
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            } else if (date.equals(today)) {
                btn.setBackground(new Color(220, 235, 255));
                btn.setForeground(UITheme.PRIMARY);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            } else if (isPast) {
                btn.setBackground(Color.WHITE);
                btn.setForeground(new Color(200, 200, 200));
                btn.setEnabled(false);
            } else {
                btn.setBackground(Color.WHITE);
                btn.setForeground(UITheme.TEXT_DARK);
            }

            if (!isPast || date.equals(today)) {
                final LocalDate d = date;
                btn.addActionListener(e -> {
                    selectedDate = d;
                    dispose();
                });
                btn.addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) {
                        if (!d.equals(selectedDate)) {
                            btn.setBackground(new Color(230, 240, 255));
                        }
                    }
                    public void mouseExited(MouseEvent e) {
                        if (!d.equals(selectedDate) && !d.equals(today)) {
                            btn.setBackground(Color.WHITE);
                        } else if (d.equals(today) && !d.equals(selectedDate)) {
                            btn.setBackground(new Color(220, 235, 255));
                        }
                    }
                });
            }

            calGrid.add(btn);
        }

        // Fill remaining cells
        int total = startDow + daysInMonth;
        int remaining = (total % 7 == 0) ? 0 : 7 - (total % 7);
        for (int i = 0; i < remaining; i++) calGrid.add(new JLabel(""));

        calGrid.revalidate();
        calGrid.repaint();
    }

    private JButton navBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(UITheme.PRIMARY);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Returns selected date, or null if cleared */
    public LocalDate getSelectedDate() {
        return selectedDate;
    }
}
