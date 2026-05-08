package com.vms.ui.components;

import com.vms.util.ThemeConstants;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class StyledTextField extends JTextField {
    private String placeholder;
    private boolean focused = false;

    public StyledTextField(String placeholder, int columns) {
        super(columns);
        this.placeholder = placeholder;
        setFont(ThemeConstants.FONT_BODY);
        setForeground(ThemeConstants.TEXT_PRIMARY);
        setBackground(Color.WHITE);
        setBorder(createBorder(false));
        setPreferredSize(new Dimension(getPreferredSize().width, 38));

        addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { focused = true;  setBorder(createBorder(true));  repaint(); }
            public void focusLost(FocusEvent e)   { focused = false; setBorder(createBorder(false)); repaint(); }
        });
    }

    public StyledTextField(String placeholder) { this(placeholder, 20); }
    public StyledTextField() { this("", 20); }

    private Border createBorder(boolean focused) {
        Color borderColor = focused ? ThemeConstants.BORDER_FOCUS : ThemeConstants.BORDER;
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, focused ? 2 : 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ThemeConstants.TEXT_MUTED);
            g2.setFont(ThemeConstants.FONT_BODY);
            Insets ins = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, ins.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
    }
}
