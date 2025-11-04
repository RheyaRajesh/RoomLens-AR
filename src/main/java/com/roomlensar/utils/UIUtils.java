package com.roomlensar.utils;

import com.roomlensar.config.AppConfig;
import javax.swing.*;
import java.awt.*;

public class UIUtils {
    public static void applyNeonStyle(JComponent c) {
        c.setForeground(AppConfig.get().getAccentColor());
        c.setBackground(Color.BLACK);
        c.setFont(new Font(AppConfig.get().fontName, Font.PLAIN, AppConfig.get().fontSize));
    }

    public static JButton neonButton(String text) {
        JButton b = new JButton(text);
        applyNeonStyle(b);
        b.setBorder(BorderFactory.createLineBorder(AppConfig.get().getAccentColor(),1));
        b.setFocusPainted(false);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBorder(BorderFactory.createLineBorder(AppConfig.get().getAccentColor().brighter(),2));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBorder(BorderFactory.createLineBorder(AppConfig.get().getAccentColor(),1));
            }
        });
        return b;
    }
}