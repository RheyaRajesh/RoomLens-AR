package com.roomlensar.ui;

import com.roomlensar.config.AppConfig;
import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JFrame {
    public SplashScreen() {
        setUndecorated(true);
        setSize(500, 300);
        setLocationRelativeTo(null);
        setBackground(new Color(0,0,0,240));

        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D)g;
                g2.setColor(Color.BLACK);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(AppConfig.get().getAccentColor());
                g2.setStroke(new BasicStroke(3));
                g2.drawRect(10,10,getWidth()-20,getHeight()-20);
            }
        };
        p.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);

        JLabel title = new JLabel("RoomLens AR");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(AppConfig.get().getAccentColor());
        gbc.gridx = 0; gbc.gridy = 0;
        p.add(title, gbc);

        JLabel tag = new JLabel("See your space before you place it");
        tag.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        tag.setForeground(AppConfig.get().getAccentColor().brighter());
        gbc.gridy = 1;
        p.add(tag, gbc);

        add(p);
    }
}