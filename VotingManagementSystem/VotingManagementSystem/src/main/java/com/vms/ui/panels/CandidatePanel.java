package com.vms.ui.panels;

import com.vms.dao.CandidateDAO;
import com.vms.dao.ElectionDAO;
import com.vms.model.Candidate;
import com.vms.model.Election;
import com.vms.ui.components.*;
import com.vms.util.ThemeConstants;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class CandidatePanel extends JPanel {
    private final CandidateDAO candidateDAO = new CandidateDAO();
    private final ElectionDAO electionDAO   = new ElectionDAO();
    private JTable table;
    private DefaultTableModel model;
    private List<Candidate> candidates;
    private JComboBox<String> filterCombo;
    private List<Election> elections;

    public CandidatePanel() {
        setLayout(new BorderLayout());
        setBackground(ThemeConstants.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        buildUI();
        loadElections();
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new BorderLayout(12,0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0,0,16,0));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(new JLabel("Filter by Election:") {{
            setFont(ThemeConstants.FONT_BODY);
            setForeground(ThemeConstants.TEXT_SECONDARY);
        }});
        filterCombo = new JComboBox<>(new String[]{"All Elections"});
        filterCombo.setFont(ThemeConstants.FONT_BODY);
        filterCombo.setPreferredSize(new Dimension(220, 36));
        filterCombo.addActionListener(e -> applyFilter());
        left.add(filterCombo);
        toolbar.add(left, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        btns.setOpaque(false);
        StyledButton addBtn  = new StyledButton("+ Add Candidate", StyledButton.Style.PRIMARY);
        StyledButton refresh = new StyledButton("↻ Refresh", StyledButton.Style.OUTLINE);
        addBtn.addActionListener(e -> showForm(null));
        refresh.addActionListener(e -> loadData());
        btns.add(refresh); btns.add(addBtn);
        toolbar.add(btns, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"ID", "Election", "Full Name", "Party", "Symbol", "Bio", "Votes", "Actions"};
        model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return c == 7; } };
        table = new JTable(model);
        styleTable();
        table.getColumnModel().getColumn(7).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ActionEditor());

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
        JPanel card = createCard();
        card.add(sp);
        add(card, BorderLayout.CENTER);
    }

    private void styleTable() {
        table.setFont(ThemeConstants.FONT_BODY);
        table.setRowHeight(42);
        table.setShowVerticalLines(false);
        table.setGridColor(ThemeConstants.BORDER);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(239,246,255));
        table.setIntercellSpacing(new Dimension(0,0));

        JTableHeader hdr = table.getTableHeader();
        hdr.setFont(ThemeConstants.FONT_TABLE_HDR);
        hdr.setBackground(new Color(248,250,252));
        hdr.setForeground(ThemeConstants.TEXT_SECONDARY);
        hdr.setPreferredSize(new Dimension(0,42));
        hdr.setReorderingAllowed(false);

        int[] w = {40,160,160,140,70,200,60,120};
        for (int i=0;i<w.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        // Vote count badge
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER,0,9));
                p.setBackground(s ? new Color(239,246,255) : Color.WHITE);
                JLabel badge = new JLabel(String.valueOf(v));
                badge.setFont(new Font("Segoe UI",Font.BOLD,12));
                badge.setForeground(new Color(37,99,235));
                badge.setBackground(new Color(219,234,254));
                badge.setOpaque(true);
                badge.setBorder(BorderFactory.createEmptyBorder(3,12,3,12));
                p.add(badge);
                return p;
            }
        });
    }

    private void loadElections() {
        SwingWorker<List<Election>,Void> w = new SwingWorker<>() {
            protected List<Election> doInBackground() throws Exception { return electionDAO.getAllElections(); }
            protected void done() {
                try {
                    elections = get();
                    filterCombo.removeAllItems();
                    filterCombo.addItem("All Elections");
                    for (Election e : elections) filterCombo.addItem(e.getElectionId() + ": " + e.getTitle());
                    loadData();
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void loadData() {
        SwingWorker<List<Candidate>,Void> w = new SwingWorker<>() {
            protected List<Candidate> doInBackground() throws Exception { return candidateDAO.getAllCandidates(); }
            protected void done() {
                try { candidates = get(); populateTable(candidates); } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void applyFilter() {
        int idx = filterCombo.getSelectedIndex();
        if (idx <= 0) { populateTable(candidates); return; }
        if (elections == null || idx-1 >= elections.size()) return;
        int eid = elections.get(idx-1).getElectionId();
        SwingWorker<List<Candidate>,Void> w = new SwingWorker<>() {
            protected List<Candidate> doInBackground() throws Exception { return candidateDAO.getCandidatesByElection(eid); }
            protected void done() { try { populateTable(get()); } catch (Exception e) { e.printStackTrace(); } }
        };
        w.execute();
    }

    private void populateTable(List<Candidate> list) {
        model.setRowCount(0);
        if (list == null) return;
        for (Candidate c : list) {
            String elName = elections == null ? String.valueOf(c.getElectionId()) :
                elections.stream().filter(e -> e.getElectionId() == c.getElectionId())
                    .map(Election::getTitle).findFirst().orElse("?");
            model.addRow(new Object[]{c.getCandidateId(), elName, c.getFullName(), c.getParty(),
                c.getSymbol(), c.getBio(), c.getVoteCount(), c.getCandidateId()});
        }
    }

    private void showForm(Candidate candidate) {
        JDialog dlg = new JDialog((Frame)SwingUtilities.getWindowAncestor(this),
            candidate == null ? "Add Candidate" : "Edit Candidate", true);
        dlg.setSize(480, 480);
        dlg.setLocationRelativeTo(this);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(24,28,16,28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5,0,5,0);
        gbc.gridwidth = 2; gbc.weightx = 1.0;

        JComboBox<String> cbElection = new JComboBox<>();
        cbElection.setFont(ThemeConstants.FONT_BODY);
        cbElection.setPreferredSize(new Dimension(0,38));
        if (elections != null) elections.forEach(e -> cbElection.addItem(e.getElectionId() + ": " + e.getTitle()));

        StyledTextField fName   = new StyledTextField("Full Name");
        StyledTextField fParty  = new StyledTextField("Party Name");
        StyledTextField fSymbol = new StyledTextField("Symbol (e.g., Sun, Lotus)");
        StyledTextField fBio    = new StyledTextField("Short Biography");

        if (candidate != null) {
            fName.setText(candidate.getFullName());
            fParty.setText(candidate.getParty());
            fSymbol.setText(candidate.getSymbol());
            fBio.setText(candidate.getBio());
        }

        Object[][] rows = {{"Election *", cbElection}, {"Full Name *", fName},
            {"Party *", fParty}, {"Symbol", fSymbol}, {"Bio", fBio}};
        int row = 0;
        for (Object[] f : rows) {
            gbc.gridy = row++;
            JLabel lbl = new JLabel((String)f[0]);
            lbl.setFont(new Font("Segoe UI",Font.BOLD,12));
            lbl.setForeground(ThemeConstants.TEXT_SECONDARY);
            content.add(lbl, gbc);
            gbc.gridy = row++;
            content.add((Component)f[1], gbc);
        }
        dlg.add(content, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,12));
        btnPanel.setBackground(new Color(248,250,252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1,0,0,0,ThemeConstants.BORDER));
        StyledButton cancel = new StyledButton("Cancel", StyledButton.Style.OUTLINE);
        StyledButton save   = new StyledButton(candidate == null ? "Add Candidate" : "Update", StyledButton.Style.PRIMARY);
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            try {
                Candidate c = candidate != null ? candidate : new Candidate();
                String sel = (String)cbElection.getSelectedItem();
                if (sel == null) throw new Exception("Select an election.");
                c.setElectionId(Integer.parseInt(sel.split(":")[0].trim()));
                c.setFullName(fName.getText().trim());
                c.setParty(fParty.getText().trim());
                c.setSymbol(fSymbol.getText().trim());
                c.setBio(fBio.getText().trim());
                if (c.getFullName().isEmpty()) throw new Exception("Name is required.");
                if (candidate == null) candidateDAO.addCandidate(c);
                else candidateDAO.updateCandidate(c);
                dlg.dispose();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnPanel.add(cancel); btnPanel.add(save);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    class ActionRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER,4,8));
            p.setBackground(s ? new Color(239,246,255) : Color.WHITE);
            p.add(makeBtn("Edit", ThemeConstants.PRIMARY));
            p.add(makeBtn("Delete", ThemeConstants.DANGER));
            return p;
        }
    }

    class ActionEditor extends DefaultCellEditor {
        private JPanel panel; private int cid;
        ActionEditor() { super(new JCheckBox()); panel = new JPanel(new FlowLayout(FlowLayout.CENTER,4,8)); panel.setBackground(Color.WHITE); }
        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            cid = (int)v; panel.removeAll();
            JButton ed = makeBtn("Edit", ThemeConstants.PRIMARY);
            JButton dl = makeBtn("Delete", ThemeConstants.DANGER);
            ed.addActionListener(e -> { stopCellEditing(); showForm(findById(cid)); });
            dl.addActionListener(e -> { stopCellEditing(); delete(cid); });
            panel.add(ed); panel.add(dl); return panel;
        }
        @Override public Object getCellEditorValue() { return cid; }
    }

    private void delete(int id) {
        int r = JOptionPane.showConfirmDialog(this, "Delete this candidate?", "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            try { candidateDAO.deleteCandidate(id); loadData(); }
            catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
        }
    }

    private Candidate findById(int id) {
        return candidates == null ? null : candidates.stream().filter(c -> c.getCandidateId() == id).findFirst().orElse(null);
    }

    private JButton makeBtn(String text, Color c) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI",Font.BOLD,11));
        btn.setForeground(c);
        btn.setBackground(new Color(c.getRed(),c.getGreen(),c.getBlue(),20));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(c.getRed(),c.getGreen(),c.getBlue(),80),1,true),
            BorderFactory.createEmptyBorder(3,10,3,10)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createCard() {
        JPanel card = new JPanel(new BorderLayout()) {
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
        return card;
    }
}
