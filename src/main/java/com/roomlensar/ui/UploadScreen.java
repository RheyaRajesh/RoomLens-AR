package com.roomlensar.ui;

import com.roomlensar.config.AppConfig;
import com.roomlensar.models.Room;
import com.roomlensar.utils.UIUtils;
import javax.swing.*;
import java.awt.*;
import java.io.File;

public class UploadScreen extends JFrame {
    private JTextField len, wid, hei;
    private JComboBox<String> unit;
    private File imgFile;

    public UploadScreen() {
        setTitle("RoomLens AR - Upload Room");
        setSize(600,400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.BLACK);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel t = new JLabel("Upload Room Image");
        UIUtils.applyNeonStyle(t);
        t.setFont(t.getFont().deriveFont(24f));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        p.add(t, gbc);

        JButton up = UIUtils.neonButton("Choose Image");
        gbc.gridy = 1; gbc.gridwidth = 1;
        p.add(up, gbc);

        JLabel path = new JLabel("No file selected");
        path.setForeground(AppConfig.get().getAccentColor());
        gbc.gridx = 1;
        p.add(path, gbc);

        up.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                imgFile = fc.getSelectedFile();
                path.setText(imgFile.getName());
            }
        });

        len = new JTextField("10"); wid = new JTextField("12"); hei = new JTextField("9");
        unit = new JComboBox<>(new String[]{"ft","m"});

        String[] labs = {"Length","Width","Height","Unit"};
        JComponent[] fields = {len,wid,hei,unit};

        for (int i = 0; i < labs.length; i++) {
            JLabel l = new JLabel(labs[i]);
            UIUtils.applyNeonStyle(l);
            gbc.gridx = 0; gbc.gridy = 2+i;
            p.add(l, gbc);
            gbc.gridx = 1;
            p.add(fields[i], gbc);
            UIUtils.applyNeonStyle((JComponent)fields[i]);
        }

        JButton start = UIUtils.neonButton("Start Designing");
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        p.add(start, gbc);

        start.addActionListener(e -> {
            if (imgFile == null) {
                JOptionPane.showMessageDialog(this, "Please upload an image.");
                return;
            }
            double l = Double.parseDouble(len.getText());
            double w = Double.parseDouble(wid.getText());
            double h = Double.parseDouble(hei.getText());
            Room room = new Room(imgFile.getPath(), l, w, h);
            room.unit = (String)unit.getSelectedItem();

            dispose();
            new WorkspaceScreen(room).setVisible(true);
        });

        add(new JScrollPane(p));
    }
}