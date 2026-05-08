package com.vms.ui.panels;

import com.vms.dao.ElectionDAO;
import com.vms.model.Election;
import com.vms.ui.components.*;
import com.vms.util.ThemeConstants;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class ElectionPanel extends JPanel {
    private final ElectionDAO electionDAO = new ElectionDAO();
    private JTable table;
    private DefaultTableModel model;
    private List<Election> elections;

    public ElectionPanel() {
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

        JLabel title = new JLabel("Manage Elections");
        title.setFont(ThemeConstants.FONT_SUBTITLE);
        title.setForeground(ThemeConstants.TEXT_SECONDARY);
        toolbar.add(title, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        StyledButton addBtn     = new StyledButton("+ New Election", StyledButton.Style.PRIMARY);
        StyledButton refreshBtn = new StyledButton("↻ Refresh", StyledButton.Style.OUTLINE);
        addBtn.addActionListener(e -> showForm(null));
        refreshBtn.addActionListener(e -> loadData());
        btns.add(refreshBtn);
        btns.add(addBtn);
        toolbar.add(btns, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"ID", "Title", "Description", "Start Date", "End Date", "Status", "Created By", "Actions"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 7; }
        };
        table = new JTable(model);
        styleTable();
        table.getColumnModel().getColumn(7).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ActionEditor());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel card = createCard();
        card.add(scroll);
        add(card, BorderLayout.CENTER);
    }

    private void styleTable() {
        table.setFont(ThemeConstants.FONT_BODY);
        table.setRowHeight(42);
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

        int[] widths = {40, 200, 220, 100, 100, 90, 90, 130};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Status badge renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                String status = String.valueOf(val);
                Color bg, fg;
                switch (status) {
                    case "Active"    -> { bg = new Color(220,252,231); fg = new Color(22,163,74); }
                    case "Completed" -> { bg = new Color(226,232,240); fg = new Color(71,85,105); }
                    default          -> { bg = new Color(255,247,237); fg = new Color(234,88,12); }
                }
                JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8)) {{
                    setOpaque(true);
                    setBackground(sel ? new Color(239,246,255) : Color.WHITE);
                }};
                JLabel badge = new JLabel(status) {{
                    setOpaque(true);
                    setBackground(bg);
                    setForeground(fg);
                    setFont(new Font("Segoe UI", Font.BOLD, 11));
                    setBorder(BorderFactory.createEmptyBorder(3, 12, 3, 12));
                }};
                p.add(badge);
                return p;
            }
        });
    }

    private void loadData() {
        SwingWorker<List<Election>, Void> w = new SwingWorker<>() {
            protected List<Election> doInBackground() throws Exception { return electionDAO.getAllElections(); }
            protected void done() {
                try { elections = get(); populateTable(elections); } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void populateTable(List<Election> list) {
        model.setRowCount(0);
        for (Election e : list) {
            model.addRow(new Object[]{e.getElectionId(), e.getTitle(), e.getDescription(),
                e.getStartDate(), e.getEndDate(), e.getStatus(), e.getCreatedBy(), e.getElectionId()});
        }
    }

    private void showForm(Election election) {
        JDialog dlg = new JDialog((Frame)SwingUtilities.getWindowAncestor(this),
            election == null ? "New Election" : "Edit Election", true);
        dlg.setSize(500, 460);
        dlg.setLocationRelativeTo(this);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;

        StyledTextField fTitle = new StyledTextField("Election Title");
        StyledTextField fDesc  = new StyledTextField("Description");
        StyledTextField fStart = new StyledTextField("Start Date (YYYY-MM-DD)");
        StyledTextField fEnd   = new StyledTextField("End Date (YYYY-MM-DD)");
        String[] statuses = {"Upcoming", "Active", "Completed"};
        JComboBox<String> cbStatus = new JComboBox<>(statuses);
        cbStatus.setFont(ThemeConstants.FONT_BODY);
        cbStatus.setPreferredSize(new Dimension(0, 38));

        if (election != null) {
            fTitle.setText(election.getTitle());
            fDesc.setText(election.getDescription());
            fStart.setText(election.getStartDate());
            fEnd.setText(election.getEndDate());
            cbStatus.setSelectedItem(election.getStatus());
        }

        Object[][] rows = {{"Title *", fTitle}, {"Description", fDesc}, {"Start Date *", fStart},
                           {"End Date *", fEnd}, {"Status *", cbStatus}};
        int row = 0;
        for (Object[] f : rows) {
            gbc.gridy = row++;
            JLabel lbl = new JLabel((String)f[0]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setForeground(ThemeConstants.TEXT_SECONDARY);
            content.add(lbl, gbc);
            gbc.gridy = row++;
            content.add((Component)f[1], gbc);
        }
        dlg.add(content, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        btnPanel.setBackground(new Color(248,250,252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1,0,0,0,ThemeConstants.BORDER));
        StyledButton cancel = new StyledButton("Cancel", StyledButton.Style.OUTLINE);
        StyledButton save   = new StyledButton(election == null ? "Create Election" : "Update", StyledButton.Style.PRIMARY);
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            try {
                Election el = election != null ? election : new Election();
                el.setTitle(fTitle.getText().trim());
                el.setDescription(fDesc.getText().trim());
                el.setStartDate(fStart.getText().trim());
                el.setEndDate(fEnd.getText().trim());
                el.setStatus((String)cbStatus.getSelectedItem());
                if (el.getTitle().isEmpty()) throw new Exception("Title is required.");
                if (election == null) electionDAO.addElection(el);
                else electionDAO.updateElection(el);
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
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 8));
            p.setBackground(s ? new Color(239,246,255) : Color.WHITE);
            p.add(makeBtn("Edit", ThemeConstants.PRIMARY));
            p.add(makeBtn("Delete", ThemeConstants.DANGER));
            return p;
        }
    }

    class ActionEditor extends DefaultCellEditor {
        private JPanel panel; private int eid;
        ActionEditor() {
            super(new JCheckBox());
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 8));
            panel.setBackground(Color.WHITE);
        }
        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            eid = (int)v; panel.removeAll();
            JButton ed = makeBtn("Edit", ThemeConstants.PRIMARY);
            JButton dl = makeBtn("Delete", ThemeConstants.DANGER);
            ed.addActionListener(e -> { stopCellEditing(); showForm(findById(eid)); });
            dl.addActionListener(e -> { stopCellEditing(); deleteElection(eid); });
            panel.add(ed); panel.add(dl); return panel;
        }
        @Override public Object getCellEditorValue() { return eid; }
    }

    private void deleteElection(int id) {
        int r = JOptionPane.showConfirmDialog(this, "Delete this election and all related data?",
            "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            try { electionDAO.deleteElection(id); loadData(); }
            catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        }
    }

    private Election findById(int id) {
        return elections == null ? null : elections.stream().filter(e -> e.getElectionId() == id).findFirst().orElse(null);
    }

    private JButton makeBtn(String text, Color c) {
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
                g2.draw(new RoundRectangle2D.Double(0.5,0.5,getWidth()-1,getHeight()-1,14,14));
            }
        };
        card.setOpaque(false);
        return card;
    }
}
