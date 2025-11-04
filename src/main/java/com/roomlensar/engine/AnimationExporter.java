package com.roomlensar.engine;

import com.roomlensar.models.Project;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

public class AnimationExporter {
    private static final String FFMPEG_PATH = "ffmpeg/bin/ffmpeg.exe";

    public static void export(Project project, IntFunction<BufferedImage> frameProvider) {
        File ffmpeg = new File(FFMPEG_PATH);
        if (!ffmpeg.exists()) {
            JOptionPane.showMessageDialog(null,
                "ffmpeg not found!\nPlace it in: " + ffmpeg.getAbsolutePath());
            return;
        }

        List<BufferedImage> frames = new ArrayList<>();
        project.recordStep();
        for (int i = 0; i <= project.history.size(); i++) {
            frames.add(frameProvider.apply(i));
        }

        try {
            File temp = new File("temp_frames");
            temp.mkdirs();
            for (int i = 0; i < frames.size(); i++) {
                ImageIO.write(frames.get(i), "PNG", new File(temp, String.format("frame_%04d.png", i)));
            }

            String out = "roomlens_placement.mp4";
            String cmd = String.format("\"%s\" -y -r 2 -i temp_frames/frame_%%04d.png -c:v libx264 -pix_fmt yuv420p \"%s\"",
                    ffmpeg.getAbsolutePath(), new File(out).getAbsolutePath());

            Process p = Runtime.getRuntime().exec(new String[]{"cmd.exe", "/c", cmd});
            p.waitFor();

            for (File f : temp.listFiles()) f.delete();
            temp.delete();

            JOptionPane.showMessageDialog(null, "Animation saved: " + out);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Export failed.");
        }
    }
}