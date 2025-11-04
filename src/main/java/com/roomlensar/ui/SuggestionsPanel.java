package com.roomlensar.ui;

import com.roomlensar.config.AppConfig;
import com.roomlensar.models.Furniture;
import com.roomlensar.models.Project;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SuggestionsPanel extends JPanel {
    private JTextArea area;

    public SuggestionsPanel() {
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(0,120));
        setBorder(BorderFactory.createLineBorder(AppConfig.get().getAccentColor(),1));

        area = new JTextArea("Drag furniture from the left panel.");
        area.setForeground(AppConfig.get().getAccentColor());
        area.setBackground(Color.BLACK);
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN,13));
        add(new JScrollPane(area));
    }

    public void update(Project project) {
        StringBuilder sb = new StringBuilder();
        List<Furniture> items = project.furniture;
        if (items.isEmpty()) {
            sb.append("Tip: Start by placing a sofa or bed.\n");
        } else {
            for (Furniture f : items) {
                if (f.width > project.room.length * 0.6)
                    sb.append("Warning: ").append(f.name).append(" may be too large.\n");
            }
        }

        Furniture sel = project.selected();
        if (sel != null) {
            sb.append("Selected: ").append(sel.name)
            .append(" | Angle: ").append(String.format("%.0f°", sel.rotation)).append("\n");
            sb.append("Press R to rotate • ← → to adjust • Ctrl+R to toggle snap\n");
        } else {
            sb.append("Press R to enter rotation mode.\n");
        }

        sb.append("Tip: Leave 3ft walkways. Use snap-to-grid (Ctrl+G).");
        area.setText(sb.toString());
    }
}