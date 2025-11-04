package com.roomlensar.utils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Base64;

public class ImageUtils {
    public static BufferedImage loadImage(String path) throws Exception {
        return ImageIO.read(new java.io.File(path));
    }

    public static BufferedImage fromBase64(String b64) {
        try {
            byte[] data = Base64.getDecoder().decode(b64);
            return ImageIO.read(new ByteArrayInputStream(data));
        } catch (Exception e) { return null; }
    }
}