package com.roomlensar.ui;

import com.roomlensar.config.AppConfig;
import com.roomlensar.engine.*;
import com.roomlensar.models.*;
import com.roomlensar.storage.JsonStorage;
import com.roomlensar.utils.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class WorkspaceScreen extends JFrame {
    private Project project;
    private CanvasPanel canvas;
    private CatalogPanel catalog;
    private SuggestionsPanel suggestions;

    public WorkspaceScreen(Room room) {
        this.project = new Project();
        project.room = room;

        setTitle("RoomLens AR - Workspace");
        setSize(1400,900);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.BLACK);

        JPanel titleBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D)g;
                g2.setColor(AppConfig.get().getAccentColor());
                g2.setStroke(new BasicStroke(2));
                g2.drawLine(0,getHeight()-1,getWidth(),getHeight()-1);
            }
        };
        titleBar.setBackground(Color.BLACK);
        titleBar.setPreferredSize(new Dimension(0,4));
        setLayout(new BorderLayout());
        add(titleBar, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(300);
        split.setBackground(Color.BLACK);

        catalog = new CatalogPanel(project);
        suggestions = new SuggestionsPanel();

        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(Color.BLACK);
        left.add(catalog, BorderLayout.CENTER);
        left.add(suggestions, BorderLayout.SOUTH);

        canvas = new CanvasPanel(project, suggestions);
        catalog.setCanvas(canvas);
        split.setLeftComponent(left);
        split.setRightComponent(canvas);

        add(split, BorderLayout.CENTER);

        setupMenu();
        project.recordStep();
    }

    private void setupMenu() {
        JMenuBar mb = new JMenuBar();
        mb.setBackground(Color.BLACK);

        JMenu file = new JMenu("File");
        file.setForeground(AppConfig.get().getAccentColor());
        JMenuItem save = new JMenuItem("Save Project");
        save.addActionListener(e -> saveProject());
        JMenuItem load = new JMenuItem("Load Project");
        load.addActionListener(e -> loadProject());
        JMenuItem expImg = new JMenuItem("Export PNG");
        expImg.addActionListener(e -> exportImage());
        JMenuItem expVid = new JMenuItem("Export Animation");
        expVid.addActionListener(e -> exportAnimation());
        file.add(save); file.add(load); file.addSeparator(); file.add(expImg); file.add(expVid);

        JMenu edit = new JMenu("Edit");
        edit.setForeground(AppConfig.get().getAccentColor());
        JMenuItem rot = new JMenuItem("Toggle Rotation (R)");
        rot.addActionListener(e -> canvas.getActionMap().get("rotateMode").actionPerformed(null));
        JMenuItem snap = new JMenuItem("Snap Rotation 15° (Ctrl+R)");
        snap.addActionListener(e -> canvas.getActionMap().get("toggleSnapRot").actionPerformed(null));
        edit.add(rot); edit.add(snap);

        mb.add(file); mb.add(edit);
        setJMenuBar(mb);
    }

    private void saveProject() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                JsonStorage.save(project, fc.getSelectedFile().getPath());
                JOptionPane.showMessageDialog(this, "Saved!");
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    private void loadProject() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                project = JsonStorage.load(fc.getSelectedFile().getPath());
                canvas.refresh();
                catalog.refresh();
                project.recordStep();
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    private void exportImage() {
        BufferedImage img = canvas.renderToImage();
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ImageIO.write(img, "PNG", new File(fc.getSelectedFile().getPath() + ".png"));
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    private void exportAnimation() {
        AnimationExporter.export(project, canvas::renderFrame);
    }
}