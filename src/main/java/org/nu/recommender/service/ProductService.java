package org.nu.recommender.service;

import com.opencsv.CSVReader;
import jakarta.annotation.PostConstruct;
import org.nu.recommender.data.Product;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private List<Product> products;

    @PostConstruct
    public void loadProducts() throws Exception {
        try (CSVReader reader = new CSVReader(new InputStreamReader(
                new ClassPathResource("products.csv").getInputStream()))) {
            products = reader.readAll().stream()
                    .skip(1) // for skipping header
                    .map(line -> new Product(
                            line[0],
                            line[1],
                            line[2],
                            line[3],
                            line[4],
                            new BigDecimal(line[5]),
                            line[6]
                    ))
                    .collect(Collectors.toList());
        }
    }

    public List<Product> filter(String color, String size, String style, BigDecimal minPrice, BigDecimal maxPrice) {
        return products.stream()
                .filter(p -> color == null || p.getColor().equalsIgnoreCase(color))
                .filter(p -> size == null || p.getSize().equalsIgnoreCase(size))
                .filter(p -> style == null || p.getStyle().equalsIgnoreCase(style))
                .filter(p -> (minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                        && (maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0))
                .collect(Collectors.toList());
    }
}
