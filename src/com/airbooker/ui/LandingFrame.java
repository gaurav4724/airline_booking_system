package com.airbooker.ui;

import com.airbooker.util.UITheme;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;

/**
 * LandingFrame — Public homepage before login.
 * Shows: Hero, Features, About Us, Contact, Login/Register buttons.
 * Animated: floating planes, particle dots, fade-in sections.
 */
public class LandingFrame extends JFrame {

    // Animated plane data
    private final java.util.List<float[]> planes = new ArrayList<>(); // x, y, speed, size, alpha
    private Timer animTimer;

    public LandingFrame() {
        setTitle("AirBooker Pro — Welcome");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 780);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 650));
        buildUI();
        startAnimations();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_MAIN);

        // Top nav bar
        root.add(buildNavBar(), BorderLayout.NORTH);

        // Scrollable content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.BG_MAIN);

        content.add(buildHeroSection());
        content.add(buildFeaturesSection());
        content.add(buildAboutSection());
        content.add(buildStatsSection());
        content.add(buildContactSection());
        content.add(buildFooter());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
    }

    // ═══════════════════════════════════════════════════════════════
    // NAV BAR
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(new Color(10, 25, 55));
        nav.setBorder(BorderFactory.createEmptyBorder(0, 32, 0, 32));
        nav.setPreferredSize(new Dimension(1100, 64));

        // Logo
        JLabel logo = new JLabel("✈  AirBooker Pro");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        nav.add(logo, BorderLayout.WEST);

        // Nav links + buttons
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        right.setOpaque(false);

        String[] links = {"Home", "Features", "About Us", "Contact"};
        for (String lnk : links) {
            JLabel l = new JLabel(lnk);
            l.setFont(UITheme.FONT_BOLD);
            l.setForeground(new Color(200, 215, 255));
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            l.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { l.setForeground(Color.WHITE); }
                public void mouseExited(MouseEvent e)  { l.setForeground(new Color(200, 215, 255)); }
            });
            right.add(l);
        }

        right.add(Box.createHorizontalStrut(10));

        JButton loginBtn = navBtn("Login", UITheme.PRIMARY_LIGHT);
        JButton regBtn   = navBtn("Register", UITheme.ACCENT_GREEN);
        right.add(loginBtn);
        right.add(regBtn);
        nav.add(right, BorderLayout.EAST);

        loginBtn.addActionListener(e -> openLogin());
        regBtn.addActionListener(e -> openRegister());
        return nav;
    }

    private JButton navBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(UITheme.FONT_BOLD);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(100, 34));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ═══════════════════════════════════════════════════════════════
    // HERO SECTION  (animated background)
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildHeroSection() {
        // Animated canvas
        JPanel hero = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Sky gradient
                GradientPaint sky = new GradientPaint(
                    0, 0, new Color(5, 15, 50),
                    0, getHeight(), new Color(20, 60, 140));
                g2.setPaint(sky);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Stars / particles
                g2.setColor(new Color(255, 255, 255, 120));
                Random rnd = new Random(42);
                for (int i = 0; i < 80; i++) {
                    int sx = rnd.nextInt(getWidth());
                    int sy = rnd.nextInt(getHeight() * 2 / 3);
                    int ss = rnd.nextInt(2) + 1;
                    g2.fillOval(sx, sy, ss, ss);
                }

                // Animated planes
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
                for (float[] p : planes) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p[4]));
                    g2.setColor(Color.WHITE);
                    g2.drawString("✈", (int) p[0], (int) p[1]);
                }
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

                // Glowing circle
                RadialGradientPaint glow = new RadialGradientPaint(
                    new Point(getWidth() / 2, getHeight() / 2),
                    getHeight() / 2f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(50, 120, 255, 40), new Color(0, 0, 0, 0)});
                g2.setPaint(glow);
                g2.fillOval(getWidth() / 4, 0, getWidth() / 2, getHeight());
            }
        };
        hero.setPreferredSize(new Dimension(1100, 440));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 440));
        hero.setOpaque(false);

        // Content overlay (centered)
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.setBounds(0, 0, 1100, 440);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);

        JLabel badge = new JLabel("✈  Smart Flight Booking", SwingConstants.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badge.setForeground(new Color(255, 220, 80));
        badge.setOpaque(true);
        badge.setBackground(new Color(255, 255, 255, 30));
        badge.setBorder(BorderFactory.createEmptyBorder(4, 16, 4, 16));
        badge.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title1 = new JLabel("Book Your Dream", SwingConstants.CENTER);
        title1.setFont(new Font("Segoe UI", Font.BOLD, 52));
        title1.setForeground(Color.WHITE);
        title1.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title2 = new JLabel("Flight Today", SwingConstants.CENTER);
        title2.setFont(new Font("Segoe UI", Font.BOLD, 52));
        title2.setForeground(new Color(255, 220, 80));
        title2.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel(
            "Fast • Secure • Simple — The smartest way to book flights",
            SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        sub.setForeground(new Color(180, 205, 255));
        sub.setAlignmentX(CENTER_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(CENTER_ALIGNMENT);

        JButton heroLogin = bigBtn("🔑  Login to Book", UITheme.PRIMARY_LIGHT, 180, 46);
        JButton heroReg   = bigBtn("📝  Create Free Account", UITheme.ACCENT_GREEN, 200, 46);
        btnRow.add(heroLogin);
        btnRow.add(heroReg);

        inner.add(badge);
        inner.add(Box.createVerticalStrut(18));
        inner.add(title1);
        inner.add(title2);
        inner.add(Box.createVerticalStrut(14));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(28));
        inner.add(btnRow);

        center.add(inner);
        hero.add(center);

        // Resize listener
        hero.addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                center.setBounds(0, 0, hero.getWidth(), hero.getHeight());
            }
        });

        heroLogin.addActionListener(e -> openLogin());
        heroReg.addActionListener(e -> openRegister());

        return hero;
    }

    private JButton bigBtn(String text, Color bg, int w, int h) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(w, h));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ═══════════════════════════════════════════════════════════════
    // FEATURES SECTION
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildFeaturesSection() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Color.WHITE);
        wrap.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));

        JPanel titleRow = new JPanel(new GridBagLayout());
        titleRow.setOpaque(false);
        JPanel titleInner = new JPanel();
        titleInner.setLayout(new BoxLayout(titleInner, BoxLayout.Y_AXIS));
        titleInner.setOpaque(false);

        JLabel tagLbl = new JLabel("WHY CHOOSE US");
        tagLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tagLbl.setForeground(UITheme.ACCENT_GREEN);
        tagLbl.setAlignmentX(CENTER_ALIGNMENT);
        JLabel hLbl = new JLabel("Everything You Need to Fly");
        hLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        hLbl.setForeground(UITheme.PRIMARY);
        hLbl.setAlignmentX(CENTER_ALIGNMENT);

        titleInner.add(tagLbl);
        titleInner.add(Box.createVerticalStrut(6));
        titleInner.add(hLbl);
        titleRow.add(titleInner);
        wrap.add(titleRow, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 4, 16, 16));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        Object[][] features = {
            {"🪑", "Visual Seat Map",    "Pick your exact seat on an interactive cabin map"},
            {"🔒", "Secure Booking",     "SHA-256 encrypted passwords & transaction safety"},
            {"🖨️", "Instant Ticket",     "Print or save PDF ticket right after booking"},
            {"📋", "Booking History",    "Track all past & upcoming flights in one place"},
            {"✈",  "100+ Routes",        "Flights across all major Indian cities & airports"},
            {"💳", "Multiple Payment",   "UPI, Credit/Debit Card, Net Banking & Cash"},
            {"⚡", "Fast Search",        "Smart filters — city, date, class in seconds"},
            {"👨‍✈️","Admin Panel",        "Powerful dashboard for managing flights & bookings"},
        };

        for (Object[] f : features) {
            grid.add(featureCard((String)f[0], (String)f[1], (String)f[2]));
        }

        wrap.add(grid, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel featureCard(String icon, String title, String desc) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UITheme.BG_MAIN);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(16, 14, 16, 14)));

        JLabel iconLbl = new JLabel(icon + "  " + title);
        iconLbl.setFont(UITheme.FONT_BOLD);
        iconLbl.setForeground(UITheme.PRIMARY);

        JLabel descLbl = new JLabel("<html>" + desc + "</html>");
        descLbl.setFont(UITheme.FONT_SMALL);
        descLbl.setForeground(UITheme.TEXT_MUTED);

        card.add(iconLbl, BorderLayout.NORTH);
        card.add(descLbl, BorderLayout.CENTER);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════
    // ABOUT SECTION
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildAboutSection() {
        JPanel wrap = new JPanel(new GridLayout(1, 2, 0, 0));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));

        // Left – colored block
        JPanel left = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(26, 54, 93),
                    getWidth(), getHeight(), new Color(41, 82, 160));
                g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        left.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 40));

        JPanel lInner = new JPanel();
        lInner.setLayout(new BoxLayout(lInner, BoxLayout.Y_AXIS));
        lInner.setOpaque(false);

        JLabel tag = new JLabel("ABOUT US");
        tag.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tag.setForeground(new Color(255, 220, 80));
        tag.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel("<html>About<br>AirBooker Pro</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel body = new JLabel("<html><div style='width:300px'>"
            + "AirBooker Pro is a modern desktop flight booking system built entirely in Java. "
            + "Designed for speed, reliability, and ease of use — it brings the full airline "
            + "booking experience to your desktop without needing a browser.<br><br>"
            + "Built with Java Swing, JDBC and MySQL, it features real-time seat selection, "
            + "secure authentication, printable PDF tickets, and a full admin panel.</div></html>");
        body.setFont(UITheme.FONT_NORMAL);
        body.setForeground(new Color(200, 218, 255));
        body.setAlignmentX(LEFT_ALIGNMENT);

        lInner.add(tag);
        lInner.add(Box.createVerticalStrut(10));
        lInner.add(title);
        lInner.add(Box.createVerticalStrut(16));
        lInner.add(body);
        left.add(lInner);
        wrap.add(left);

        // Right – info cards
        JPanel right = new JPanel(new GridLayout(2, 2, 1, 1));
        right.setBackground(UITheme.BORDER_COLOR);

        Object[][] items = {
            {"🎯", "Our Mission",    "Make flight booking simple, fast, and accessible for everyone."},
            {"👁", "Our Vision",     "A paperless, fully digital flight management experience."},
            {"⚙",  "Technology",    "Java 11+, Swing GUI, JDBC, MySQL — 100% native desktop."},
            {"🏆", "Our Promise",   "Zero hidden charges. Real-time seats. Instant confirmation."},
        };
        for (Object[] it : items) {
            JPanel c = new JPanel(new BorderLayout(8, 6));
            c.setBackground(Color.WHITE);
            c.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
            JLabel il = new JLabel((String)it[0] + "  " + (String)it[1]);
            il.setFont(UITheme.FONT_BOLD); il.setForeground(UITheme.PRIMARY);
            JLabel dl = new JLabel("<html>" + (String)it[2] + "</html>");
            dl.setFont(UITheme.FONT_SMALL); dl.setForeground(UITheme.TEXT_MUTED);
            c.add(il, BorderLayout.NORTH); c.add(dl, BorderLayout.CENTER);
            right.add(c);
        }
        wrap.add(right);
        return wrap;
    }

    // ═══════════════════════════════════════════════════════════════
    // STATS SECTION
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildStatsSection() {
        JPanel wrap = new JPanel(new GridLayout(1, 4, 0, 0));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        Object[][] stats = {
            {"500+",     "Flights Available", new Color(13,  110, 253)},
            {"50,000+",  "Happy Passengers",  new Color(40,  167, 69)},
            {"20+",      "Indian Cities",      new Color(102, 16,  242)},
            {"100%",     "Secure Payments",    new Color(220, 53,  69)},
        };
        for (Object[] s : stats) {
            JPanel cell = new JPanel(new GridBagLayout());
            cell.setBackground((Color) s[2]);
            JPanel inner = new JPanel();
            inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
            inner.setOpaque(false);
            JLabel num = new JLabel((String)s[0], SwingConstants.CENTER);
            num.setFont(new Font("Segoe UI", Font.BOLD, 32));
            num.setForeground(Color.WHITE);
            num.setAlignmentX(CENTER_ALIGNMENT);
            JLabel lbl = new JLabel((String)s[1], SwingConstants.CENTER);
            lbl.setFont(UITheme.FONT_NORMAL);
            lbl.setForeground(new Color(255, 255, 255, 200));
            lbl.setAlignmentX(CENTER_ALIGNMENT);
            inner.add(num); inner.add(Box.createVerticalStrut(4)); inner.add(lbl);
            cell.add(inner);
            wrap.add(cell);
        }
        return wrap;
    }

    // ═══════════════════════════════════════════════════════════════
    // CONTACT SECTION
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildContactSection() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_MAIN);
        wrap.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));

        // Section title
        JPanel titleRow = new JPanel(new GridBagLayout());
        titleRow.setOpaque(false);
        JPanel tInner = new JPanel();
        tInner.setLayout(new BoxLayout(tInner, BoxLayout.Y_AXIS));
        tInner.setOpaque(false);
        JLabel tag = new JLabel("GET IN TOUCH");
        tag.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tag.setForeground(UITheme.ACCENT_GREEN);
        tag.setAlignmentX(CENTER_ALIGNMENT);
        JLabel h = new JLabel("Contact Us");
        h.setFont(new Font("Segoe UI", Font.BOLD, 26));
        h.setForeground(UITheme.PRIMARY);
        h.setAlignmentX(CENTER_ALIGNMENT);
        tInner.add(tag); tInner.add(Box.createVerticalStrut(6)); tInner.add(h);
        titleRow.add(tInner);
        wrap.add(titleRow, BorderLayout.NORTH);

        // Contact cards
        JPanel cards = new JPanel(new GridLayout(1, 3, 24, 0));
        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        cards.add(contactCard("📧", "Email Us",
            "support@airbooker.pro",
            "We reply within 24 hours on all business days."));
        cards.add(contactCard("📞", "Call Us",
            "+91 98765 43210",
            "Available Mon–Sat, 9 AM to 6 PM IST."));
        cards.add(contactCard("📍", "Our Office",
            "Chandigarh, Punjab, India",
            "AirBooker Pro HQ — Technology Hub, Phase 8."));

        wrap.add(cards, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel contactCard(String icon, String title, String main, String sub) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(24, 24, 24, 24)));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        JLabel iconLbl = new JLabel(icon + "  " + title);
        iconLbl.setFont(UITheme.FONT_HEADER);
        iconLbl.setForeground(UITheme.PRIMARY);
        top.add(iconLbl);
        card.add(top, BorderLayout.NORTH);

        JLabel mainLbl = new JLabel(main);
        mainLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        mainLbl.setForeground(UITheme.TEXT_DARK);
        card.add(mainLbl, BorderLayout.CENTER);

        JLabel subLbl = new JLabel("<html>" + sub + "</html>");
        subLbl.setFont(UITheme.FONT_SMALL);
        subLbl.setForeground(UITheme.TEXT_MUTED);
        card.add(subLbl, BorderLayout.SOUTH);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════
    // FOOTER
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(10, 25, 55));
        footer.setBorder(BorderFactory.createEmptyBorder(18, 40, 18, 40));
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel left = new JLabel("© 2026 AirBooker Pro. All rights reserved. | Built with Java Swing + MySQL");
        left.setFont(UITheme.FONT_SMALL);
        left.setForeground(new Color(150, 170, 220));
        footer.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        right.setOpaque(false);
        for (String lnk : new String[]{"Privacy Policy", "Terms of Use", "Help"}) {
            JLabel l = new JLabel(lnk);
            l.setFont(UITheme.FONT_SMALL);
            l.setForeground(new Color(150, 170, 220));
            l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            right.add(l);
        }
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    // ═══════════════════════════════════════════════════════════════
    // ANIMATIONS — floating planes across hero
    // ═══════════════════════════════════════════════════════════════
    private void startAnimations() {
        // Seed some planes
        Random rnd = new Random();
        for (int i = 0; i < 6; i++) {
            planes.add(new float[]{
                rnd.nextInt(1100),       // x
                30 + rnd.nextInt(360),   // y
                0.4f + rnd.nextFloat() * 0.8f, // speed
                16 + rnd.nextInt(12),    // size (unused — emoji)
                0.2f + rnd.nextFloat() * 0.5f  // alpha
            });
        }

        animTimer = new Timer(40, e -> {
            for (float[] p : planes) {
                p[0] += p[2];          // move right
                if (p[0] > 1200) p[0] = -40; // wrap around
            }
            // Repaint only hero — get it via contentPane
            Container cp = getContentPane();
            if (cp instanceof JPanel) {
                JScrollPane sp = (JScrollPane) ((JPanel)cp).getComponent(1);
                JPanel content = (JPanel) sp.getViewport().getView();
                if (content.getComponentCount() > 0)
                    content.getComponent(0).repaint();
            }
        });
        animTimer.start();
    }

    @Override public void dispose() { if (animTimer != null) animTimer.stop(); super.dispose(); }

    // ═══════════════════════════════════════════════════════════════
    // NAVIGATION
    // ═══════════════════════════════════════════════════════════════
    private void openLogin() {
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void openRegister() {
        dispose();
        new RegisterFrame(null).setVisible(true);
    }
}
