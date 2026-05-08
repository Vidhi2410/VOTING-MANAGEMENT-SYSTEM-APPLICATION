package com.vms.ui.components;

import com.vms.util.ThemeConstants;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class StatCard extends JPanel {
    private String label;
    private String value;
    private Color accentColor;
    private String icon;

    public StatCard(String label, String value, Color accentColor, String icon) {
        this.label = label;
        this.value = value;
        this.accentColor = accentColor;
        this.icon = icon;
        setOpaque(false);
        setPreferredSize(new Dimension(180, 110));
    }

    public void setValue(String value) {
        this.value = value;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Card background
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 14, 14));

        // Left accent bar
        g2.setColor(accentColor);
        g2.fill(new RoundRectangle2D.Double(0, 0, 5, h, 4, 4));

        // Border
        g2.setColor(ThemeConstants.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 14, 14));

        // Icon circle
        int cx = w - 45, cy = 30;
        g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 25));
        g2.fillOval(cx - 18, cy - 18, 36, 36);
        g2.setColor(accentColor);
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(icon, cx - fm.stringWidth(icon)/2, cy + fm.getAscent()/2 - 2);

        // Value
        g2.setFont(new Font("Segoe UI", Font.BOLD, 30));
        g2.setColor(ThemeConstants.TEXT_PRIMARY);
        g2.drawString(value, 18, 55);

        // Label
        g2.setFont(ThemeConstants.FONT_SMALL);
        g2.setColor(ThemeConstants.TEXT_SECONDARY);
        g2.drawString(label, 18, 78);

        g2.dispose();
    }
}
