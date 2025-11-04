package com.roomlensar.ui;

import com.roomlensar.models.Furniture;
import com.roomlensar.models.Project;
import com.roomlensar.utils.*;
import javax.swing.*;
import java.awt.*;

public class CatalogPanel extends JPanel {
    private Project project;
    private CanvasPanel canvas;

    public CatalogPanel(Project project) {
        this.project = project;
        setBackground(Color.BLACK);
        setLayout(new GridLayout(0,1,10,10));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        addItem("Sofa", Assets.SOFA, 6,3,3);
        addItem("Table", Assets.TABLE, 4,4,2.5);
        addItem("Bed", Assets.BED, 6.5,5,2);
        addItem("Chair", Assets.CHAIR, 2,2,3);
        addItem("Shelf", Assets.SHELF, 5,1.5,6);
    }

    private void addItem(String name, String icon, double w, double d, double h) {
        JButton btn = UIUtils.neonButton(name);
        btn.setIcon(new ImageIcon(ImageUtils.fromBase64(icon).getScaledInstance(40,40,Image.SCALE_SMOOTH)));
        btn.addActionListener(e -> {
            Furniture f = new Furniture(name, icon, w, d, h);
            if (canvas != null) {
                canvas.setGhost(f);  
            }
        });
        add(btn);
    }

    public void setCanvas(CanvasPanel c) { this.canvas = c; }
    public void refresh() { repaint(); }
}