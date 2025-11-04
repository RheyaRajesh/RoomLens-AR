package com.roomlensar.config;

import java.awt.*;
import java.io.*;
import java.util.prefs.Preferences;

public class AppConfig {
    public String theme = "dark";
    public String accentColor = "#00D1FF";
    public String fontName = "Segoe UI";
    public int fontSize = 14;

    private static final Preferences prefs = Preferences.userRoot().node("RoomLensAR");

    private static AppConfig instance;

    public static AppConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        instance = new AppConfig();
        instance.theme = prefs.get("theme", instance.theme);
        instance.accentColor = prefs.get("accentColor", instance.accentColor);
        instance.fontName = prefs.get("fontName", instance.fontName);
        instance.fontSize = prefs.getInt("fontSize", instance.fontSize);
    }

    public static void save() {
        prefs.put("theme", get().theme);
        prefs.put("accentColor", get().accentColor);
        prefs.put("fontName", get().fontName);
        prefs.putInt("fontSize", get().fontSize);
    }

    public Color getAccentColor() {
        return Color.decode(accentColor);
    }
}