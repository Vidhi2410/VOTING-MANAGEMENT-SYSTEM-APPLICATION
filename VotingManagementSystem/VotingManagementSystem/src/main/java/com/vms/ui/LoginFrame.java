package com.vms.ui;

import com.vms.util.DatabaseUtil;
import com.vms.util.ThemeConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

/**
 * LoginFrame — The entry-point login screen for VoteSphere.
 * Features a split-panel design: animated left branding + right login form.
 */
public class LoginFrame extends JFrame {

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         errorLabel;
    private JButton        loginButton;
    private JCheckBox      showPasswordBox;

    // Animation state
    private float   glowAlpha    = 0f;
    private boolean glowGrowing  = true;
    private Timer   glowTimer;

    public LoginFrame() {
        setTitle("VoteSphere — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 580);
        setMinimumSize(new Dimension(820, 540));
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
        startGlowAnimation();
    }

    // ---------------------------------------------------------------
    // UI Construction
    // ---------------------------------------------------------------
    private void initComponents() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.setBackground(ThemeConstants.BG_DARK);
        setContentPane(root);

        root.add(buildLeftPanel());
        root.add(buildRightPanel());
    }

    /** Left: dark branded panel with animated circles and tagline */
    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth(), h = getHeight();

                // Background gradient
                GradientPaint bg = new GradientPaint(0, 0, new Color(15, 23, 42),
                                                     w, h, new Color(23, 37, 84));
                g2.setPaint(bg);
                g2.fillRect(0, 0, w, h);

                // Decorative glow circles
                drawGlowCircle(g2, w / 2 - 60, h / 2 - 80, 180, ThemeConstants.PRIMARY, 0.08f + glowAlpha * 0.04f);
                drawGlowCircle(g2, w / 2 + 50, h / 2 + 60, 130, ThemeConstants.SECONDARY, 0.06f + glowAlpha * 0.03f);
                drawGlowCircle(g2, w / 2 - 90, h / 2 + 90, 100, ThemeConstants.INFO,      0.05f);

                // Central logo circle
                int cx = w / 2, cy = h / 2 - 40;
                // Outer glow ring
                g2.setColor(new Color(37, 99, 235, (int)(30 + glowAlpha * 40)));
                g2.fillOval(cx - 58, cy - 58, 116, 116);
                // Main circle
                GradientPaint logoGrad = new GradientPaint(cx - 44, cy - 44,
                        ThemeConstants.PRIMARY, cx + 44, cy + 44, ThemeConstants.SECONDARY);
                g2.setPaint(logoGrad);
                g2.fillOval(cx - 44, cy - 44, 88, 88);
                // "V" letter
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 42));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("V", cx - fm.stringWidth("V") / 2, cy + fm.getAscent() / 2 - 4);

                // App name
                g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
                g2.setColor(Color.WHITE);
                String name = "VoteSphere";
                fm = g2.getFontMetrics();
                g2.drawString(name, (w - fm.stringWidth(name)) / 2, cy + 72);

                // Tagline
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.setColor(new Color(148, 163, 184));
                String tag = "Secure • Transparent • Democratic";
                fm = g2.getFontMetrics();
                g2.drawString(tag, (w - fm.stringWidth(tag)) / 2, cy + 96);

                // Bottom feature pills
                drawPill(g2, w / 2, h - 110, "🔒  End-to-End Secure");
                drawPill(g2, w / 2, h -  76, "📊  Real-Time Results");
                drawPill(g2, w / 2, h -  42, "🗳   Multi-Election Support");

                g2.dispose();
            }

            private void drawGlowCircle(Graphics2D g2, int cx, int cy, int r, Color c, float alpha) {
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int)(alpha * 255)));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            }

            private void drawPill(Graphics2D g2, int cx, int y, String text) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(text);
                int pw = tw + 28, ph = 26;
                int px = cx - pw / 2;
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fill(new RoundRectangle2D.Double(px, y - 18, pw, ph, ph, ph));
                g2.setColor(new Color(148, 163, 184));
                g2.drawString(text, cx - tw / 2, y);
            }
        };
        panel.setBackground(ThemeConstants.BG_DARK);
        return panel;
    }

    /** Right: white login form panel */
    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Subtle top accent bar
                GradientPaint gp = new GradientPaint(0, 0, ThemeConstants.PRIMARY, getWidth(), 0, ThemeConstants.SECONDARY);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), 4);
            }
        };
        panel.setBackground(Color.WHITE);

        // ---- Welcome text ----
        JLabel welcomeLbl = new JLabel("Welcome Back");
        welcomeLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcomeLbl.setForeground(ThemeConstants.TEXT_PRIMARY);
        welcomeLbl.setBounds(60, 58, 300, 36);

        JLabel subLbl = new JLabel("Sign in to your administrator account");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLbl.setForeground(ThemeConstants.TEXT_SECONDARY);
        subLbl.setBounds(60, 96, 340, 20);

        // ---- Divider ----
        JSeparator sep = new JSeparator();
        sep.setForeground(ThemeConstants.BORDER);
        sep.setBounds(60, 126, 320, 2);

        // ---- Username ----
        JLabel userLbl = makeLabel("Username");
        userLbl.setBounds(60, 148, 200, 18);

        usernameField = makeTextField("Enter your username");
        usernameField.setBounds(60, 170, 320, 42);

        // ---- Password ----
        JLabel passLbl = makeLabel("Password");
        passLbl.setBounds(60, 226, 200, 18);

        passwordField = new JPasswordField();
        passwordField.setFont(ThemeConstants.FONT_BODY);
        passwordField.setForeground(ThemeConstants.TEXT_PRIMARY);
        passwordField.setBackground(Color.WHITE);
        passwordField.setBorder(makeBorder(false));
        passwordField.setBounds(60, 248, 320, 42);
        addFocusBorder(passwordField);

        // ---- Show password checkbox ----
        showPasswordBox = new JCheckBox("Show password");
        showPasswordBox.setFont(ThemeConstants.FONT_SMALL);
        showPasswordBox.setForeground(ThemeConstants.TEXT_SECONDARY);
        showPasswordBox.setBackground(Color.WHITE);
        showPasswordBox.setBounds(60, 298, 160, 22);
        showPasswordBox.setFocusPainted(false);
        showPasswordBox.addActionListener(e -> {
            passwordField.setEchoChar(showPasswordBox.isSelected() ? (char) 0 : '•');
        });

        // ---- Error label ----
        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(ThemeConstants.DANGER);
        errorLabel.setBounds(60, 326, 320, 18);

        // ---- Login button ----
        loginButton = new JButton("Sign In") {
            private boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c1 = hovered ? ThemeConstants.PRIMARY_DARK : ThemeConstants.PRIMARY;
                Color c2 = hovered ? new Color(109, 62, 216)     : ThemeConstants.SECONDARY;
                GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), 0, c2);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()  - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        loginButton.setBounds(60, 352, 320, 46);
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> doLogin());

        // ---- Hint strip ----
        JPanel hint = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(239, 246, 255));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.setColor(new Color(71, 85, 105));
                g2.drawString("Default credentials —  username: admin  |  password: admin123", 14, 22);
            }
        };
        hint.setBounds(60, 414, 320, 34);
        hint.setOpaque(false);

        // ---- Footer ----
        JLabel footer = new JLabel("VoteSphere v1.0.0  •  © 2025 Voting Management System");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(148, 163, 184));
        footer.setBounds(60, 500, 340, 16);

        // ---- Key binding: Enter to login ----
        KeyAdapter enterKey = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        };
        usernameField.addKeyListener(enterKey);
        passwordField.addKeyListener(enterKey);

        // ---- Add all to panel ----
        panel.add(welcomeLbl);
        panel.add(subLbl);
        panel.add(sep);
        panel.add(userLbl);
        panel.add(usernameField);
        panel.add(passLbl);
        panel.add(passwordField);
        panel.add(showPasswordBox);
        panel.add(errorLabel);
        panel.add(loginButton);
        panel.add(hint);
        panel.add(footer);

        return panel;
    }

    // ---------------------------------------------------------------
    // Login Logic
    // ---------------------------------------------------------------
    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            shake(loginButton);
            return;
        }

        // Visual feedback
        loginButton.setText("Signing in...");
        loginButton.setEnabled(false);
        errorLabel.setText(" ");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                Thread.sleep(600); // brief pause for UX polish
                return authenticate(username, password);
            }

            @Override
            protected void done() {
                loginButton.setText("Sign In");
                loginButton.setEnabled(true);
                try {
                    if (get()) {
                        glowTimer.stop();
                        LoginFrame.this.dispose();
                        MainFrame main = new MainFrame();
                        main.setVisible(true);
                    } else {
                        showError("Invalid username or password. Please try again.");
                        passwordField.setText("");
                        shake(loginButton);
                    }
                } catch (Exception e) {
                    showError("Login error: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private boolean authenticate(String username, String password) {
        String sql = "SELECT COUNT(*) FROM admins WHERE username=? AND password=? AND is_active=1";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            boolean ok = rs.next() && rs.getInt(1) > 0;
            if (ok) {
                // Update last_login
                PreparedStatement upd = DatabaseUtil.getConnection()
                    .prepareStatement("UPDATE admins SET last_login=datetime('now') WHERE username=?");
                upd.setString(1, username);
                upd.executeUpdate();
                upd.close();
                DatabaseUtil.logAction("LOGIN", username, "Successful login");
            }
            return ok;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------
    private void showError(String msg) {
        errorLabel.setText("⚠  " + msg);
    }

    /** Shake animation for failed login */
    private void shake(Component c) {
        Point orig = c.getLocation();
        int[] offsets = {-8, 8, -6, 6, -4, 4, -2, 2, 0};
        Timer t = new Timer(30, null);
        int[] idx = {0};
        t.addActionListener(e -> {
            if (idx[0] < offsets.length) {
                c.setLocation(orig.x + offsets[idx[0]++], orig.y);
            } else {
                c.setLocation(orig);
                ((Timer)e.getSource()).stop();
            }
        });
        t.start();
    }

    private void startGlowAnimation() {
        glowTimer = new Timer(40, e -> {
            glowAlpha += glowGrowing ? 0.02f : -0.02f;
            if (glowAlpha >= 1f) { glowAlpha = 1f; glowGrowing = false; }
            if (glowAlpha <= 0f) { glowAlpha = 0f; glowGrowing = true;  }
            repaint();
        });
        glowTimer.start();
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(ThemeConstants.TEXT_SECONDARY);
        return l;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setFont(ThemeConstants.FONT_BODY);
                    g2.setColor(ThemeConstants.TEXT_MUTED);
                    Insets ins = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(placeholder, ins.left, (getHeight()-fm.getHeight())/2 + fm.getAscent());
                }
            }
        };
        f.setFont(ThemeConstants.FONT_BODY);
        f.setForeground(ThemeConstants.TEXT_PRIMARY);
        f.setBackground(Color.WHITE);
        f.setBorder(makeBorder(false));
        addFocusBorder(f);
        return f;
    }

    private javax.swing.border.Border makeBorder(boolean focused) {
        Color c = focused ? ThemeConstants.BORDER_FOCUS : ThemeConstants.BORDER;
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(c, focused ? 2 : 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    private void addFocusBorder(JComponent c) {
        c.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { c.setBorder(makeBorder(true));  c.repaint(); }
            public void focusLost(FocusEvent e)   { c.setBorder(makeBorder(false)); c.repaint(); }
        });
    }
}
