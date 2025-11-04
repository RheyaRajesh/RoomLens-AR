package com.roomlensar.ui;

import com.roomlensar.config.AppConfig;
import com.roomlensar.engine.ScalingEngine;
import com.roomlensar.models.*;
import com.roomlensar.utils.ImageUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;

public class CanvasPanel extends JPanel {
    private Project project;
    private SuggestionsPanel suggestions;
    private BufferedImage roomImage;
    private Furniture ghost;
    private Point dragStart;
    private boolean snap = true;
    private ScalingEngine scaler;

    // rotation
    private boolean rotateMode = false;
    private boolean snapRotation = true;
    private Point rotationCenter;
    private double startAngle;

    public CanvasPanel(Project project, SuggestionsPanel suggestions) {
        this.project = project;
        this.suggestions = suggestions;
        this.scaler = new ScalingEngine(project.room);
        setBackground(Color.DARK_GRAY);
        loadRoomImage();

        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(e -> {
            if (project.selected() != null) {
                double s = e.getWheelRotation() < 0 ? 1.1 : 0.9;
                Furniture f = project.selected();
                f.width *= s; f.depth *= s;
                suggestions.update(project);
                repaint();
            }
        });
        setupKeyboard();
    }

    private void setupKeyboard() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "delete");
        am.put("delete", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { deleteSelected(); }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "rotateMode");
        am.put("rotateMode", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                rotateMode = !rotateMode;
                repaint();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "rotCCW");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "rotCW");
        am.put("rotCCW", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (project.selected() != null) {
                    project.selected().rotation -= snapRotation ? 15 : 1;
                    repaint();
                }
            }
        });
        am.put("rotCW", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                if (project.selected() != null) {
                    project.selected().rotation += snapRotation ? 15 : 1;
                    repaint();
                }
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, KeyEvent.CTRL_DOWN_MASK), "toggleSnapRot");
        am.put("toggleSnapRot", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                snapRotation = !snapRotation;
                JOptionPane.showMessageDialog(CanvasPanel.this,
                    "Rotation snap: " + (snapRotation ? "15°" : "Free"));
            }
        });
    }

    private void loadRoomImage() {
        try {
            roomImage = ImageUtils.loadImage(project.room.imagePath);
            scaler.computeScale(roomImage.getWidth(), roomImage.getHeight());
        } catch (Exception ex) {
            roomImage = new BufferedImage(800,600,BufferedImage.TYPE_INT_RGB);
            Graphics2D g = roomImage.createGraphics();
            g.setColor(Color.GRAY);
            g.fillRect(0,0,800,600);
            g.setColor(Color.WHITE);
            g.drawString("Image failed to load",10,30);
            g.dispose();
        }
    }

    public void refresh() { loadRoomImage(); repaint(); }

    public void deleteSelected() {
        project.furniture.removeIf(f -> f.selected);
        suggestions.update(project);
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        g2.drawImage(roomImage,0,0,w,h,null);

        if (true) drawGrid(g2,w,h);   // always show grid for demo

        for (Furniture f : project.furniture) drawFurniture(g2,f,f.selected);
        if (ghost != null) drawFurniture(g2,ghost,false,0.5f);
    }

    private void drawGrid(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(255,255,255,30));
        int step = (int)scaler.pixelsPerFoot;
        for (int x=0;x<w;x+=step) g2.drawLine(x,0,x,h);
        for (int y=0;y<h;y+=step) g2.drawLine(0,y,w,y);
    }

    private void drawFurniture(Graphics2D g2, Furniture f, boolean sel) { drawFurniture(g2,f,sel,1f); }
    private void drawFurniture(Graphics2D g2, Furniture f, boolean sel, float alpha) {
        BufferedImage img = ImageUtils.fromBase64(f.iconBase64);
        if (img == null) img = placeholder((int)(f.width*scaler.scale),(int)(f.depth*scaler.scale),f.name);

        int iw = img.getWidth(), ih = img.getHeight();
        int cx = (int)(f.x + iw/2), cy = (int)(f.y + ih/2);

        g2.translate(cx,cy);
        g2.rotate(Math.toRadians(f.rotation));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,alpha));
        g2.drawImage(img,-iw/2,-ih/2,iw,ih,null);
        g2.setComposite(AlphaComposite.SrcOver);

        if (sel) {
            g2.setColor(AppConfig.get().getAccentColor());
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(-iw/2-5,-ih/2-5,iw+10,ih+10);

            // rotation handle
            int hx = iw/2+15, hy = -ih/2-15;
            g2.fillOval(hx-8,hy-8,16,16);
            g2.setColor(Color.BLACK);
            g2.drawOval(hx-8,hy-8,16,16);

            if (rotateMode) {
                g2.setColor(AppConfig.get().getAccentColor().brighter());
                g2.drawArc(-30,-30,60,60,0,(int)f.rotation);
                g2.drawString(String.format("%.0f°",f.rotation),10,-10);
            }
        }

        g2.rotate(-Math.toRadians(f.rotation));
        g2.translate(-cx,-cy);
    }

    private BufferedImage placeholder(int w, int h, String txt) {
        BufferedImage b = new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        g.setColor(new Color(100,100,255,180));
        g.fillRoundRect(0,0,w,h,20,20);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial",Font.BOLD,Math.min(w,h)/6));
        g.drawString(txt.substring(0,Math.min(3,txt.length())),10,h/2+5);
        g.dispose();
        return b;
    }

    private final MouseAdapter mouse = new MouseAdapter() {
        @Override public void mousePressed(MouseEvent e) {
            Furniture hit = hitTest(e.getPoint());
            project.furniture.forEach(f -> f.selected = false);
            if (hit != null) {
                hit.selected = true;
                if (rotateMode && isRotHandle(e.getPoint(),hit)) {
                    rotationCenter = new Point((int)(hit.x + hit.width*scaler.scale/2), (int)(hit.y + hit.depth*scaler.scale/2));
                    startAngle = angle(rotationCenter,e.getPoint()) - hit.rotation;
                    return;
                }
            }
            dragStart = e.getPoint();
            repaint();
        }

        @Override public void mouseDragged(MouseEvent e) {
            if (rotationCenter != null) {
                Furniture f = project.selected();
                double a = angle(rotationCenter,e.getPoint()) - startAngle;
                if (snapRotation) a = Math.round(a/15.0)*15.0;
                f.rotation = a;
                repaint();
                return;
            }

            if (project.selected() != null) {
                Furniture f = project.selected();
                int dx = e.getX() - dragStart.x;
                int dy = e.getY() - dragStart.y;
                f.x += dx; f.y += dy;
                if (snap) {
                    int step = (int)scaler.pixelsPerFoot;
                    f.x = (f.x/step)*step;
                    f.y = (f.y/step)*step;
                }
                dragStart = e.getPoint();
                suggestions.update(project);
                repaint();
            } else if (ghost != null) {
                ghost.x = e.getX() - ghost.width*scaler.scale/2;
                ghost.y = e.getY() - ghost.depth*scaler.scale/2;
                if (snap) {
                    int step = (int)scaler.pixelsPerFoot;
                    ghost.x = (ghost.x/step)*step;
                    ghost.y = (ghost.y/step)*step;
                }
                repaint();
            }
        }

        @Override public void mouseReleased(MouseEvent e) {
            rotationCenter = null;
            if (ghost != null && !project.furniture.contains(ghost)) {
                project.furniture.add(ghost);
                project.recordStep();
                suggestions.update(project);
                ghost = null;
                repaint();
            }
        }
    };

    private boolean isRotHandle(Point p, Furniture f) {
        int w = (int)(f.width*scaler.scale), h = (int)(f.depth*scaler.scale);
        int hx = (int)(f.x + w/2 + 15), hy = (int)(f.y - h/2 - 15);
        return new Rectangle(hx-10,hy-10,20,20).contains(p);
    }

    private double angle(Point c, Point p) {
        return Math.toDegrees(Math.atan2(p.y-c.y, p.x-c.x));
    }

    private Furniture hitTest(Point p) {
        for (Furniture f : project.furniture)
            if (f.getBounds(scaler.scale).contains(p)) return f;
        return null;
    }

    public void setGhost(Furniture f) {
        this.ghost = new Furniture(f.name,f.iconBase64,f.width,f.depth,f.height);
        this.ghost.x = 100; this.ghost.y = 100;
        repaint();
    }

    public BufferedImage renderToImage() {
        BufferedImage b = new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g = b.createGraphics();
        paint(g);
        g.dispose();
        return b;
    }

    public BufferedImage renderFrame(int step) {
        List<Furniture> list = step < project.history.size()
                ? project.history.subList(0, step+1) : project.furniture;
        BufferedImage b = new BufferedImage(getWidth(),getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g = b.createGraphics();
        g.drawImage(roomImage,0,0,getWidth(),getHeight(),null);
        for (Furniture f : list) drawFurniture(g,f,false);
        g.dispose();
        return b;
    }
}