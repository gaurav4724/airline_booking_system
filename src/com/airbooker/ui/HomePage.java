package com.airbooker.ui;

import com.airbooker.model.User;
import com.airbooker.util.UITheme;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class HomePage extends JPanel {

    private User currentUser;
    private MainFrame mainFrame;

    private JLabel clockLabel;
    private Timer clockTimer;

    // For animated particles in welcome banner
    private final float[] px = new float[20];
    private final float[] py = new float[20];
    private final float[] pvx = new float[20];
    private final float[] pvy = new float[20];

    public HomePage(User user, MainFrame mainFrame) {
        this.currentUser = user;
        this.mainFrame   = mainFrame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);

        initParticles();
        buildUI();
        startClock();
    }

    private void initParticles() {
        Random rnd = new Random();
        for (int i = 0; i < px.length; i++) {
            px[i]  = rnd.nextInt(1100);
            py[i]  = rnd.nextInt(300);
            pvx[i] = (rnd.nextFloat() - 0.5f) * 0.8f;
            pvy[i] = (rnd.nextFloat() - 0.5f) * 0.5f;
        }
    }

    private void buildUI() {
        JScrollPane scroll = new JScrollPane(buildContent());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.BG_MAIN);

        content.add(buildWelcomeBanner());
        content.add(buildQuickActions());
        content.add(buildInfoCards());
        content.add(buildTipsSection());
        content.add(Box.createVerticalStrut(30));
        return content;
    }

    // ── ANIMATED WELCOME BANNER ───────────────────────────────────────────────
    private JPanel buildWelcomeBanner() {
        JPanel banner = new JPanel(null) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Background gradient
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(10, 30, 80),
                    getWidth(), getHeight(), new Color(30, 80, 160));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Floating particles
                g2.setColor(new Color(255, 255, 255, 60));
                for (int i = 0; i < px.length; i++) {
                    int r = 2 + (i % 4);
                    g2.fillOval((int)px[i], (int)py[i], r, r);
                }

                // Animated plane
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
                g2.setColor(new Color(255, 220, 80, 180));
                g2.drawString("✈", 40, 80);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                g2.setColor(new Color(255,255,255,100));
                g2.drawString("✈", getWidth() - 80, 40);

                // Wave at bottom
                g2.setColor(new Color(245, 247, 250));
                int[] xPoints = new int[getWidth() + 2];
                int[] yPoints = new int[getWidth() + 2];
                for (int x = 0; x <= getWidth(); x++) {
                    xPoints[x] = x;
                    yPoints[x] = getHeight() - 20
                        + (int)(10 * Math.sin(x * 0.02));
                }
                xPoints[getWidth() + 1] = getWidth();
                yPoints[getWidth() + 1] = getHeight();
                // append start
                int[] xp2 = new int[getWidth() + 3];
                int[] yp2 = new int[getWidth() + 3];
                System.arraycopy(xPoints, 0, xp2, 0, getWidth() + 2);
                xp2[getWidth()+2] = 0; yp2[getWidth()+2] = getHeight();
                System.arraycopy(yPoints, 0, yp2, 0, getWidth() + 2);
                g2.fillPolygon(xp2, yp2, getWidth() + 3);
            }
        };
        banner.setPreferredSize(new Dimension(1100, 260));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        // Content overlay
        JPanel overlay = new JPanel(new GridBagLayout());
        overlay.setOpaque(false);
        overlay.setBounds(0, 0, 1100, 260);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);

        String hour = LocalDateTime.now().getHour() < 12 ? "Good Morning"
            : LocalDateTime.now().getHour() < 17 ? "Good Afternoon" : "Good Evening";

        JLabel greet = new JLabel(hour + ", " + currentUser.getUsername() + "! 👋",
            SwingConstants.CENTER);
        greet.setFont(new Font("Segoe UI", Font.BOLD, 30));
        greet.setForeground(Color.WHITE);
        greet.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Where do you want to fly today?", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sub.setForeground(new Color(180, 210, 255));
        sub.setAlignmentX(CENTER_ALIGNMENT);

        // Live clock
        clockLabel = new JLabel("", SwingConstants.CENTER);
        clockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clockLabel.setForeground(new Color(255, 220, 80));
        clockLabel.setAlignmentX(CENTER_ALIGNMENT);
        updateClock();

        JButton searchFlightBtn = new JButton("🔍  Search Flights Now");
        searchFlightBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchFlightBtn.setBackground(new Color(255, 220, 80));
        searchFlightBtn.setForeground(new Color(20, 40, 80));
        searchFlightBtn.setBorderPainted(false);
        searchFlightBtn.setFocusPainted(false);
        searchFlightBtn.setPreferredSize(new Dimension(210, 44));
        searchFlightBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchFlightBtn.setAlignmentX(CENTER_ALIGNMENT);

        inner.add(greet);
        inner.add(Box.createVerticalStrut(8));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(6));
        inner.add(clockLabel);
        inner.add(Box.createVerticalStrut(18));
        inner.add(searchFlightBtn);

        overlay.add(inner);
        banner.add(overlay);

        // Particle animation timer
        Timer particleTimer = new Timer(40, e -> {
            for (int i = 0; i < px.length; i++) {
                px[i] += pvx[i];
                py[i] += pvy[i];
                if (px[i] < 0 || px[i] > 1100) pvx[i] *= -1;
                if (py[i] < 0 || py[i] > 260)  pvy[i] *= -1;
            }
            banner.repaint();
        });
        particleTimer.start();

        banner.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                overlay.setBounds(0, 0, banner.getWidth(), banner.getHeight());
            }
        });

        searchFlightBtn.addActionListener(e -> mainFrame.switchToSearch("","",""));
        return banner;
    }

    // ── QUICK ACTIONS ─────────────────────────────────────────────────────────
    private JPanel buildQuickActions() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_MAIN);
        wrap.setBorder(BorderFactory.createEmptyBorder(28, 40, 10, 40));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel title = new JLabel("Quick Actions");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(UITheme.PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        wrap.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 4, 16, 0));
        grid.setOpaque(false);

        grid.add(actionCard("🔍", "Search Flights",
            "Find and book available flights", UITheme.PRIMARY,
            e -> mainFrame.switchToSearch("","","")));
        grid.add(actionCard("📋", "My Bookings",
            "View all your current bookings", new Color(40,167,69),
            e -> mainFrame.switchToBookings()));
        grid.add(actionCard("🖨️", "Print Ticket",
            "Go to My Bookings to print tickets", new Color(102,16,242),
            e -> mainFrame.switchToBookings()));
        grid.add(actionCard("✈", "Explore Routes",
            "Browse all available city routes", new Color(220,53,69),
            e -> mainFrame.switchToSearch("","","")));

        wrap.add(grid, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel actionCard(String icon, String title, String desc,
                              Color accent, ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 4, 0, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(18, 16, 18, 16))));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(icon + "  " + title);
        iconLbl.setFont(UITheme.FONT_BOLD);
        iconLbl.setForeground(accent);

        JLabel descLbl = new JLabel("<html>" + desc + "</html>");
        descLbl.setFont(UITheme.FONT_SMALL);
        descLbl.setForeground(UITheme.TEXT_MUTED);

        JButton btn = new JButton("Go →");
        btn.setFont(UITheme.FONT_SMALL);
        btn.setBackground(accent);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(80, 28));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        card.add(iconLbl, BorderLayout.NORTH);
        card.add(descLbl, BorderLayout.CENTER);
        card.add(btn, BorderLayout.SOUTH);

        btn.addActionListener(action);
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { card.setBackground(new Color(248,249,255)); }
            public void mouseExited(MouseEvent e)  { card.setBackground(Color.WHITE); }
        });
        return card;
    }

    // ── INFO CARDS ────────────────────────────────────────────────────────────
    private JPanel buildInfoCards() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_MAIN);
        wrap.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        JLabel title = new JLabel("At a Glance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(UITheme.PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        wrap.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 3, 16, 0));
        grid.setOpaque(false);
        grid.add(infoCard("🌆", "20+ Cities", "Flights connecting all major Indian cities", new Color(13,110,253)));
        grid.add(infoCard("💰", "Best Prices", "Economy from ₹2,499 | Business from ₹8,999",  UITheme.ACCENT_GREEN));
        grid.add(infoCard("⚡", "Instant Book", "Confirm your seat in under 60 seconds",        UITheme.BUSINESS_CLR));
        wrap.add(grid, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel infoCard(String icon, String title, String body, Color color) {
        JPanel c = new JPanel(new BorderLayout(8, 6));
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(color.getRed(), color.getGreen(), color.getBlue(), 80), 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        JLabel iconTitle = new JLabel(icon + "  " + title);
        iconTitle.setFont(UITheme.FONT_HEADER);
        iconTitle.setForeground(color);

        JLabel bodyLbl = new JLabel("<html>" + body + "</html>");
        bodyLbl.setFont(UITheme.FONT_SMALL);
        bodyLbl.setForeground(UITheme.TEXT_MUTED);

        c.add(iconTitle, BorderLayout.NORTH);
        c.add(bodyLbl, BorderLayout.CENTER);
        return c;
    }

    // ── TIPS SECTION ──────────────────────────────────────────────────────────
    private JPanel buildTipsSection() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(new Color(240, 245, 255));
        wrap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 1, 0, UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(20, 40, 20, 40)));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JLabel title = new JLabel("💡  Pro Tips");
        title.setFont(UITheme.FONT_BOLD);
        title.setForeground(UITheme.PRIMARY);
        wrap.add(title, BorderLayout.NORTH);

        JPanel tips = new JPanel(new GridLayout(2, 2, 20, 4));
        tips.setOpaque(false);
        tips.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        String[] tipList = {
            "✈  Click 'Search Flights' tab to browse and book available flights",
            "🪑  Select Economy or Business class and pick your exact seat on the seat map",
            "🖨️  After booking, click '🖨 Print' in My Bookings to get your ticket PDF",
            "❌  You can cancel a confirmed booking any time from the My Bookings tab"
        };
        for (String tip : tipList) {
            JLabel l = new JLabel(tip);
            l.setFont(UITheme.FONT_SMALL);
            l.setForeground(UITheme.TEXT_DARK);
            tips.add(l);
        }
        wrap.add(tips, BorderLayout.CENTER);
        return wrap;
    }

    // ── Clock ─────────────────────────────────────────────────────────────────
    private void startClock() {
        clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();
    }

    private void updateClock() {
        if (clockLabel != null) {
            clockLabel.setText(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy  |  HH:mm:ss")));
        }
    }
}
