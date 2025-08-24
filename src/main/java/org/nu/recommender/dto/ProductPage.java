package org.nu.recommender.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.nu.recommender.model.Product;

import java.util.List;

@Getter
@AllArgsConstructor
public class ProductPage {

    private List<Product> items;
    private int page;
    private int size;
    private long total;
    private int totalPages;

}
