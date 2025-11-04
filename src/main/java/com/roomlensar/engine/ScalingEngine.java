package com.roomlensar.engine;

import com.roomlensar.models.Room;

public class ScalingEngine {
    public double scale;
    public double pixelsPerFoot;
    private final Room room;

    public ScalingEngine(Room room) {
        this.room = room;
    }

    public void computeScale(int imgW, int imgH) {
        double roomArea = room.length * room.width;
        double imgArea = imgW * imgH;
        scale = Math.sqrt(imgArea / roomArea);
        pixelsPerFoot = imgW / room.length;
    }
}