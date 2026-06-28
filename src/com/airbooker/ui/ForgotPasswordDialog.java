package com.airbooker.ui;

import com.airbooker.dao.UserDAO;
import com.airbooker.util.UITheme;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;

/**
 * ForgotPasswordDialog
 * Step 1: Enter username + registered email → verify
 * Step 2: Set new password
 */
public class ForgotPasswordDialog extends JDialog {

    private UserDAO userDAO = new UserDAO();

    // Step 1
    private JTextField userField, emailField;
    private JButton verifyBtn;

    // Step 2
    private JPasswordField newPassField, confirmPassField;
    private JButton resetBtn;

    private JPanel cardPanel;
    private CardLayout cardLayout;

    private String verifiedUsername;

    public ForgotPasswordDialog(JFrame parent) {
        super(parent, "Forgot Password — AirBooker Pro", true);
        setSize(460, 420);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Color.WHITE);

        // Header
        JPanel hdr = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(10, 30, 80),
                    getWidth(), 0, new Color(41, 82, 160));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        hdr.setPreferredSize(new Dimension(460, 90));

        JPanel hdrInner = new JPanel();
        hdrInner.setLayout(new BoxLayout(hdrInner, BoxLayout.Y_AXIS));
        hdrInner.setOpaque(false);

        JLabel icon = new JLabel("🔑", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Reset Your Password", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Enter your details to verify your account", SwingConstants.CENTER);
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(180, 205, 255));
        sub.setAlignmentX(CENTER_ALIGNMENT);

        hdrInner.add(icon);
        hdrInner.add(Box.createVerticalStrut(4));
        hdrInner.add(title);
        hdrInner.add(sub);
        hdr.add(hdrInner);
        root.add(hdr, BorderLayout.NORTH);

        // Card layout for step 1 / step 2
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setBackground(Color.WHITE);
        cardPanel.add(buildStep1(), "step1");
        cardPanel.add(buildStep2(), "step2");
        root.add(cardPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    // ── STEP 1: Verify identity ───────────────────────────────────────────────
    private JPanel buildStep1() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(28, 44, 24, 44));

        JLabel info = new JLabel(
            "<html><div style='color:#555'>Enter your username and registered email address.<br>"
          + "We will verify your identity and allow you to reset your password.</div></html>");
        info.setFont(UITheme.FONT_SMALL);
        info.setAlignmentX(LEFT_ALIGNMENT);
        p.add(info);
        p.add(Box.createVerticalStrut(20));

        p.add(formRow("Username *", userField = UITheme.styledField(18)));
        p.add(Box.createVerticalStrut(14));
        p.add(formRow("Registered Email *", emailField = UITheme.styledField(18)));
        p.add(Box.createVerticalStrut(22));

        verifyBtn = new JButton("Verify Identity  →");
        verifyBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        verifyBtn.setBackground(UITheme.PRIMARY);
        verifyBtn.setForeground(Color.WHITE);
        verifyBtn.setBorderPainted(false);
        verifyBtn.setFocusPainted(false);
        verifyBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        verifyBtn.setAlignmentX(LEFT_ALIGNMENT);
        verifyBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.add(verifyBtn);
        p.add(Box.createVerticalStrut(14));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(UITheme.FONT_NORMAL);
        cancelBtn.setBackground(UITheme.BG_MAIN);
        cancelBtn.setForeground(UITheme.TEXT_MUTED);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cancelBtn.setAlignmentX(LEFT_ALIGNMENT);
        cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.add(cancelBtn);

        verifyBtn.addActionListener(e -> doVerify());
        cancelBtn.addActionListener(e -> dispose());
        return p;
    }

    // ── STEP 2: New password ──────────────────────────────────────────────────
    private JPanel buildStep2() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(28, 44, 24, 44));

        JLabel info = new JLabel(
            "<html><div style='color:#28a745;font-weight:bold'>✔ Identity Verified!</div><br>"
          + "<div style='color:#555'>Please enter your new password below.</div></html>");
        info.setFont(UITheme.FONT_SMALL);
        info.setAlignmentX(LEFT_ALIGNMENT);
        p.add(info);
        p.add(Box.createVerticalStrut(22));

        newPassField = UITheme.styledPasswordField(18);
        confirmPassField = UITheme.styledPasswordField(18);

        p.add(formRow("New Password *", newPassField));
        p.add(Box.createVerticalStrut(14));
        p.add(formRow("Confirm Password *", confirmPassField));
        p.add(Box.createVerticalStrut(8));

        // Strength indicator
        JLabel strengthLbl = new JLabel(" ");
        strengthLbl.setFont(UITheme.FONT_SMALL);
        strengthLbl.setAlignmentX(LEFT_ALIGNMENT);
        p.add(strengthLbl);
        p.add(Box.createVerticalStrut(20));

        newPassField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void update() {
                String pass = new String(newPassField.getPassword());
                if (pass.length() == 0)      { strengthLbl.setText(" "); strengthLbl.setForeground(Color.GRAY); }
                else if (pass.length() < 6)  { strengthLbl.setText("● Weak"); strengthLbl.setForeground(UITheme.ACCENT); }
                else if (pass.length() < 10) { strengthLbl.setText("●● Medium"); strengthLbl.setForeground(new Color(255,140,0)); }
                else                         { strengthLbl.setText("●●● Strong"); strengthLbl.setForeground(UITheme.ACCENT_GREEN); }
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e){ update(); }
        });

        resetBtn = new JButton("Reset Password  ✔");
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resetBtn.setBackground(UITheme.ACCENT_GREEN);
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setBorderPainted(false);
        resetBtn.setFocusPainted(false);
        resetBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        resetBtn.setAlignmentX(LEFT_ALIGNMENT);
        resetBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.add(resetBtn);

        resetBtn.addActionListener(e -> doReset());
        return p;
    }

    private void doVerify() {
        String username = userField.getText().trim();
        String email    = emailField.getText().trim();

        if (username.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        verifyBtn.setText("Verifying...");
        verifyBtn.setEnabled(false);

        SwingWorker<Boolean, Void> w = new SwingWorker<>() {
            protected Boolean doInBackground() {
                return userDAO.verifyUserEmail(username, email);
            }
            protected void done() {
                try {
                    if (get()) {
                        verifiedUsername = username;
                        cardLayout.show(cardPanel, "step2");
                    } else {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this,
                            "No account found with that username and email combination.\n"
                          + "Please check and try again.", "Verification Failed", JOptionPane.ERROR_MESSAGE);
                        verifyBtn.setText("Verify Identity  →");
                        verifyBtn.setEnabled(true);
                    }
                } catch (Exception ex) { ex.printStackTrace(); verifyBtn.setEnabled(true); }
            }
        };
        w.execute();
    }

    private void doReset() {
        String newPass  = new String(newPassField.getPassword());
        String confirm  = new String(confirmPassField.getPassword());

        if (newPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a new password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!newPass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        resetBtn.setText("Resetting...");
        resetBtn.setEnabled(false);

        SwingWorker<Boolean, Void> w = new SwingWorker<>() {
            protected Boolean doInBackground() {
                return userDAO.resetPassword(verifiedUsername, newPass);
            }
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this,
                            "✔ Password reset successfully!\nYou can now login with your new password.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(ForgotPasswordDialog.this,
                            "Failed to reset password. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
                        resetBtn.setText("Reset Password  ✔");
                        resetBtn.setEnabled(true);
                    }
                } catch (Exception ex) { ex.printStackTrace(); resetBtn.setEnabled(true); }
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
        row.add(Box.createVerticalStrut(5));
        row.add(field);
        return row;
    }
}
