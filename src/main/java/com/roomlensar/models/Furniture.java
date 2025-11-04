package com.roomlensar.models;

import java.awt.*;

public class Furniture {
    public String name;
    public String iconBase64;
    public double width, depth, height;
    public double x, y, rotation;
    public boolean selected;

    public Furniture(String name, String iconBase64, double w, double d, double h) {
        this.name = name;
        this.iconBase64 = iconBase64;
        this.width = w; this.depth = d; this.height = h;
        this.x = 100; this.y = 100;
    }

    public Rectangle getBounds(double scale) {
        int w = (int)(width * scale);
        int h = (int)(depth * scale);
        return new Rectangle((int)x, (int)y, w, h);
    }
}