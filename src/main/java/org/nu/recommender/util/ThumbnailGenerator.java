package org.nu.recommender.util;

import org.imgscalr.Scalr;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ThumbnailGenerator {

    public static void generateThumbnails(Path sourceDir, Path thumbDir) throws Exception {
        if (!Files.exists(thumbDir)) {
            Files.createDirectories(thumbDir);
        }

        Files.list(sourceDir)
                .filter(p -> p.toString().toLowerCase().endsWith(".jpg"))
                .forEach(p -> {
                    try {
                        BufferedImage originalImage = ImageIO.read(p.toFile());
                        BufferedImage thumbnail = Scalr.resize(originalImage, Scalr.Method.QUALITY, 150, 150);
                        String fileName = p.getFileName().toString();
                        File out = thumbDir.resolve(fileName).toFile();
                        ImageIO.write(thumbnail, "jpg", out);
                        System.out.println("Generated thumbnail: " + out.getPath());
                    }  catch (Exception e) {
                        System.err.println("Failed on " + p + ": " + e.getMessage());
                    }
                });
    }

    public static void main(String[] args) throws Exception {
        Path baseDir = Paths.get("C:", "Users", "Calisceo", "Pictures", "images");
        Path source = Paths.get(baseDir + "fullImages");
        Path thumbs = Paths.get(  baseDir + "thumbs");
        generateThumbnails(source, thumbs);
    }
}
