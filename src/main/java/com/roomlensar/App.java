package com.roomlensar;

import com.roomlensar.ui.SplashScreen;
import com.roomlensar.ui.UploadScreen;
import javax.swing.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            new SplashScreen().setVisible(true);
            Timer t = new Timer(2500, e -> {
                ((Timer)e.getSource()).stop();
                new UploadScreen().setVisible(true);
            });
            t.setRepeats(false);
            t.start();
        });
    }
}