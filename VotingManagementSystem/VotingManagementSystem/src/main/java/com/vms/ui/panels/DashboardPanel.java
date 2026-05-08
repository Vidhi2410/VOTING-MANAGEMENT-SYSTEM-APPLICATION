package com.vms.ui.panels;

import com.vms.service.VotingService;
import com.vms.ui.components.StatCard;
import com.vms.util.ThemeConstants;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel {
    private final VotingService votingService = new VotingService();
    private StatCard[] statCards;
    private JTable recentTable;
    private DefaultTableModel recentModel;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(ThemeConstants.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 6, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        String[][] cardDefs = {
            {"Total Voters",    "0", "PRIMARY",  "👥"},
            {"Votes Cast",      "0", "SUCCESS",  "✔"},
            {"Elections",       "0", "SECONDARY","🗳"},
            {"Active Now",      "0", "WARNING",  "⚡"},
            {"Candidates",      "0", "INFO",     "👤"},
            {"Turnout %",       "0%","DANGER",   "📈"}
        };

        statCards = new StatCard[cardDefs.length];
        for (int i = 0; i < cardDefs.length; i++) {
            Color c = switch (cardDefs[i][2]) {
                case "PRIMARY"   -> ThemeConstants.PRIMARY;
                case "SUCCESS"   -> ThemeConstants.SUCCESS;
                case "SECONDARY" -> ThemeConstants.SECONDARY;
                case "WARNING"   -> ThemeConstants.WARNING;
                case "INFO"      -> ThemeConstants.INFO;
                default          -> ThemeConstants.DANGER;
            };
            statCards[i] = new StatCard(cardDefs[i][0], cardDefs[i][1], c, cardDefs[i][3]);
            statsRow.add(statCards[i]);
        }
        wrapper.add(statsRow);
        wrapper.add(Box.createVerticalStrut(24));

        // Middle row: chart + recent activity
        JPanel midRow = new JPanel(new GridLayout(1, 2, 16, 0));
        midRow.setOpaque(false);

        midRow.add(buildVoterTurnoutChart());
        midRow.add(buildRecentActivityPanel());
        wrapper.add(midRow);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildVoterTurnoutChart() {
        JPanel card = createCard("Voter Turnout Overview");
        card.setLayout(new BorderLayout());

        JPanel chartArea = new JPanel() {
            int voted = 0, total = 0;

            public void setData(int v, int t) { this.voted = v; this.total = t; repaint(); }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth(), h = getHeight();
                int cx = w / 2, cy = h / 2 - 10;
                int r = Math.min(cx, cy) - 30;

                double pct = total > 0 ? (double) voted / total : 0;
                double angle = pct * 360.0;

                // Background arc
                g2.setColor(new Color(226,232,240));
                g2.setStroke(new BasicStroke(22, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(cx - r, cy - r, r*2, r*2, 90, -360);

                // Voted arc
                if (angle > 0) {
                    GradientPaint gp = new GradientPaint(cx-r, cy-r, ThemeConstants.PRIMARY, cx+r, cy+r, ThemeConstants.SECONDARY);
                    g2.setPaint(gp);
                    g2.drawArc(cx - r, cy - r, r*2, r*2, 90, (int) -angle);
                }

                // Center text
                g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
                g2.setColor(ThemeConstants.TEXT_PRIMARY);
                String pctStr = String.format("%d%%", (int)(pct * 100));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(pctStr, cx - fm.stringWidth(pctStr)/2, cy + 12);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.setColor(ThemeConstants.TEXT_SECONDARY);
                String sub = voted + " / " + total + " voted";
                fm = g2.getFontMetrics();
                g2.drawString(sub, cx - fm.stringWidth(sub)/2, cy + 32);

                // Legend
                drawLegend(g2, cx - 60, h - 28, ThemeConstants.PRIMARY, "Voted");
                drawLegend(g2, cx + 20, h - 28, new Color(226,232,240), "Not Voted");
            }

            private void drawLegend(Graphics2D g2, int x, int y, Color c, String lbl) {
                g2.setColor(c);
                g2.fillRoundRect(x, y - 10, 12, 12, 4, 4);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.setColor(ThemeConstants.TEXT_SECONDARY);
                g2.drawString(lbl, x + 16, y);
            }
        };
        chartArea.setOpaque(false);
        chartArea.setPreferredSize(new Dimension(0, 260));

        // Store reference for updating
        card.putClientProperty("chart", chartArea);
        card.add(chartArea, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRecentActivityPanel() {
        JPanel card = createCard("Recent Voting Activity");
        card.setLayout(new BorderLayout(0, 12));

        String[] cols = {"#", "Voter", "Candidate", "Election", "Time"};
        recentModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        recentTable = new JTable(recentModel);
        styleTable(recentTable);
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(30);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        recentTable.getColumnModel().getColumn(4).setPreferredWidth(90);

        JScrollPane sp = new JScrollPane(recentTable);
        sp.setBorder(BorderFactory.createLineBorder(ThemeConstants.BORDER, 1, true));
        sp.getViewport().setBackground(Color.WHITE);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(ThemeConstants.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth()-1, getHeight()-1, 14, 14));
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        card.setLayout(new BorderLayout(0, 12));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLbl.setForeground(ThemeConstants.TEXT_PRIMARY);
        card.add(titleLbl, BorderLayout.NORTH);
        return card;
    }

    private void styleTable(JTable table) {
        table.setFont(ThemeConstants.FONT_SMALL);
        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setGridColor(ThemeConstants.BORDER);
        table.setBackground(Color.WHITE);
        table.setForeground(ThemeConstants.TEXT_PRIMARY);
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setSelectionForeground(ThemeConstants.TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(ThemeConstants.FONT_TABLE_HDR);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(ThemeConstants.TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0,0,1,0,ThemeConstants.BORDER));
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);
    }

    private void loadData() {
        SwingWorker<Map<String,Integer>, Void> worker = new SwingWorker<>() {
            @Override
            protected Map<String,Integer> doInBackground() throws Exception {
                return votingService.getDashboardStats();
            }
            @Override
            protected void done() {
                try {
                    Map<String,Integer> stats = get();
                    int total  = stats.getOrDefault("totalVoters", 0);
                    int voted  = stats.getOrDefault("votedCount", 0);
                    int pct    = total > 0 ? (voted * 100 / total) : 0;

                    statCards[0].setValue(String.valueOf(total));
                    statCards[1].setValue(String.valueOf(voted));
                    statCards[2].setValue(String.valueOf(stats.getOrDefault("totalElections",0)));
                    statCards[3].setValue(String.valueOf(stats.getOrDefault("activeElections",0)));
                    statCards[4].setValue(String.valueOf(stats.getOrDefault("totalCandidates",0)));
                    statCards[5].setValue(pct + "%");

                    for (StatCard sc : statCards) sc.repaint();

                    // Update donut chart
                    // (chart updates via repaint with loaded data stored in parent)
                    loadRecentActivity();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadRecentActivity() throws Exception {
        recentModel.setRowCount(0);
        List<Map<String,Object>> rows = votingService.getRecentActivity(10);
        int i = 1;
        for (Map<String,Object> row : rows) {
            String time = String.valueOf(row.get("time"));
            if (time.length() > 16) time = time.substring(0, 16);
            recentModel.addRow(new Object[]{i++, row.get("voter"), row.get("candidate"),
                row.get("election"), time});
        }
    }
}
