package com.airbooker.ui;

import com.airbooker.dao.UserDAO;
import com.airbooker.util.UITheme;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;

public class RegisterFrame extends JFrame {

    private JTextField usernameField, emailField, phoneField;
    private JPasswordField passField, confirmField;
    private JLabel strengthLbl;
    private JButton regBtn;
    private UserDAO userDAO = new UserDAO();

    private float formAlpha = 0f;
    private Timer fadeTimer;

    public RegisterFrame(JFrame parent) {
        setTitle("AirBooker Pro — Register");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 640);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        startFadeIn();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridLayout(1, 2, 0, 0));
        root.setBackground(Color.WHITE);
        root.add(buildLeftPanel());
        root.add(buildRightPanel());
        setContentPane(root);
    }

    // ── LEFT: graphic ─────────────────────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel left = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(20, 100, 60),
                    getWidth(), getHeight(), new Color(40, 167, 80));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255,255,255,18));
                g2.fillOval(-50, -50, 280, 280);
                g2.fillOval(getWidth()-120, getHeight()-150, 250, 250);
                g2.setColor(new Color(255,255,255,10));
                for (int x = 20; x < getWidth(); x += 30)
                    for (int y = 20; y < getHeight(); y += 30)
                        g2.fillOval(x, y, 2, 2);
            }
        };

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);

        JLabel icon = new JLabel("📝", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 56));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Join AirBooker Pro", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Create your free account today", SwingConstants.CENTER);
        sub.setFont(UITheme.FONT_NORMAL);
        sub.setForeground(new Color(180, 240, 200));
        sub.setAlignmentX(CENTER_ALIGNMENT);

        JPanel bullets = new JPanel();
        bullets.setLayout(new BoxLayout(bullets, BoxLayout.Y_AXIS));
        bullets.setOpaque(false);
        bullets.setAlignmentX(CENTER_ALIGNMENT);
        for (String b : new String[]{
                "✅ Free to register",
                "✅ Book flights instantly",
                "✅ Visual seat selection",
                "✅ Download e-tickets"}) {
            JLabel l = new JLabel(b, SwingConstants.CENTER);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            l.setForeground(new Color(200, 240, 210));
            l.setAlignmentX(CENTER_ALIGNMENT);
            bullets.add(l);
            bullets.add(Box.createVerticalStrut(6));
        }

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

        inner.add(icon);
        inner.add(Box.createVerticalStrut(10));
        inner.add(title);
        inner.add(Box.createVerticalStrut(6));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(24));
        inner.add(bullets);
        inner.add(Box.createVerticalStrut(28));
        inner.add(backLbl);

        left.add(inner);
        return left;
    }

    // ── RIGHT: form ────────────────────────────────────────────────────────────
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
        form.setPreferredSize(new Dimension(380, 580));

        JLabel h = new JLabel("Create Account");
        h.setFont(new Font("Segoe UI", Font.BOLD, 24));
        h.setForeground(UITheme.ACCENT_GREEN);
        h.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Fill in your details to get started");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        form.add(h);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(20));

        // Fields
        form.add(formRow("Username *", usernameField  = UITheme.styledField(18)));
        form.add(Box.createVerticalStrut(12));
        form.add(formRow("Email Address *", emailField = UITheme.styledField(18)));
        form.add(Box.createVerticalStrut(12));
        form.add(formRow("Phone Number", phoneField   = UITheme.styledField(18)));
        form.add(Box.createVerticalStrut(12));
        form.add(formRow("Password *", passField      = UITheme.styledPasswordField(18)));
        form.add(Box.createVerticalStrut(4));

        // Password strength
        strengthLbl = new JLabel(" ");
        strengthLbl.setFont(UITheme.FONT_SMALL);
        strengthLbl.setAlignmentX(LEFT_ALIGNMENT);
        form.add(strengthLbl);
        form.add(Box.createVerticalStrut(8));

        form.add(formRow("Confirm Password *", confirmField = UITheme.styledPasswordField(18)));
        form.add(Box.createVerticalStrut(20));

        // Register button
        regBtn = new JButton("Create Account  →");
        regBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        regBtn.setBackground(UITheme.ACCENT_GREEN);
        regBtn.setForeground(Color.WHITE);
        regBtn.setBorderPainted(false);
        regBtn.setFocusPainted(false);
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        regBtn.setAlignmentX(LEFT_ALIGNMENT);
        regBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        form.add(regBtn);
        form.add(Box.createVerticalStrut(16));

        // Already have account
        JPanel loginRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        loginRow.setOpaque(false);
        loginRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel alr = new JLabel("Already have an account?  ");
        alr.setFont(UITheme.FONT_SMALL);
        alr.setForeground(UITheme.TEXT_MUTED);
        JLabel loginLink = new JLabel("Login Here");
        loginLink.setFont(UITheme.FONT_BOLD);
        loginLink.setForeground(UITheme.PRIMARY);
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { goLogin(); }
            public void mouseEntered(MouseEvent e) { loginLink.setForeground(new Color(0,50,140)); }
            public void mouseExited(MouseEvent e)  { loginLink.setForeground(UITheme.PRIMARY); }
        });
        loginRow.add(alr); loginRow.add(loginLink);
        form.add(loginRow);

        right.add(form);

        // Events
        passField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void upd() {
                String p = new String(passField.getPassword());
                if (p.isEmpty())       { strengthLbl.setText(" ");         strengthLbl.setForeground(Color.GRAY); }
                else if (p.length()<6) { strengthLbl.setText("● Weak");    strengthLbl.setForeground(UITheme.ACCENT); }
                else if (p.length()<10){ strengthLbl.setText("●● Medium"); strengthLbl.setForeground(new Color(255,140,0)); }
                else                   { strengthLbl.setText("●●● Strong");strengthLbl.setForeground(UITheme.ACCENT_GREEN); }
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { upd(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { upd(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { upd(); }
        });
        regBtn.addActionListener(e -> doRegister());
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

    private void doRegister() {
        String username = usernameField.getText().trim();
        String email    = emailField.getText().trim();
        String phone    = phoneField.getText().trim();
        String pass     = new String(passField.getPassword());
        String confirm  = new String(confirmField.getPassword());

        if (username.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required (*) fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (pass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        regBtn.setText("Creating Account...");
        regBtn.setEnabled(false);

        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                if (userDAO.usernameExists(username)) return "USERNAME_EXISTS";
                boolean ok = userDAO.register(username, pass, email, phone);
                return ok ? "OK" : "FAILED";
            }
            protected void done() {
                try {
                    String res = get();
                    switch (res) {
                        case "OK" ->  {
                            JOptionPane.showMessageDialog(RegisterFrame.this,
                                "✔ Account created successfully!\nYou can now login.",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                            dispose();
                            new LoginFrame().setVisible(true);
                        }
                        case "USERNAME_EXISTS" -> {
                            JOptionPane.showMessageDialog(RegisterFrame.this,
                                "Username '" + username + "' is already taken.\nPlease choose another.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                            regBtn.setText("Create Account  →");
                            regBtn.setEnabled(true);
                        }
                        default -> {
                            JOptionPane.showMessageDialog(RegisterFrame.this,
                                "Registration failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
                            regBtn.setText("Create Account  →");
                            regBtn.setEnabled(true);
                        }
                    }
                } catch (Exception ex) { ex.printStackTrace(); regBtn.setEnabled(true); }
            }
        };
        w.execute();
    }

    private JPanel formRow(String label, JComponent field) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        JLabel l = UITheme.styledLabel(label);
        l.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setAlignmentX(LEFT_ALIGNMENT);
        row.add(l);
        row.add(Box.createVerticalStrut(4));
        row.add(field);
        return row;
    }

    private void goHome() { dispose(); new LandingFrame().setVisible(true); }
    private void goLogin() { dispose(); new LoginFrame().setVisible(true); }
}
