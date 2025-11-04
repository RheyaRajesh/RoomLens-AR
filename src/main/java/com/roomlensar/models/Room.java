package com.roomlensar.models;

public class Room {
    public String imagePath;
    public double length, width, height;
    public String unit = "ft";

    public Room(String imagePath, double length, double width, double height) {
        this.imagePath = imagePath;
        this.length = length;
        this.width = width;
        this.height = height;
    }
}