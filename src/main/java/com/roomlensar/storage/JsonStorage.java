package com.roomlensar.storage;

import com.roomlensar.models.Project;
import java.io.*;

public class JsonStorage {
    public static void save(Project project, String path) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(project);
        }
    }

    public static Project load(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            return (Project) ois.readObject();
        }
    }
}