package com.vms.ui.components;

import com.vms.util.ThemeConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * A polished, animated button component.
 */
public class StyledButton extends JButton {
    public enum Style { PRIMARY, SUCCESS, DANGER, WARNING, OUTLINE, GHOST }

    private Style style;
    private boolean hovered = false;
    private boolean pressed = false;
    private Color bgColor, hoverColor, pressColor, textColor;
    private static final int ARC = 10;

    public StyledButton(String text, Style style) {
        super(text);
        this.style = style;
        applyStyle();
        setupListeners();
        setFont(ThemeConstants.FONT_BUTTON);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(getPreferredSize().width + 24, 38));
    }

    public StyledButton(String text) { this(text, Style.PRIMARY); }

    private void applyStyle() {
        switch (style) {
            case PRIMARY -> {
                bgColor    = ThemeConstants.PRIMARY;
                hoverColor = ThemeConstants.PRIMARY_DARK;
                pressColor = new Color(29, 65, 200);
                textColor  = Color.WHITE;
            }
            case SUCCESS -> {
                bgColor    = ThemeConstants.SUCCESS;
                hoverColor = new Color(22, 163, 74);
                pressColor = new Color(15, 118, 54);
                textColor  = Color.WHITE;
            }
            case DANGER -> {
                bgColor    = ThemeConstants.DANGER;
                hoverColor = new Color(220, 38, 38);
                pressColor = new Color(185, 28, 28);
                textColor  = Color.WHITE;
            }
            case WARNING -> {
                bgColor    = ThemeConstants.WARNING;
                hoverColor = new Color(217, 119, 6);
                pressColor = new Color(180, 85, 0);
                textColor  = Color.WHITE;
            }
            case OUTLINE -> {
                bgColor    = Color.WHITE;
                hoverColor = new Color(239, 246, 255);
                pressColor = new Color(219, 234, 254);
                textColor  = ThemeConstants.PRIMARY;
            }
            case GHOST -> {
                bgColor    = new Color(0,0,0,0);
                hoverColor = new Color(241, 245, 249);
                pressColor = new Color(226, 232, 240);
                textColor  = ThemeConstants.TEXT_SECONDARY;
            }
        }
        setForeground(textColor);
    }

    private void setupListeners() {
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e)  { hovered = true;  repaint(); }
            public void mouseExited(MouseEvent e)   { hovered = false; pressed = false; repaint(); }
            public void mousePressed(MouseEvent e)  { pressed = true;  repaint(); }
            public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg = pressed ? pressColor : hovered ? hoverColor : bgColor;
        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), ARC, ARC));

        // Outline border for OUTLINE style
        if (style == Style.OUTLINE) {
            g2.setColor(ThemeConstants.PRIMARY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0.75, 0.75, getWidth() - 1.5, getHeight() - 1.5, ARC, ARC));
        }

        g2.dispose();
        super.paintComponent(g);
    }

    public void setButtonStyle(Style style) {
        this.style = style;
        applyStyle();
        repaint();
    }
}
