package com.vms;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;
import javax.swing.JWindow;

import com.vms.util.ThemeConstants;

public class SplashScreen extends JWindow {

    public SplashScreen() {
        setSize(520, 320);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                g2.setColor(ThemeConstants.BG_DARK);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));

                GradientPaint gp = new GradientPaint(0, 0, ThemeConstants.PRIMARY, getWidth(), 0, ThemeConstants.SECONDARY);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), 5);

                int cx = getWidth() / 2, cy = 110;

                g2.setColor(ThemeConstants.PRIMARY.darker());
                g2.fillOval(cx - 42, cy - 42, 84, 84);

                g2.setColor(ThemeConstants.PRIMARY);
                g2.fillOval(cx - 36, cy - 36, 72, 72);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRect(cx - 16, cy - 12, 32, 24);

                g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
                g2.drawString("Voting Management System", 60, cy + 70);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.setColor(new Color(180, 180, 200));
                g2.drawString("Secure • Transparent • Democratic", 100, cy + 95);
            }
        };

        panel.setOpaque(false);
        setContentPane(panel);
    }
}
