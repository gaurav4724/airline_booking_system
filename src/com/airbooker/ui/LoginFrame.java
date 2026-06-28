package com.airbooker.ui;

import com.airbooker.dao.UserDAO;
import com.airbooker.model.User;
import com.airbooker.util.UITheme;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginBtn;
    private UserDAO userDAO = new UserDAO();

    // Animated panel alpha for fade-in
    private float formAlpha = 0f;
    private Timer fadeTimer;

    public LoginFrame() {
        setTitle("AirBooker Pro — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        startFadeIn();
    }

    private void buildUI() {
        // Root is a split: left=graphic, right=form
        JPanel root = new JPanel(new GridLayout(1, 2, 0, 0));
        root.setBackground(Color.WHITE);

        root.add(buildLeftPanel());
        root.add(buildRightPanel());

        setContentPane(root);
    }

    // ─── LEFT : animated graphic panel ───────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel left = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient bg
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(10, 30, 80),
                    getWidth(), getHeight(), new Color(30, 80, 180));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Decorative circles
                g2.setColor(new Color(255,255,255,18));
                g2.fillOval(-60, -60, 300, 300);
                g2.fillOval(getWidth()-140, getHeight()-140, 260, 260);
                g2.setColor(new Color(255,255,255,10));
                g2.fillOval(60, getHeight()/2, 200, 200);

                // Grid dots
                g2.setColor(new Color(255,255,255,25));
                for (int x = 20; x < getWidth(); x += 30)
                    for (int y = 20; y < getHeight(); y += 30)
                        g2.fillOval(x, y, 2, 2);
            }
        };

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);

        JLabel plane = new JLabel("✈", SwingConstants.CENTER);
        plane.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        plane.setForeground(new Color(255,220,80));
        plane.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("AirBooker Pro", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Your Smart Flight System", SwingConstants.CENTER);
        sub.setFont(UITheme.FONT_NORMAL);
        sub.setForeground(new Color(180,205,255));
        sub.setAlignmentX(CENTER_ALIGNMENT);

        // Feature pills
        String[] pills = {"✅ Visual Seat Map","✅ Instant E-Ticket","✅ Secure Booking"};
        JPanel pillPanel = new JPanel();
        pillPanel.setLayout(new BoxLayout(pillPanel, BoxLayout.Y_AXIS));
        pillPanel.setOpaque(false);
        pillPanel.setAlignmentX(CENTER_ALIGNMENT);
        for (String p : pills) {
            JLabel pl = new JLabel(p, SwingConstants.CENTER);
            pl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            pl.setForeground(new Color(200,220,255));
            pl.setAlignmentX(CENTER_ALIGNMENT);
            pillPanel.add(pl);
            pillPanel.add(Box.createVerticalStrut(6));
        }

        // Back to home
        JLabel backLbl = new JLabel("← Back to Home");
        backLbl.setFont(UITheme.FONT_SMALL);
        backLbl.setForeground(new Color(255,220,80));
        backLbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backLbl.setAlignmentX(CENTER_ALIGNMENT);
        backLbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { goHome(); }
            public void mouseEntered(MouseEvent e) { backLbl.setForeground(Color.WHITE); }
            public void mouseExited(MouseEvent e)  { backLbl.setForeground(new Color(255,220,80)); }
        });

        inner.add(plane);
        inner.add(Box.createVerticalStrut(12));
        inner.add(title);
        inner.add(Box.createVerticalStrut(6));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(28));
        inner.add(pillPanel);
        inner.add(Box.createVerticalStrut(30));
        inner.add(backLbl);

        left.add(inner);
        return left;
    }

    // ─── RIGHT : login form with fade-in ─────────────────────────────────────
    private JPanel buildRightPanel() {
        JPanel right = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, formAlpha));
                super.paintComponent(g);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            }
        };
        right.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(0, 50, 0, 50));
        form.setPreferredSize(new Dimension(380, 520));

        // Title
        JLabel h = new JLabel("Welcome Back!");
        h.setFont(new Font("Segoe UI", Font.BOLD, 26));
        h.setForeground(UITheme.PRIMARY);
        h.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to your account to continue");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        form.add(h);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(28));

        // Username
        form.add(fLabel("Username"));
        form.add(Box.createVerticalStrut(5));
        usernameField = UITheme.styledField(20);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);
        usernameField.putClientProperty("JTextField.placeholderText", "Enter username");
        form.add(usernameField);
        form.add(Box.createVerticalStrut(16));

        // Password
        form.add(fLabel("Password"));
        form.add(Box.createVerticalStrut(5));
        passwordField = UITheme.styledPasswordField(20);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(passwordField);
        form.add(Box.createVerticalStrut(8));

        // Forgot password link
        JLabel forgotLbl = new JLabel("Forgot Password?");
        forgotLbl.setFont(UITheme.FONT_SMALL);
        forgotLbl.setForeground(new Color(13, 110, 253));
        forgotLbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotLbl.setAlignmentX(LEFT_ALIGNMENT);
        forgotLbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { openForgotPassword(); }
            public void mouseEntered(MouseEvent e)  { forgotLbl.setForeground(UITheme.PRIMARY); }
            public void mouseExited(MouseEvent e)   { forgotLbl.setForeground(new Color(13,110,253)); }
        });
        form.add(forgotLbl);
        form.add(Box.createVerticalStrut(22));

        // Login button
        loginBtn = new JButton("Login  →");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginBtn.setBackground(UITheme.PRIMARY);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setBorderPainted(false);
        loginBtn.setFocusPainted(false);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(18));

        // Divider
        JPanel divider = new JPanel(new GridLayout(1, 3, 8, 0));
        divider.setOpaque(false);
        divider.setAlignmentX(LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        divider.add(new JSeparator());
        JLabel orLbl = new JLabel("OR", SwingConstants.CENTER);
        orLbl.setFont(UITheme.FONT_SMALL);
        orLbl.setForeground(UITheme.TEXT_MUTED);
        divider.add(orLbl);
        divider.add(new JSeparator());
        form.add(divider);
        form.add(Box.createVerticalStrut(18));

        // Register link
        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        regRow.setOpaque(false);
        regRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel noAcc = new JLabel("Don't have an account?  ");
        noAcc.setFont(UITheme.FONT_SMALL);
        noAcc.setForeground(UITheme.TEXT_MUTED);
        JLabel regLink = new JLabel("Register Now");
        regLink.setFont(UITheme.FONT_BOLD);
        regLink.setForeground(UITheme.ACCENT_GREEN);
        regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { openRegister(); }
            public void mouseEntered(MouseEvent e) { regLink.setForeground(new Color(0,120,50)); }
            public void mouseExited(MouseEvent e)  { regLink.setForeground(UITheme.ACCENT_GREEN); }
        });
        regRow.add(noAcc); regRow.add(regLink);
        form.add(regRow);

        right.add(form);

        // Events
        loginBtn.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());
        usernameField.addActionListener(e -> passwordField.requestFocus());

        return right;
    }

    private void startFadeIn() {
        fadeTimer = new Timer(30, e -> {
            formAlpha = Math.min(1f, formAlpha + 0.06f);
            repaint();
            if (formAlpha >= 1f) ((Timer)e.getSource()).stop();
        });
        fadeTimer.start();
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            shake(loginBtn);
            JOptionPane.showMessageDialog(this,
                "Please enter username and password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        loginBtn.setText("Signing in...");
        loginBtn.setEnabled(false);

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            protected User doInBackground() { return userDAO.login(username, password); }
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        dispose();
                        if ("ADMIN".equals(user.getRole()))
                            new com.airbooker.ui.admin.AdminDashboard(user).setVisible(true);
                        else
                            new MainFrame(user).setVisible(true);
                    } else {
                        shake(loginBtn);
                        JOptionPane.showMessageDialog(LoginFrame.this,
                            "Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
                        loginBtn.setText("Login  →");
                        loginBtn.setEnabled(true);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    loginBtn.setText("Login  →");
                    loginBtn.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    /** Shake animation on error */
    private void shake(Component c) {
        Point origin = c.getLocation();
        Timer t = new Timer(30, null);
        int[] count = {0};
        int[] dx = {-8, 8, -6, 6, -4, 4, -2, 2, 0};
        t.addActionListener(e -> {
            if (count[0] < dx.length) {
                c.setLocation(origin.x + dx[count[0]++], origin.y);
            } else {
                c.setLocation(origin);
                t.stop();
            }
        });
        t.start();
    }

    private void openForgotPassword() {
        new ForgotPasswordDialog(this).setVisible(true);
    }

    private void openRegister() {
        dispose();
        new RegisterFrame(null).setVisible(true);
    }

    private void goHome() {
        dispose();
        new LandingFrame().setVisible(true);
    }

    private JLabel fLabel(String text) {
        JLabel l = UITheme.styledLabel(text);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
}
