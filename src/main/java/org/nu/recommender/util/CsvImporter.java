package org.nu.recommender.util;

import org.nu.recommender.model.Product;
import org.nu.recommender.repo.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

@Component
public class CsvImporter implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        if (productRepository.count() > 0) {
            return;
        }

        ClassPathResource resource = new ClassPathResource("dset/product.csv");
        if (!resource.exists()) {
            System.out.println("No products.csv found on classpath; skipping import...");
            return;
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            // Assumes header: id,name,category,color,size,price,image_filename,thumbnail_filename
            String header = br.readLine();
            if (header == null) return;
            br.lines().forEach(line -> {
                String[] c = line.split(",", -1);
                if (c.length < 11) return; // not enough fields
                Product p = new Product();
                p.setId(c[0]);
                p.setGender(c[1]);
                p.setCategory(c[2]);
                p.setSubCategory(c[3]);
                p.setArticleType(c[4]);
                p.setBaseColor(c[5]);
                p.setSeason(c[6]);
                p.setUsage(c[7]);
                p.setProductDisplayName(c[8]);
                p.setImageFilename(c[9]);
                if (c.length > 10) {
                    p.setThumbnailFilename(c[10]);
                    p.setPrice(new BigDecimal(c[11]));
                    p.setImageUrl(p.getImageFilename());
                    p.setThumbnailUrl(p.getThumbnailFilename());
                }
                productRepository.save(p);
            });
            System.out.println("Imported products from CSV into DB: " + productRepository.count());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}

