package org.nu.recommender.config;

import org.nu.recommender.util.ThumbnailGenerator;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class ThumbnailConfig implements ApplicationRunner {
    /*@Override
    public void run(ApplicationArguments args) throws Exception {
        Path source = Paths.get("src/assets/images/newImg/images");
        Path thumbs = Paths.get("images/product/thumbs");
        // Only generate if thumbs directory is empty or missing
        if (!thumbs.toFile().exists() || thumbs.toFile().listFiles().length == 0) {
            System.out.println("Generating thumbnails on startup...");
            ThumbnailGenerator.generateThumbnails(source, thumbs);
            System.out.println("Thumbnail generation complete.");
        } else {
            System.out.println("Thumbnails already exist. Skipping generation.");
        }
    }*/

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Base directory for images (can override with -Dthumbnail.base.dir)
        Path baseDir = Paths.get("C:", "product-images");
//        String baseDir = System.getProperty("thumbnail.base.dir", "C:\\Users\\Calisceo\\Pictures\\images");
        Path source = Paths.get(String.valueOf(baseDir), "full");
        Path thumbs = Paths.get(String.valueOf(baseDir), "thumbs");

        // Check source directory exists
        if (!Files.exists(source) || !Files.isDirectory(source)) {
            System.out.println("Warning: source directory does not exist: " + source.toAbsolutePath());
            return;
        }

        // Create thumbs directory if missing
        if (!Files.exists(thumbs)) {
            Files.createDirectories(thumbs);
        }

        // Only generate if thumbs directory is empty
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(thumbs)) {
            if (ds.iterator().hasNext()) {
                System.out.println("Thumbnails already exist. Skipping generation.");
                return;
            }
        }

        System.out.println("Generating thumbnails on startup from " + source.toAbsolutePath());
        ThumbnailGenerator.generateThumbnails(source, thumbs);
        System.out.println("Thumbnail generation complete at " + thumbs.toAbsolutePath());
    }
}
