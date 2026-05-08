package com.vms;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.vms.ui.LoginFrame;
import com.vms.util.DatabaseUtil;

public class Main {
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // UI tweaks
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ProgressBar.arc", 6);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 8);
        UIManager.put("TabbedPane.tabHeight", 38);

        SwingUtilities.invokeLater(() -> {

            SplashScreen splash = new SplashScreen();

            //FIXED
            splash.setVisible(true);

            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    DatabaseUtil.initialize();

                    SwingUtilities.invokeLater(() -> {
                        splash.dispose();
                        new LoginFrame().setVisible(true);
                    });

                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        splash.dispose();
                        JOptionPane.showMessageDialog(null,
                                "Database initialization failed:\n" + ex.getMessage(),
                                "Startup Error",
                                JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    });
                }
            }).start();
        });
    }
}