package com.vms.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.vms.ui.panels.AuditLogPanel;
import com.vms.ui.panels.CandidatePanel;
import com.vms.ui.panels.CastVotePanel;
import com.vms.ui.panels.DashboardPanel;
import com.vms.ui.panels.ElectionPanel;
import com.vms.ui.panels.ResultsPanel;
import com.vms.ui.panels.VoterPanel;
import com.vms.util.ThemeConstants;

public class MainFrame extends JFrame {

    private JPanel sidebarPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private String currentPanel = "Dashboard";

    private JButton[] navButtons;
    private JPanel topBar;

    private final String[][] navItems = {
            {"Dashboard",   "⊞", "Dashboard"},
            {"Elections",   "🗳", "Elections"},
            {"Candidates",  "👤", "Candidates"},
            {"Voters",      "📋", "Voters"},
            {"Cast Vote",   "✔", "CastVote"},
            {"Results",     "📊", "Results"},
            {"Audit Log",   "🔍", "AuditLog"},
    };

    public MainFrame() {
        setTitle("Voting Management System");

        // ✅ FIXED (important)
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setSize(1280, 800);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        sidebarPanel = createSidebar();
        add(sidebarPanel, BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(ThemeConstants.BG_CONTENT);

        mainArea.add(createTopBar(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(ThemeConstants.BG_CONTENT);

        contentPanel.add(new DashboardPanel(), "Dashboard");
        contentPanel.add(new ElectionPanel(), "Elections");
        contentPanel.add(new CandidatePanel(), "Candidates");
        contentPanel.add(new VoterPanel(), "Voters");
        contentPanel.add(new CastVotePanel(), "CastVote");
        contentPanel.add(new ResultsPanel(), "Results");
        contentPanel.add(new AuditLogPanel(), "AuditLog");

        mainArea.add(contentPanel, BorderLayout.CENTER);
        add(mainArea, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "Dashboard");
    }

    // ================= SIDEBAR =================
    private JPanel createSidebar() {

        JPanel sidebar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0,
                        new Color(15, 23, 42),
                        0, getHeight(),
                        new Color(30, 41, 59));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(220, 0));

        // LOGO
        JLabel logo = new JLabel("  VoteSphere");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 10));
        sidebar.add(logo, BorderLayout.NORTH);

        // NAV
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setOpaque(false);

        navButtons = new JButton[navItems.length];

        for (int i = 0; i < navItems.length; i++) {
            String label = navItems[i][0];
            String icon = navItems[i][1];
            String key = navItems[i][2];

            JButton btn = createNavButton(label, icon);
            navButtons[i] = btn;

            btn.addActionListener(e -> {
                currentPanel = label;
                switchPanel(key, label);
                sidebar.repaint();
            });

            navPanel.add(btn);
        }

        sidebar.add(navPanel, BorderLayout.CENTER);
        return sidebar;
    }

    private JButton createNavButton(String label, String icon) {
        JButton btn = new JButton() {

            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;

                boolean active = currentPanel.equals(label);

                if (active) {
                    g2.setColor(new Color(37, 99, 235, 60));
                    g2.fill(new RoundRectangle2D.Double(5, 5,
                            getWidth() - 10, getHeight() - 10, 10, 10));

                    g2.setColor(new Color(37, 99, 235));
                    g2.fillRect(0, 8, 4, getHeight() - 16);
                }

                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                g2.setColor(active ? Color.WHITE : new Color(180, 180, 200));
                g2.drawString(icon, 20, getHeight() / 2 + 6);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                g2.drawString(label, 50, getHeight() / 2 + 5);
            }
        };

        btn.setPreferredSize(new Dimension(220, 45));
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return btn;
    }

    // ================= TOP BAR =================
    private JPanel createTopBar() {

        JPanel bar = new JPanel(new BorderLayout());
        bar.setPreferredSize(new Dimension(0, 60));
        bar.setBackground(Color.WHITE);

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setForeground(Color.RED);
        logoutBtn.setFocusPainted(false);

        // ✅ FIXED LOGOUT
        logoutBtn.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?",
                    "Logout",
                    JOptionPane.YES_NO_OPTION);

            if (r == JOptionPane.YES_OPTION) {
                SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
                dispose();
            }
        });

        right.add(logoutBtn);
        bar.add(right, BorderLayout.EAST);

        this.topBar = bar;

        return bar;
    }

    // ================= SWITCH =================
    private void switchPanel(String key, String title) {
        cardLayout.show(contentPanel, key);

        JLabel lbl = (JLabel) topBar.getComponent(0);
        if (lbl != null) lbl.setText(title);

        for (JButton b : navButtons) b.repaint();
    }
}