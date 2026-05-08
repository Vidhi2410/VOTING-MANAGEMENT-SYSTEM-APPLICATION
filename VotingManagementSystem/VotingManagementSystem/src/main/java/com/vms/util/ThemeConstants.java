package com.vms.util;

import java.awt.*;

public class ThemeConstants {
    // Primary palette
    public static final Color PRIMARY        = new Color(37, 99, 235);    // Royal Blue
    public static final Color PRIMARY_LIGHT  = new Color(96, 165, 250);
    public static final Color PRIMARY_DARK   = new Color(29, 78, 216);
    public static final Color SECONDARY      = new Color(139, 92, 246);   // Violet

    // Status colors
    public static final Color SUCCESS        = new Color(34, 197, 94);
    public static final Color WARNING        = new Color(245, 158, 11);
    public static final Color DANGER         = new Color(239, 68, 68);
    public static final Color INFO           = new Color(6, 182, 212);

    // Backgrounds
    public static final Color BG_DARK        = new Color(15, 23, 42);
    public static final Color BG_CARD        = new Color(30, 41, 59);
    public static final Color BG_SIDEBAR     = new Color(15, 23, 42);
    public static final Color BG_CONTENT     = new Color(241, 245, 249);
    public static final Color BG_WHITE       = Color.WHITE;
    public static final Color BG_HOVER       = new Color(248, 250, 252);

    // Text
    public static final Color TEXT_PRIMARY   = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    public static final Color TEXT_MUTED     = new Color(148, 163, 184);
    public static final Color TEXT_WHITE     = Color.WHITE;
    public static final Color TEXT_LIGHT     = new Color(203, 213, 225);

    // Borders
    public static final Color BORDER         = new Color(226, 232, 240);
    public static final Color BORDER_FOCUS   = new Color(147, 197, 253);

    // Chart colors
    public static final Color[] CHART_COLORS = {
        new Color(37, 99, 235),
        new Color(139, 92, 246),
        new Color(34, 197, 94),
        new Color(245, 158, 11),
        new Color(239, 68, 68),
        new Color(6, 182, 212),
        new Color(236, 72, 153),
        new Color(16, 185, 129)
    };

    // Fonts
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TABLE_HDR  = new Font("Segoe UI", Font.BOLD, 13);

    private ThemeConstants() {}
}
