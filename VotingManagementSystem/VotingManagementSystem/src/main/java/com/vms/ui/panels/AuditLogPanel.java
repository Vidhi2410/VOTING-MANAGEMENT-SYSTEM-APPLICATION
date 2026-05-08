package com.vms.ui.panels;

import com.vms.util.DatabaseUtil;
import com.vms.util.ThemeConstants;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.util.*;
import java.util.List;

public class AuditLogPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public AuditLogPanel() {
        setLayout(new BorderLayout());
        setBackground(ThemeConstants.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        searchField = new JTextField(25);
        searchField.setFont(ThemeConstants.FONT_BODY);
        searchField.setPreferredSize(new Dimension(300, 38));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ThemeConstants.BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(new JLabel("Search: ") {{ setFont(ThemeConstants.FONT_BODY); setForeground(ThemeConstants.TEXT_SECONDARY); }});
        left.add(searchField);
        toolbar.add(left, BorderLayout.WEST);

        JButton refreshBtn = new JButton("↻ Refresh");
        refreshBtn.setFont(ThemeConstants.FONT_BUTTON);
        refreshBtn.setForeground(ThemeConstants.PRIMARY);
        refreshBtn.setBackground(new Color(239, 246, 255));
        refreshBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ThemeConstants.BORDER_FOCUS, 1, true),
            BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(e -> loadData());
        toolbar.add(refreshBtn, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"#", "Action", "Performed By", "Details", "Timestamp"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(model);
        table.setFont(ThemeConstants.FONT_BODY);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(ThemeConstants.BORDER);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader hdr = table.getTableHeader();
        hdr.setFont(ThemeConstants.FONT_TABLE_HDR);
        hdr.setBackground(new Color(248, 250, 252));
        hdr.setForeground(ThemeConstants.TEXT_SECONDARY);
        hdr.setPreferredSize(new Dimension(0, 42));
        hdr.setReorderingAllowed(false);

        int[] widths = {50, 160, 130, 300, 160};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Action badge renderer
        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                String action = String.valueOf(v);
                Color bg, fg;
                if (action.contains("VOTE")) { bg = new Color(220,252,231); fg = new Color(22,163,74); }
                else if (action.contains("DELETE")) { bg = new Color(254,226,226); fg = new Color(220,38,38); }
                else if (action.contains("REGISTER") || action.contains("ADD")) { bg = new Color(219,234,254); fg = new Color(37,99,235); }
                else { bg = new Color(255,247,237); fg = new Color(234,88,12); }
                JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,12,8));
                p.setBackground(s ? new Color(239,246,255) : Color.WHITE);
                JLabel badge = new JLabel(action);
                badge.setBackground(bg); badge.setForeground(fg);
                badge.setFont(new Font("Segoe UI",Font.BOLD,11));
                badge.setOpaque(true);
                badge.setBorder(BorderFactory.createEmptyBorder(3,10,3,10));
                p.add(badge);
                return p;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);

        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),14,14));
                g2.setColor(ThemeConstants.BORDER);
                g2.draw(new RoundRectangle2D.Double(0.5,0.5,getWidth()-1,getHeight()-1,14,14));
            }
        };
        card.setOpaque(false);
        card.add(sp);
        add(card, BorderLayout.CENTER);
    }

    private void loadData() {
        SwingWorker<List<Object[]>, Void> w = new SwingWorker<>() {
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> rows = new ArrayList<>();
                String sql = "SELECT log_id,action,performed_by,details,logged_at FROM audit_log ORDER BY log_id DESC LIMIT 200";
                try (Statement s = DatabaseUtil.getConnection().createStatement(); ResultSet rs = s.executeQuery(sql)) {
                    while (rs.next()) {
                        rows.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)});
                    }
                }
                return rows;
            }
            protected void done() {
                try {
                    model.setRowCount(0);
                    List<Object[]> rows = get();
                    for (int i = 0; i < rows.size(); i++) {
                        Object[] r = rows.get(i);
                        model.addRow(new Object[]{i+1, r[1], r[2], r[3], r[4]});
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }
}
