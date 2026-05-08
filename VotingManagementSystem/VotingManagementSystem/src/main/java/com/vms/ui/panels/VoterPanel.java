package com.vms.ui.panels;

import com.vms.model.Voter;
import com.vms.service.VoterService;
import com.vms.ui.components.*;
import com.vms.util.ThemeConstants;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class VoterPanel extends JPanel {
    private final VoterService voterService = new VoterService();
    private JTable table;
    private DefaultTableModel tableModel;
    private StyledTextField searchField;
    private List<Voter> voters;

    // Form fields
    private StyledTextField fName, fEmail, fPhone, fDob, fAddress;
    private JDialog formDialog;

    public VoterPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(ThemeConstants.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
        loadData();
    }

    private void buildUI() {
        // Top toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        searchField = new StyledTextField("🔍  Search voters by name, email, or code...", 30);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
        toolbar.add(searchField, BorderLayout.CENTER);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);
        StyledButton addBtn = new StyledButton("+ Register Voter", StyledButton.Style.PRIMARY);
        StyledButton refreshBtn = new StyledButton("↻ Refresh", StyledButton.Style.OUTLINE);
        addBtn.addActionListener(e -> showVoterForm(null));
        refreshBtn.addActionListener(e -> loadData());
        btnGroup.add(refreshBtn);
        btnGroup.add(addBtn);
        toolbar.add(btnGroup, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Voter Code", "Full Name", "Email", "Phone", "Date of Birth", "Status", "Voted", "Actions"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 8; }
        };
        table = new JTable(tableModel);
        styleTable();

        // Action column renderer/editor
        table.getColumnModel().getColumn(8).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(8).setCellEditor(new ActionEditor());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(ThemeConstants.BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        // Wrap in card
        JPanel card = createCard();
        card.add(scroll, BorderLayout.CENTER);

        // Summary bar
        JLabel summaryLabel = new JLabel();
        summaryLabel.setFont(ThemeConstants.FONT_SMALL);
        summaryLabel.setForeground(ThemeConstants.TEXT_SECONDARY);
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        card.add(summaryLabel, BorderLayout.SOUTH);
        card.putClientProperty("summary", summaryLabel);

        add(card, BorderLayout.CENTER);
    }

    private void styleTable() {
        table.setFont(ThemeConstants.FONT_BODY);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(ThemeConstants.BORDER);
        table.setBackground(Color.WHITE);
        table.setForeground(ThemeConstants.TEXT_PRIMARY);
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(ThemeConstants.FONT_TABLE_HDR);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(ThemeConstants.TEXT_SECONDARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeConstants.BORDER));
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);

        // Column widths
        int[] widths = {50, 90, 160, 200, 110, 110, 80, 60, 120};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Status column renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = new JLabel(String.valueOf(val));
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                boolean active = "Active".equals(val);
                lbl.setBackground(sel ? new Color(239,246,255) : Color.WHITE);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                // Badge inner
                return new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8)) {{
                    setOpaque(true);
                    setBackground(sel ? new Color(239,246,255) : Color.WHITE);
                    JLabel badge = new JLabel(active ? "Active" : "Inactive") {{
                        setOpaque(true);
                        setBackground(active ? new Color(220,252,231) : new Color(254,226,226));
                        setForeground(active ? new Color(22,163,74) : new Color(220,38,38));
                        setFont(new Font("Segoe UI", Font.BOLD, 11));
                        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
                    }};
                    add(badge);
                }};
            }
        });

        // Voted column
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                boolean voted = Boolean.TRUE.equals(val) || "Yes".equals(val);
                JLabel lbl = new JLabel(voted ? "✔" : "✗");
                lbl.setHorizontalAlignment(CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
                lbl.setForeground(voted ? ThemeConstants.SUCCESS : ThemeConstants.DANGER);
                lbl.setOpaque(true);
                lbl.setBackground(sel ? new Color(239,246,255) : Color.WHITE);
                return lbl;
            }
        });
    }

    private void loadData() {
        SwingWorker<List<Voter>, Void> w = new SwingWorker<>() {
            protected List<Voter> doInBackground() throws Exception {
                return voterService.getAllVoters();
            }
            protected void done() {
                try { voters = get(); populateTable(voters); } catch (Exception e) { showError(e.getMessage()); }
            }
        };
        w.execute();
    }

    private void doSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) { populateTable(voters); return; }
        SwingWorker<List<Voter>, Void> w = new SwingWorker<>() {
            protected List<Voter> doInBackground() throws Exception { return voterService.searchVoters(kw); }
            protected void done() {
                try { populateTable(get()); } catch (Exception e) { showError(e.getMessage()); }
            }
        };
        w.execute();
    }

    private void populateTable(List<Voter> list) {
        tableModel.setRowCount(0);
        if (list == null) return;
        for (Voter v : list) {
            tableModel.addRow(new Object[]{
                v.getVoterId(), v.getVoterCode(), v.getFullName(), v.getEmail(),
                v.getPhone(), v.getDob(), v.isActive() ? "Active" : "Inactive",
                v.isHasVoted() ? "Yes" : "No", v.getVoterId()
            });
        }
    }

    private void showVoterForm(Voter voter) {
        formDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            voter == null ? "Register New Voter" : "Edit Voter", true);
        formDialog.setSize(480, 520);
        formDialog.setLocationRelativeTo(this);
        formDialog.setLayout(new BorderLayout());

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;

        fName    = new StyledTextField("Full Name");
        fEmail   = new StyledTextField("Email Address");
        fPhone   = new StyledTextField("Phone (10 digits)");
        fDob     = new StyledTextField("Date of Birth (YYYY-MM-DD)");
        fAddress = new StyledTextField("Address");

        if (voter != null) {
            fName.setText(voter.getFullName());
            fEmail.setText(voter.getEmail());
            fPhone.setText(voter.getPhone());
            fDob.setText(voter.getDob());
            fAddress.setText(voter.getAddress());
        }

        Object[][] fields = {{"Full Name *", fName}, {"Email *", fEmail},
            {"Phone", fPhone}, {"Date of Birth", fDob}, {"Address", fAddress}};

        int row = 0;
        for (Object[] f : fields) {
            gbc.gridy = row++;
            gbc.gridx = 0;
            JLabel lbl = new JLabel((String)f[0]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(ThemeConstants.TEXT_SECONDARY);
            content.add(lbl, gbc);
            gbc.gridy = row++;
            content.add((Component)f[1], gbc);
        }

        formDialog.add(content, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        btnPanel.setBackground(new Color(248,250,252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1,0,0,0,ThemeConstants.BORDER));
        StyledButton cancelBtn = new StyledButton("Cancel", StyledButton.Style.OUTLINE);
        StyledButton saveBtn   = new StyledButton(voter == null ? "Register" : "Update", StyledButton.Style.PRIMARY);
        cancelBtn.addActionListener(e -> formDialog.dispose());
        saveBtn.addActionListener(e -> saveVoter(voter));
        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        formDialog.add(btnPanel, BorderLayout.SOUTH);

        formDialog.setVisible(true);
    }

    private void saveVoter(Voter existing) {
        try {
            Voter v = existing != null ? existing : new Voter();
            v.setFullName(fName.getText().trim());
            v.setEmail(fEmail.getText().trim());
            v.setPhone(fPhone.getText().trim());
            v.setDob(fDob.getText().trim());
            v.setAddress(fAddress.getText().trim());
            v.setActive(true);

            if (existing == null) {
                voterService.registerVoter(v);
                showSuccess("Voter registered successfully!");
            } else {
                voterService.updateVoter(v);
                showSuccess("Voter updated successfully!");
            }
            formDialog.dispose();
            loadData();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteVoter(int voterId) {
        int r = JOptionPane.showConfirmDialog(this, "Delete this voter permanently?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            try { voterService.deleteVoter(voterId); loadData(); }
            catch (Exception e) { showError(e.getMessage()); }
        }
    }

    private Voter findVoterById(int id) {
        if (voters == null) return null;
        return voters.stream().filter(v -> v.getVoterId() == id).findFirst().orElse(null);
    }

    // Action column components
    class ActionRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 6));
            p.setBackground(sel ? new Color(239,246,255) : Color.WHITE);
            JButton edit = makeSmallBtn("Edit", ThemeConstants.PRIMARY);
            JButton del  = makeSmallBtn("Delete", ThemeConstants.DANGER);
            p.add(edit); p.add(del);
            return p;
        }
    }

    class ActionEditor extends DefaultCellEditor {
        private JPanel panel;
        private int editId;
        ActionEditor() {
            super(new JCheckBox());
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 6));
            panel.setBackground(Color.WHITE);
        }
        @Override
        public Component getTableCellEditorComponent(JTable t, Object val, boolean sel, int r, int c) {
            editId = (int) val;
            panel.removeAll();
            JButton edit = makeSmallBtn("Edit", ThemeConstants.PRIMARY);
            JButton del  = makeSmallBtn("Delete", ThemeConstants.DANGER);
            edit.addActionListener(e -> { stopCellEditing(); showVoterForm(findVoterById(editId)); });
            del.addActionListener(e  -> { stopCellEditing(); deleteVoter(editId); });
            panel.add(edit); panel.add(del);
            return panel;
        }
        @Override public Object getCellEditorValue() { return editId; }
    }

    private JButton makeSmallBtn(String text, Color c) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(c);
        btn.setBackground(new Color(c.getRed(), c.getGreen(), c.getBlue(), 20));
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
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),14,14));
                g2.setColor(ThemeConstants.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0.5,0.5,getWidth()-1,getHeight()-1,14,14));
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        return card;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
