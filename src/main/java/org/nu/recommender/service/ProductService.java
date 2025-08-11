package org.nu.recommender.service;

import com.opencsv.CSVReader;
import jakarta.annotation.PostConstruct;
import org.nu.recommender.data.Product;
import org.nu.recommender.dto.ProductPage;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStreamReader;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private List<Product> products;

    @PostConstruct
    public void loadProducts() throws Exception {
        try (CSVReader reader = new CSVReader(new InputStreamReader(
                new ClassPathResource("dset/product.csv").getInputStream()))) {
            products = reader.readAll().stream()
                    .skip(1) // for skipping header
                    .map(line -> new Product(
                            line[0],
                            line[1],
                            line[2],
                            line[3],
                            line[4],
                            line[5],
                            line[6],
                            line[7],
                            line[8],
                            line[9],
                            line[10]
                    ))
                    .collect(Collectors.toList());
        }
    }

    public List<Product> filter(String color, String gender, String category, String articleType, String usage, String productDisplayName) {
        return products.stream()
                .filter(p -> color == null || p.getBaseColor().equalsIgnoreCase(color))
                .filter(p -> gender == null || p.getGender().equalsIgnoreCase(gender))
                .filter(p -> category == null || p.getCategory().equalsIgnoreCase(category))
                .filter(p -> articleType == null || p.getArticleType().equalsIgnoreCase(articleType))
                .filter(p -> usage == null || p.getUsage().equalsIgnoreCase(usage))
                .filter(p -> productDisplayName == null || p.getProductDisplayName().equalsIgnoreCase(productDisplayName))
//                .filter(p -> subCat == null || p.getSubCategory().equalsIgnoreCase())
                .collect(Collectors.toList());
    }


    public ProductPage filteredPage(String category, String color, String genderFilter, int page, int size) {
        List<Product> filtered = products.stream()
                .filter(p -> category == null || category.equalsIgnoreCase("All")
                        || (p.getCategory() != null && p.getCategory().equalsIgnoreCase(category)))
                .filter(p -> color == null || color.isEmpty()
                        || (p.getBaseColor() != null && p.getBaseColor().equalsIgnoreCase(color)))
                .filter(p -> genderFilter == null || genderFilter.isEmpty()
                        || (p.getGender() != null && p.getGender().equalsIgnoreCase(genderFilter)))
                .collect(Collectors.toList());

        int total = filtered.size();
        int from = Math.min(page * size, total);
        int to = Math.min(from + size, total);
        List<Product> pageItems = filtered.subList(from, to);
        int totalPages = (int) Math.ceil((double) total / size);

        return new ProductPage(pageItems, page, size, total, totalPages);
    }
}
