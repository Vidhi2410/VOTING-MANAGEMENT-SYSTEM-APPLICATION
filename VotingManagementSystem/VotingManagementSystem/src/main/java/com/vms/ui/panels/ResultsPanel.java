package com.vms.ui.panels;

import com.vms.dao.ElectionDAO;
import com.vms.model.Election;
import com.vms.service.VotingService;
import com.vms.ui.components.StyledButton;
import com.vms.util.ThemeConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Map;

public class ResultsPanel extends JPanel {
    private final VotingService votingService = new VotingService();
    private final ElectionDAO electionDAO     = new ElectionDAO();
    private JComboBox<String> electionCombo;
    private List<Election> elections;
    private List<Map<String,Object>> results;
    private JPanel chartPanel;
    private JPanel statsPanel;

    public ResultsPanel() {
        setLayout(new BorderLayout(0,16));
        setBackground(ThemeConstants.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        buildUI();
        loadElections();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        header.setOpaque(false);
        header.add(new JLabel("Election:") {{ setFont(ThemeConstants.FONT_BODY); setForeground(ThemeConstants.TEXT_SECONDARY); }});
        electionCombo = new JComboBox<>(new String[]{"-- Select Election --"});
        electionCombo.setFont(ThemeConstants.FONT_BODY);
        electionCombo.setPreferredSize(new Dimension(300, 38));
        electionCombo.addActionListener(e -> loadResults());
        header.add(electionCombo);
        StyledButton refreshBtn = new StyledButton("↻ Refresh", StyledButton.Style.OUTLINE);
        refreshBtn.addActionListener(e -> loadResults());
        header.add(refreshBtn);
        add(header, BorderLayout.NORTH);

        // Main content
        JPanel content = new JPanel(new GridLayout(1, 2, 20, 0));
        content.setOpaque(false);

        // Chart
        chartPanel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),14,14));
                g2.setColor(ThemeConstants.BORDER);
                g2.draw(new RoundRectangle2D.Double(0.5,0.5,getWidth()-1,getHeight()-1,14,14));

                if (results == null || results.isEmpty()) {
                    g2.setFont(new Font("Segoe UI",Font.PLAIN,14));
                    g2.setColor(ThemeConstants.TEXT_MUTED);
                    String msg = "Select an election to view results";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(msg,(getWidth()-fm.stringWidth(msg))/2, getHeight()/2);
                    return;
                }

                drawBarChart(g2, getWidth(), getHeight());
            }
        };
        chartPanel.setOpaque(false);
        chartPanel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        // Stats panel
        statsPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),14,14));
                g2.setColor(ThemeConstants.BORDER);
                g2.draw(new RoundRectangle2D.Double(0.5,0.5,getWidth()-1,getHeight()-1,14,14));
                drawResultsTable(g2, getWidth(), getHeight());
            }
        };
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        content.add(chartPanel);
        content.add(statsPanel);
        add(content, BorderLayout.CENTER);
    }

    private void drawBarChart(Graphics2D g2, int w, int h) {
        if (results == null || results.isEmpty()) return;

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Title
        g2.setFont(new Font("Segoe UI",Font.BOLD,15));
        g2.setColor(ThemeConstants.TEXT_PRIMARY);
        g2.drawString("Vote Distribution", 20, 36);

        int chartX = 20, chartY = 60;
        int chartW = w - 40, chartH = h - 100;
        int maxVotes = results.stream().mapToInt(r -> (int)r.get("votes")).max().orElse(1);
        if (maxVotes == 0) maxVotes = 1;

        int barW = Math.max(30, (chartW - 40) / results.size() - 20);
        int spacing = (chartW - barW * results.size()) / (results.size() + 1);

        for (int i = 0; i < results.size(); i++) {
            Map<String,Object> r = results.get(i);
            int votes = (int)r.get("votes");
            double pct = (double)r.get("percentage");

            int barH = (int)((double)votes / maxVotes * (chartH - 60));
            int x = chartX + spacing + i * (barW + spacing);
            int y = chartY + chartH - 60 - barH;

            Color c = ThemeConstants.CHART_COLORS[i % ThemeConstants.CHART_COLORS.length];

            // Bar with gradient
            GradientPaint gp = new GradientPaint(x, y, c, x, y+barH, c.darker());
            g2.setPaint(gp);
            if (barH > 0) g2.fill(new RoundRectangle2D.Double(x, y, barW, barH, 6, 6));

            // Vote count on top
            g2.setFont(new Font("Segoe UI",Font.BOLD,12));
            g2.setColor(ThemeConstants.TEXT_PRIMARY);
            String vStr = String.valueOf(votes);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(vStr, x + (barW-fm.stringWidth(vStr))/2, y-6);

            // Percentage
            g2.setFont(new Font("Segoe UI",Font.PLAIN,11));
            g2.setColor(ThemeConstants.TEXT_SECONDARY);
            String pStr = String.format("%.1f%%", pct);
            g2.drawString(pStr, x + (barW-fm.stringWidth(pStr))/2, y+barH+16);

            // Name
            g2.setFont(new Font("Segoe UI",Font.BOLD,11));
            g2.setColor(ThemeConstants.TEXT_SECONDARY);
            String name = (String)r.get("name");
            if (name.length() > 10) name = name.substring(0,10)+"..";
            g2.drawString(name, x + (barW-fm.stringWidth(name))/2, y+barH+32);
        }

        // Baseline
        g2.setColor(ThemeConstants.BORDER);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(chartX, chartY+chartH-60, chartX+chartW, chartY+chartH-60);
    }

    private void drawResultsTable(Graphics2D g2, int w, int h) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setFont(new Font("Segoe UI",Font.BOLD,15));
        g2.setColor(ThemeConstants.TEXT_PRIMARY);
        g2.drawString("Detailed Results", 20, 36);

        if (results == null || results.isEmpty()) {
            g2.setFont(new Font("Segoe UI",Font.PLAIN,13));
            g2.setColor(ThemeConstants.TEXT_MUTED);
            g2.drawString("No results to display", 20, 70);
            return;
        }

        int y = 65;
        int[] totVotes = {0};
        results.forEach(r -> totVotes[0] += (int)r.get("votes"));

        // Header
        g2.setFont(new Font("Segoe UI",Font.BOLD,12));
        g2.setColor(ThemeConstants.TEXT_SECONDARY);
        g2.drawString("Rank", 20, y);
        g2.drawString("Candidate", 70, y);
        g2.drawString("Party", 240, y);
        g2.drawString("Votes", w-100, y);
        g2.drawString("%", w-40, y);
        y += 6;

        g2.setColor(ThemeConstants.BORDER);
        g2.drawLine(20, y, w-20, y);
        y += 20;

        for (int i = 0; i < results.size(); i++) {
            Map<String,Object> r = results.get(i);
            int votes = (int)r.get("votes");
            double pct = (double)r.get("percentage");
            Color c = ThemeConstants.CHART_COLORS[i % ThemeConstants.CHART_COLORS.length];

            // Row background for top 1
            if (i == 0 && votes > 0) {
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 15));
                g2.fillRoundRect(12, y-16, w-24, 36, 8, 8);
            }

            // Rank circle
            g2.setColor(c);
            g2.fillOval(20, y-13, 24, 24);
            g2.setFont(new Font("Segoe UI",Font.BOLD,11));
            g2.setColor(Color.WHITE);
            String rank = String.valueOf(i+1);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(rank, 20+(24-fm.stringWidth(rank))/2, y+4);

            g2.setFont(new Font("Segoe UI",Font.BOLD,13));
            g2.setColor(i==0&&votes>0 ? c.darker() : ThemeConstants.TEXT_PRIMARY);
            g2.drawString((String)r.get("name"), 54, y+4);

            g2.setFont(new Font("Segoe UI",Font.PLAIN,12));
            g2.setColor(ThemeConstants.TEXT_SECONDARY);
            g2.drawString((String)r.get("party"), 240, y+4);

            g2.setFont(new Font("Segoe UI",Font.BOLD,13));
            g2.setColor(ThemeConstants.TEXT_PRIMARY);
            g2.drawString(String.valueOf(votes), w-100, y+4);

            g2.setFont(new Font("Segoe UI",Font.PLAIN,12));
            g2.setColor(ThemeConstants.TEXT_SECONDARY);
            g2.drawString(String.format("%.1f%%", pct), w-40, y+4);

            // Progress bar
            g2.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),40));
            g2.fillRoundRect(54, y+8, (int)((w-164)*pct/100), 4, 2, 2);
            g2.setColor(c);
            g2.fillRoundRect(54, y+8, Math.max(4,(int)((w-164)*pct/100)), 4, 2, 2);

            y += 50;
            if (y > h - 30) break;
        }

        // Total
        g2.setColor(ThemeConstants.BORDER);
        g2.drawLine(20, y, w-20, y);
        y += 16;
        g2.setFont(new Font("Segoe UI",Font.BOLD,13));
        g2.setColor(ThemeConstants.TEXT_PRIMARY);
        g2.drawString("Total Votes Cast:", 20, y+4);
        g2.drawString(String.valueOf(totVotes[0]), w-100, y+4);
    }

    private void loadElections() {
        SwingWorker<List<Election>,Void> w = new SwingWorker<>() {
            protected List<Election> doInBackground() throws Exception { return electionDAO.getAllElections(); }
            protected void done() {
                try {
                    elections = get();
                    electionCombo.removeAllItems();
                    electionCombo.addItem("-- Select Election --");
                    for (Election e : elections) electionCombo.addItem(e.getElectionId()+": "+e.getTitle());
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void loadResults() {
        int idx = electionCombo.getSelectedIndex();
        if (idx <= 0 || elections == null || idx-1 >= elections.size()) return;
        int eid = elections.get(idx-1).getElectionId();
        SwingWorker<List<Map<String,Object>>,Void> w = new SwingWorker<>() {
            protected List<Map<String,Object>> doInBackground() throws Exception { return votingService.getResults(eid); }
            protected void done() {
                try {
                    results = get();
                    chartPanel.repaint();
                    statsPanel.repaint();
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }
}
