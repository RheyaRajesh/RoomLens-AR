package com.roomlensar.models;

import java.util.*;

public class Project {
    public Room room;
    public List<Furniture> furniture = new ArrayList<>();
    public List<Furniture> history = new ArrayList<>();

    public void recordStep() {
        history.clear();
        for (Furniture f : furniture) {
            Furniture copy = new Furniture(f.name, f.iconBase64, f.width, f.depth, f.height);
            copy.x = f.x; copy.y = f.y; copy.rotation = f.rotation;
            history.add(copy);
        }
    }

    public Furniture selected() {
        return furniture.stream().filter(f -> f.selected).findFirst().orElse(null);
    }
}