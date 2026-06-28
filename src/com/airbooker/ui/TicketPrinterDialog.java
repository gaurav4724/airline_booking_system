package com.airbooker.ui;

import com.airbooker.model.Booking;
import com.airbooker.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TicketPrinterDialog extends JDialog {

    private Booking booking;
    private TicketPanel ticketPanel;

    public TicketPrinterDialog(Window parent, Booking booking) {
        super(parent, "Booking Ticket — #" + booking.getBookingId(),
            ModalityType.APPLICATION_MODAL);
        this.booking = booking;
        setSize(680, 620);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_MAIN);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.PRIMARY);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel title = new JLabel("✈  Booking Confirmation Ticket");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        topBar.add(title, BorderLayout.WEST);
        root.add(topBar, BorderLayout.NORTH);

        // Ticket preview
        ticketPanel = new TicketPanel(booking);
        JScrollPane scroll = new JScrollPane(ticketPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        scroll.getViewport().setBackground(UITheme.BG_MAIN);
        root.add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        btnBar.setBackground(UITheme.BG_MAIN);
        btnBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));

        JButton printBtn = UITheme.primaryButton("🖨  Print Ticket");
        printBtn.setPreferredSize(new Dimension(150, 40));
        printBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton pdfBtn = UITheme.successButton("⬇  Save as PDF");
        pdfBtn.setPreferredSize(new Dimension(150, 40));
        pdfBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton closeBtn = UITheme.dangerButton("✕  Close");
        closeBtn.setPreferredSize(new Dimension(120, 40));
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));

        btnBar.add(printBtn);
        btnBar.add(pdfBtn);
        btnBar.add(closeBtn);
        root.add(btnBar, BorderLayout.SOUTH);

        setContentPane(root);

        printBtn.addActionListener(e -> doPrint());
        pdfBtn.addActionListener(e -> savePDF());
        closeBtn.addActionListener(e -> dispose());
    }

    // ── PRINT ────────────────────────────────────────────────────────────────
    private void doPrint() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("AirBooker Ticket #" + booking.getBookingId());

        PageFormat pf = job.defaultPage();
        pf.setOrientation(PageFormat.PORTRAIT);
        Paper paper = new Paper();
        paper.setSize(595, 842); // A4 in points
        paper.setImageableArea(30, 30, 535, 782);
        pf.setPaper(paper);

        job.setPrintable(new TicketPrintable(booking), pf);

        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(this,
                    "Ticket sent to printer successfully!",
                    "Print Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this,
                    "Print failed: " + ex.getMessage(),
                    "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── SAVE AS PDF (pure Java — PostScript / HTML file approach) ────────────
    private void savePDF() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save Ticket as PDF");
        String defaultName = "AirBooker_Ticket_" + booking.getBookingId() + ".html";
        fc.setSelectedFile(new File(defaultName));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "HTML Files (printable as PDF)", "html"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".html")) {
            file = new File(file.getAbsolutePath() + ".html");
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.print(buildTicketHTML());
            JOptionPane.showMessageDialog(this,
                "<html><b>Ticket saved as HTML!</b><br><br>"
              + "File: " + file.getAbsolutePath() + "<br><br>"
              + "To get PDF:<br>"
              + "1. Open the file in any browser (Chrome/Edge)<br>"
              + "2. Press <b>Ctrl+P</b> → Save as PDF</html>",
                "Saved Successfully", JOptionPane.INFORMATION_MESSAGE);

            // Try to open in browser automatically
            try {
                Desktop.getDesktop().browse(file.toURI());
            } catch (Exception ignored) {}

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Could not save file: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── HTML TICKET ──────────────────────────────────────────────────────────
    private String buildTicketHTML() {
        String now = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        String statusColor = "CONFIRMED".equals(booking.getStatus()) ? "#28a745" : "#dc3545";

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'>"
          + "<title>AirBooker Ticket #" + booking.getBookingId() + "</title>"
          + "<style>"
          + "* { margin:0; padding:0; box-sizing:border-box; font-family:'Segoe UI',Arial,sans-serif; }"
          + "body { background:#f5f7fa; padding:30px; }"
          + ".ticket { max-width:600px; margin:0 auto; background:#fff; "
          + "  border-radius:12px; overflow:hidden; box-shadow:0 4px 20px rgba(0,0,0,0.15); }"
          + ".header { background:linear-gradient(135deg,#1a365d,#2952a3); padding:24px 28px; }"
          + ".header h1 { color:#fff; font-size:26px; } "
          + ".header .sub { color:#b0c8ff; font-size:13px; margin-top:4px; }"
          + ".badge { display:inline-block; background:" + statusColor + "; color:#fff; "
          + "  padding:4px 14px; border-radius:20px; font-size:12px; font-weight:bold; margin-top:10px; }"
          + ".route { background:#e8f0fe; padding:20px 28px; display:flex; "
          + "  align-items:center; justify-content:space-between; }"
          + ".city { text-align:center; }"
          + ".city .code { font-size:28px; font-weight:bold; color:#1a365d; }"
          + ".city .name { font-size:12px; color:#666; }"
          + ".arrow { font-size:28px; color:#1a365d; }"
          + ".body { padding:24px 28px; }"
          + ".grid { display:grid; grid-template-columns:1fr 1fr; gap:16px; }"
          + ".field label { font-size:11px; color:#999; text-transform:uppercase; letter-spacing:1px; }"
          + ".field p { font-size:15px; font-weight:bold; color:#222; margin-top:2px; }"
          + ".divider { border:none; border-top:2px dashed #ddd; margin:20px 0; }"
          + ".total { background:#f0fff4; border-radius:8px; padding:16px; "
          + "  display:flex; justify-content:space-between; align-items:center; margin-top:16px; }"
          + ".total .label { font-size:14px; color:#555; }"
          + ".total .amount { font-size:24px; font-weight:bold; color:#28a745; }"
          + ".footer { background:#1a365d; color:#fff; padding:14px 28px; "
          + "  font-size:11px; text-align:center; }"
          + "@media print { body{padding:0;} .ticket{box-shadow:none;} }"
          + "</style></head><body>"
          + "<div class='ticket'>"
          + "<div class='header'>"
          + "<h1>✈ AirBooker Pro</h1>"
          + "<div class='sub'>Booking Confirmation &nbsp;|&nbsp; Ticket #" + booking.getBookingId() + "</div>"
          + "<div class='badge'>" + booking.getStatus() + "</div>"
          + "</div>"
          + "<div class='route'>"
          + "<div class='city'><div class='code'>" + abbrev(booking.getSource()) + "</div>"
          + "<div class='name'>" + booking.getSource() + "</div></div>"
          + "<div class='arrow'>✈ ──────</div>"
          + "<div class='city'><div class='code'>" + abbrev(booking.getDestination()) + "</div>"
          + "<div class='name'>" + booking.getDestination() + "</div></div>"
          + "</div>"
          + "<div class='body'>"
          + "<div class='grid'>"
          + field("Flight", booking.getFlightName())
          + field("Airline", s(booking.getAirline()))
          + field("Departure", booking.getDepartureTime())
          + field("Class", booking.getSeatClass())
          + field("Seat Numbers", s(booking.getSeatNumbers()))
          + field("Seats Booked", String.valueOf(booking.getSeatsBooked()))
          + field("Passenger", s(booking.getPassengerName()))
          + field("Age(s)", s(booking.getPassengerAge()))
          + field("Payment", s(booking.getPaymentMethod()))
          + field("Booked On", booking.getBookingTime())
          + "</div>"
          + "<hr class='divider'>"
          + "<div class='total'>"
          + "<span class='label'>Total Amount Paid</span>"
          + "<span class='amount'>₹" + String.format("%.0f", booking.getTotalPrice()) + "</span>"
          + "</div>"
          + "</div>"
          + "<div class='footer'>Generated by AirBooker Pro Desktop &nbsp;|&nbsp; " + now
          + " &nbsp;|&nbsp; Please carry this ticket while travelling.</div>"
          + "</div></body></html>";
    }

    private String field(String label, String value) {
        return "<div class='field'><label>" + label + "</label>"
             + "<p>" + (value == null || value.isEmpty() ? "—" : value) + "</p></div>";
    }

    private String s(String v) { return v != null ? v : ""; }

    private String abbrev(String city) {
        if (city == null || city.isEmpty()) return "---";
        return city.length() >= 3 ? city.substring(0, 3).toUpperCase() : city.toUpperCase();
    }

    // ── TICKET PANEL (screen preview) ────────────────────────────────────────
    static class TicketPanel extends JPanel {

        private Booking b;

        public TicketPanel(Booking b) {
            this.b = b;
            setPreferredSize(new Dimension(600, 500));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            drawTicket(g2, 0, 0, getWidth(), getHeight());
        }

        void drawTicket(Graphics2D g2, int ox, int oy, int W, int H) {
            // ── Card background ──────────────────────────────────────────
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(ox + 10, oy + 10, W - 20, H - 20, 18, 18);
            g2.setColor(UITheme.BORDER_COLOR);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(ox + 10, oy + 10, W - 20, H - 20, 18, 18);

            int x = ox + 30, w = W - 60;

            // ── Header strip ─────────────────────────────────────────────
            GradientPaint gp = new GradientPaint(x, oy + 10,
                new Color(26, 54, 93), x + w, oy + 10, new Color(41, 82, 143));
            g2.setPaint(gp);
            g2.fillRoundRect(ox + 10, oy + 10, W - 20, 80, 18, 18);
            g2.setColor(new Color(26, 54, 93));
            g2.fillRect(ox + 10, oy + 60, W - 20, 30);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2.drawString("✈ AirBooker Pro", x, oy + 42);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(new Color(180, 200, 240));
            g2.drawString("BOOKING CONFIRMATION  |  TICKET #" + b.getBookingId(), x, oy + 62);
            g2.setColor(new Color(180, 200, 240));
            g2.drawString("Generated: " + b.getBookingTime(), x + w - 200, oy + 62);

            // ── Status badge ─────────────────────────────────────────────
            boolean ok = "CONFIRMED".equals(b.getStatus());
            g2.setColor(ok ? new Color(40, 167, 69) : new Color(220, 53, 69));
            g2.fillRoundRect(x + w - 110, oy + 15, 100, 26, 14, 14);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String statusText = ok ? "✔ CONFIRMED" : "✕ CANCELLED";
            FontMetrics fm = g2.getFontMetrics();
            int sw = fm.stringWidth(statusText);
            g2.drawString(statusText, x + w - 60 - sw / 2, oy + 33);

            // ── Route block ──────────────────────────────────────────────
            int routeY = oy + 105;
            g2.setColor(new Color(232, 240, 254));
            g2.fillRoundRect(ox + 10, routeY, W - 20, 60, 0, 0);

            // From city
            g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
            g2.setColor(UITheme.PRIMARY);
            String srcAbr = abbrev(b.getSource());
            g2.drawString(srcAbr, x, routeY + 40);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString(b.getSource(), x, routeY + 56);

            // Arrow
            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            g2.setColor(UITheme.PRIMARY);
            g2.drawString("──────────── ✈ ────────────", x + 60, routeY + 38);

            // To city
            g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
            g2.setColor(UITheme.PRIMARY);
            String dstAbr = abbrev(b.getDestination());
            int destX = x + w - 60;
            g2.drawString(dstAbr, destX, routeY + 40);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString(b.getDestination(), destX, routeY + 56);

            // ── Details grid ─────────────────────────────────────────────
            int startY = routeY + 82;
            int colW = w / 2;

            drawField(g2, x,          startY,      "Flight",        b.getFlightName());
            drawField(g2, x + colW,   startY,      "Airline",       s(b.getAirline()));
            drawField(g2, x,          startY + 50, "Departure",     b.getDepartureTime());
            drawField(g2, x + colW,   startY + 50, "Class",         b.getSeatClass());
            drawField(g2, x,          startY + 100,"Seat Numbers",  s(b.getSeatNumbers()));
            drawField(g2, x + colW,   startY + 100,"Seats Booked",  String.valueOf(b.getSeatsBooked()));
            drawField(g2, x,          startY + 150,"Passenger",     s(b.getPassengerName()));
            drawField(g2, x + colW,   startY + 150,"Age(s)",        s(b.getPassengerAge()));
            drawField(g2, x,          startY + 200,"Payment",       s(b.getPaymentMethod()));
            drawField(g2, x + colW,   startY + 200,"Booked On",     b.getBookingTime());

            // ── Dashed separator ─────────────────────────────────────────
            int sepY = startY + 255;
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0, new float[]{6, 6}, 0));
            g2.setColor(UITheme.BORDER_COLOR);
            g2.drawLine(x, sepY, x + w, sepY);
            g2.setStroke(new BasicStroke(1f));

            // ── Total amount ─────────────────────────────────────────────
            int totalY = sepY + 28;
            g2.setColor(new Color(240, 255, 244));
            g2.fillRoundRect(ox + 10, sepY + 10, W - 20, 50, 12, 12);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString("Total Amount Paid", x, totalY + 20);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
            g2.setColor(new Color(40, 167, 69));
            String amt = "₹" + String.format("%.0f", b.getTotalPrice());
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString(amt, x + w - fm2.stringWidth(amt), totalY + 22);

            // ── Footer ───────────────────────────────────────────────────
            g2.setColor(UITheme.PRIMARY);
            g2.fillRoundRect(ox + 10, oy + H - 50, W - 20, 40, 0, 18);
            g2.fillRect(ox + 10, oy + H - 60, W - 20, 20);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(new Color(180, 200, 240));
            g2.drawString("© AirBooker Pro — Please carry this ticket while travelling.", x, oy + H - 22);
        }

        private void drawField(Graphics2D g2, int x, int y, String label, String value) {
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(new Color(150, 150, 170));
            g2.drawString(label.toUpperCase(), x, y);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(UITheme.TEXT_DARK);
            g2.drawString(value != null && !value.isEmpty() ? value : "—", x, y + 16);
        }

        private String abbrev(String city) {
            if (city == null || city.isEmpty()) return "---";
            return city.length() >= 3 ? city.substring(0, 3).toUpperCase() : city.toUpperCase();
        }

        private String s(String v) { return v != null && !v.isEmpty() ? v : "—"; }
    }

    // ── PRINTABLE ─────────────────────────────────────────────────────────────
    static class TicketPrintable implements Printable {
        private Booking b;
        public TicketPrintable(Booking b) { this.b = b; }

        public int print(Graphics graphics, PageFormat pf, int pageIndex) {
            if (pageIndex > 0) return NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) graphics;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.translate(pf.getImageableX(), pf.getImageableY());
            int W = (int) pf.getImageableWidth();
            int H = Math.min((int) pf.getImageableHeight(), 540);

            TicketPanel tp = new TicketPanel(b);
            tp.drawTicket(g2, 0, 0, W, H);
            return PAGE_EXISTS;
        }
    }
}
