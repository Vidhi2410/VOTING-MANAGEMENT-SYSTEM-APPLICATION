package com.vms.ui.panels;

import com.vms.model.Candidate;
import com.vms.model.Election;
import com.vms.service.VotingService;
import com.vms.ui.components.*;
import com.vms.util.ThemeConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class CastVotePanel extends JPanel {
    private final VotingService votingService = new VotingService();
    private StyledTextField voterCodeField;
    private JComboBox<String> electionCombo;
    private JPanel candidatesPanel;
    private JScrollPane candidateScroll;
    private List<Election> elections;
    private List<Candidate> candidates;
    private int selectedCandidateId = -1;
    private JButton castBtn;
    private JLabel statusLabel;

    public CastVotePanel() {
        setLayout(new BorderLayout());
        setBackground(ThemeConstants.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        buildUI();
        loadElections();
    }

    private void buildUI() {
        // Two-column layout
        JPanel wrapper = new JPanel(new GridLayout(1, 2, 20, 0));
        wrapper.setOpaque(false);

        // Left: Voter verification + election selection
        wrapper.add(buildLeftPanel());

        // Right: Candidates
        wrapper.add(buildRightPanel());

        add(wrapper, BorderLayout.CENTER);

        // Bottom status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusBar.setOpaque(false);
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusLabel.setForeground(ThemeConstants.TEXT_SECONDARY);
        statusBar.add(statusLabel);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel buildLeftPanel() {
        JPanel card = createCard("Step 1: Voter & Election Details");

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridwidth = 1;

        // Voter code
        gbc.gridy = 0;
        fields.add(makeLabel("Voter Code *"), gbc);
        gbc.gridy = 1;
        voterCodeField = new StyledTextField("e.g. VTR001");
        fields.add(voterCodeField, gbc);

        // Verify button
        gbc.gridy = 2;
        StyledButton verifyBtn = new StyledButton("Verify Voter", StyledButton.Style.OUTLINE);
        verifyBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        verifyBtn.addActionListener(e -> verifyVoter());
        fields.add(verifyBtn, gbc);

        // Separator
        gbc.gridy = 3;
        JSeparator sep = new JSeparator();
        sep.setForeground(ThemeConstants.BORDER);
        fields.add(sep, gbc);

        // Election
        gbc.gridy = 4;
        fields.add(makeLabel("Select Election *"), gbc);
        gbc.gridy = 5;
        electionCombo = new JComboBox<>(new String[]{"-- Select an Election --"});
        electionCombo.setFont(ThemeConstants.FONT_BODY);
        electionCombo.setPreferredSize(new Dimension(0, 38));
        electionCombo.addActionListener(e -> loadCandidates());
        fields.add(electionCombo, gbc);

        // Voter info panel
        gbc.gridy = 6;
        JPanel infoBox = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(239,246,255));
                g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),10,10));
            }
        };
        infoBox.setOpaque(false);
        infoBox.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        infoBox.setPreferredSize(new Dimension(0, 90));
        JLabel infoLbl = new JLabel("<html><b>Verify your voter code above</b><br>"
            + "<font color='#64748B'>Your name and details will appear here after verification.</font></html>");
        infoLbl.setFont(ThemeConstants.FONT_SMALL);
        infoBox.add(infoLbl, BorderLayout.CENTER);
        infoBox.putClientProperty("label", infoLbl);
        card.putClientProperty("infoBox", infoBox);
        fields.add(infoBox, gbc);

        card.add(fields, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRightPanel() {
        JPanel card = createCard("Step 2: Select Your Candidate");

        candidatesPanel = new JPanel();
        candidatesPanel.setLayout(new BoxLayout(candidatesPanel, BoxLayout.Y_AXIS));
        candidatesPanel.setBackground(new Color(248,250,252));

        JLabel placeholder = new JLabel("<html><center><br><br>"
            + "<b style='font-size:14px;color:#94A3B8'>No candidates loaded yet</b><br>"
            + "<span style='color:#94A3B8'>Select an election to see candidates</span>"
            + "</center></html>");
        placeholder.setHorizontalAlignment(SwingConstants.CENTER);
        candidatesPanel.add(placeholder);

        candidateScroll = new JScrollPane(candidatesPanel);
        candidateScroll.setBorder(BorderFactory.createLineBorder(ThemeConstants.BORDER,1,true));
        candidateScroll.getViewport().setBackground(new Color(248,250,252));
        card.add(candidateScroll, BorderLayout.CENTER);

        // Cast Vote button
        castBtn = new JButton("Cast My Vote") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!isEnabled()) {
                    g2.setColor(new Color(226,232,240));
                } else {
                    GradientPaint gp = new GradientPaint(0,0,ThemeConstants.PRIMARY,getWidth(),0,ThemeConstants.SECONDARY);
                    g2.setPaint(gp);
                }
                g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),10,10));
                g2.setFont(new Font("Segoe UI",Font.BOLD,15));
                g2.setColor(isEnabled() ? Color.WHITE : ThemeConstants.TEXT_MUTED);
                FontMetrics fm = g2.getFontMetrics();
                String txt = getText();
                g2.drawString(txt,(getWidth()-fm.stringWidth(txt))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        castBtn.setPreferredSize(new Dimension(0, 50));
        castBtn.setFocusPainted(false);
        castBtn.setBorderPainted(false);
        castBtn.setContentAreaFilled(false);
        castBtn.setEnabled(false);
        castBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        castBtn.addActionListener(e -> castVote());

        JPanel castPanel = new JPanel(new BorderLayout());
        castPanel.setOpaque(false);
        castPanel.setBorder(BorderFactory.createEmptyBorder(12,0,0,0));
        castPanel.add(castBtn, BorderLayout.CENTER);
        card.add(castPanel, BorderLayout.SOUTH);

        return card;
    }

    private void verifyVoter() {
        String code = voterCodeField.getText().trim();
        if (code.isEmpty()) { showStatus("Please enter a voter code.", ThemeConstants.DANGER); return; }
        try {
            com.vms.model.Voter voter = votingService.getActiveElections() != null ?
                new com.vms.dao.VoterDAO().getVoterByCode(code) : null;
            // simplified — just check code exists
            voter = new com.vms.dao.VoterDAO().getVoterByCode(code);
            if (voter == null) { showStatus("Voter not found. Please check the code.", ThemeConstants.DANGER); return; }
            showStatus("✓ Voter verified: " + voter.getFullName(), ThemeConstants.SUCCESS);
        } catch (Exception e) {
            showStatus("Error: " + e.getMessage(), ThemeConstants.DANGER);
        }
    }

    private void loadElections() {
        SwingWorker<List<Election>,Void> w = new SwingWorker<>() {
            protected List<Election> doInBackground() throws Exception { return votingService.getActiveElections(); }
            protected void done() {
                try {
                    elections = get();
                    electionCombo.removeAllItems();
                    electionCombo.addItem("-- Select an Election --");
                    for (Election e : elections) electionCombo.addItem(e.getElectionId()+": "+e.getTitle());
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void loadCandidates() {
        int idx = electionCombo.getSelectedIndex();
        if (idx <= 0 || elections == null || idx-1 >= elections.size()) return;
        int eid = elections.get(idx-1).getElectionId();
        SwingWorker<List<Candidate>,Void> w = new SwingWorker<>() {
            protected List<Candidate> doInBackground() throws Exception { return votingService.getCandidatesForElection(eid); }
            protected void done() {
                try { candidates = get(); renderCandidateCards(candidates); } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void renderCandidateCards(List<Candidate> list) {
        candidatesPanel.removeAll();
        candidatesPanel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        selectedCandidateId = -1;
        castBtn.setEnabled(false);

        if (list == null || list.isEmpty()) {
            JLabel empty = new JLabel("<html><center><b>No candidates for this election</b></center></html>");
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            empty.setFont(ThemeConstants.FONT_BODY);
            empty.setForeground(ThemeConstants.TEXT_MUTED);
            candidatesPanel.add(empty);
            candidatesPanel.revalidate();
            candidatesPanel.repaint();
            return;
        }

        ButtonGroup bg = new ButtonGroup();
        for (Candidate c : list) {
            JPanel cCard = new JPanel(new BorderLayout(12,0)) {
                boolean hovered = false;
                boolean selected = false;

                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    Color bg2 = selected ? new Color(239,246,255) : hovered ? new Color(248,250,252) : Color.WHITE;
                    g2.setColor(bg2);
                    g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),12,12));
                    g2.setColor(selected ? ThemeConstants.PRIMARY : ThemeConstants.BORDER);
                    g2.setStroke(new BasicStroke(selected ? 2f : 1f));
                    g2.draw(new RoundRectangle2D.Double(1,1,getWidth()-2,getHeight()-2,12,12));
                    g2.dispose();
                }
            };
            cCard.setOpaque(false);
            cCard.setBorder(BorderFactory.createEmptyBorder(14,16,14,16));
            cCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
            cCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // Avatar
            JPanel avatar = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D)g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(ThemeConstants.PRIMARY);
                    g2.fillOval(0,0,44,44);
                    g2.setFont(new Font("Segoe UI",Font.BOLD,18));
                    g2.setColor(Color.WHITE);
                    String initial = c.getFullName().substring(0,1).toUpperCase();
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(initial,(44-fm.stringWidth(initial))/2,(44+fm.getAscent()-fm.getDescent())/2);
                }
            };
            avatar.setPreferredSize(new Dimension(44,44));
            avatar.setOpaque(false);
            cCard.add(avatar, BorderLayout.WEST);

            // Info
            JPanel info = new JPanel(new GridLayout(2,1,0,2));
            info.setOpaque(false);
            JLabel name = new JLabel(c.getFullName());
            name.setFont(new Font("Segoe UI",Font.BOLD,14));
            name.setForeground(ThemeConstants.TEXT_PRIMARY);
            JLabel party = new JLabel(c.getParty() + (c.getSymbol()!=null&&!c.getSymbol().isEmpty()?" · "+c.getSymbol():""));
            party.setFont(ThemeConstants.FONT_SMALL);
            party.setForeground(ThemeConstants.TEXT_SECONDARY);
            info.add(name); info.add(party);
            cCard.add(info, BorderLayout.CENTER);

            // Radio button
            JRadioButton radio = new JRadioButton();
            radio.setOpaque(false);
            bg.add(radio);
            cCard.add(radio, BorderLayout.EAST);

            cCard.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    radio.setSelected(true);
                    selectedCandidateId = c.getCandidateId();
                    castBtn.setEnabled(true);
                    // Repaint all cards
                    for (Component comp : candidatesPanel.getComponents()) {
                        if (comp instanceof JPanel) comp.repaint();
                    }
                }
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    try { var f = cCard.getClass().getDeclaredField("hovered"); f.setAccessible(true); f.set(cCard,true); cCard.repaint(); } catch(Exception ex) {}
                }
                public void mouseExited(java.awt.event.MouseEvent e) {
                    try { var f = cCard.getClass().getDeclaredField("hovered"); f.setAccessible(true); f.set(cCard,false); cCard.repaint(); } catch(Exception ex) {}
                }
            });
            radio.addActionListener(e -> {
                selectedCandidateId = c.getCandidateId();
                castBtn.setEnabled(true);
            });

            candidatesPanel.add(cCard);
            candidatesPanel.add(Box.createVerticalStrut(8));
        }
        candidatesPanel.add(Box.createVerticalGlue());
        candidatesPanel.revalidate();
        candidatesPanel.repaint();
    }

    private void castVote() {
        String code = voterCodeField.getText().trim();
        if (code.isEmpty())             { showStatus("Enter voter code.", ThemeConstants.DANGER); return; }
        if (electionCombo.getSelectedIndex() <= 0) { showStatus("Select election.", ThemeConstants.DANGER); return; }
        if (selectedCandidateId < 0)    { showStatus("Select a candidate.", ThemeConstants.DANGER); return; }

        int idx = electionCombo.getSelectedIndex() - 1;
        int eid = elections.get(idx).getElectionId();

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Confirm Your Vote</b><br><br>You are about to cast your vote.<br>This action cannot be undone.<br><br>Continue?</html>",
            "Confirm Vote", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        SwingWorker<Boolean,Void> w = new SwingWorker<>() {
            protected Boolean doInBackground() throws Exception { return votingService.castVote(code, eid, selectedCandidateId); }
            protected void done() {
                try {
                    if (get()) {
                        showStatus("✓ Vote cast successfully! Thank you for voting.", ThemeConstants.SUCCESS);
                        JOptionPane.showMessageDialog(CastVotePanel.this,
                            "<html><center><b style='font-size:16px'>✓ Vote Recorded!</b><br><br>"
                            + "Your vote has been securely recorded.<br>"
                            + "Thank you for participating in democracy!</center></html>",
                            "Vote Successful", JOptionPane.INFORMATION_MESSAGE);
                        resetForm();
                    }
                } catch (Exception e) {
                    showStatus("✗ " + e.getMessage(), ThemeConstants.DANGER);
                    JOptionPane.showMessageDialog(CastVotePanel.this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        w.execute();
    }

    private void resetForm() {
        voterCodeField.setText("");
        electionCombo.setSelectedIndex(0);
        candidatesPanel.removeAll();
        candidatesPanel.revalidate();
        candidatesPanel.repaint();
        selectedCandidateId = -1;
        castBtn.setEnabled(false);
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI",Font.BOLD,12));
        lbl.setForeground(ThemeConstants.TEXT_SECONDARY);
        return lbl;
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout(0,12)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),14,14));
                g2.setColor(ThemeConstants.BORDER);
                g2.draw(new RoundRectangle2D.Double(0.5,0.5,getWidth()-1,getHeight()-1,14,14));
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI",Font.BOLD,15));
        titleLbl.setForeground(ThemeConstants.TEXT_PRIMARY);
        header.add(titleLbl, BorderLayout.WEST);
        // Blue top bar
        JPanel topBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setColor(ThemeConstants.PRIMARY);
                g2.fillRoundRect(0,0,40,4,2,2);
            }
        };
        topBar.setPreferredSize(new Dimension(0,8));
        topBar.setOpaque(false);
        card.add(topBar, BorderLayout.NORTH);
        card.add(header, BorderLayout.BEFORE_FIRST_LINE);
        // Re-layout
        card.setLayout(new BorderLayout(0,12));
        JPanel top = new JPanel(new BorderLayout(0,8));
        top.setOpaque(false);
        JPanel accentBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setColor(ThemeConstants.PRIMARY);
                g2.fillRoundRect(0,0,40,4,2,2);
            }
        };
        accentBar.setPreferredSize(new Dimension(0,6));
        accentBar.setOpaque(false);
        top.add(accentBar, BorderLayout.NORTH);
        top.add(titleLbl, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);
        return card;
    }
}
