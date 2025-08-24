package org.nu.recommender.repo;

import org.nu.recommender.model.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecifications {

    private ProductSpecifications() {

    }

    public static Specification<Product> hasCategory(String category) {
        return (root, cq, cb) ->
                (category == null || category.isBlank())
                        ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("category")), category.toLowerCase());
    }

    public static Specification<Product> hasProductDisplayName(String productDisplayName) {
        return (root, cq, cb) ->
                (productDisplayName == null || productDisplayName.isBlank())
                        ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("productDisplayName")), productDisplayName.toLowerCase());
    }

    public static Specification<Product> hasColor(String color) {
        return (root, cq, cb) ->
                (color == null || color.isBlank())
                        ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("baseColor")), color.toLowerCase());
    }

    public static Specification<Product> isSeason(String season) {
        return (root, cq, cb) ->
                (season == null || season.isBlank())
                        ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("season")), season.toLowerCase());
    }

    public static Specification<Product> hasSize(String clothingSize) {
        return (root, cq, cb) ->
                (clothingSize == null || clothingSize.isBlank())
                        ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("size")), clothingSize.toLowerCase());
    }

    public static Specification<Product> minPrice(BigDecimal minPrice) {
        return (root, cq, cb) ->
                (minPrice == null) ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Product> maxPrice(BigDecimal maxPrice) {
        return (root, cq, cb) ->
                (maxPrice == null) ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

    /** Portable LIKE-based search across key fields. */
    public static Specification<Product> search(String q) {
        return (root, cq, cb) -> {
            if (q == null || q.isBlank()) return cb.conjunction();

            String like = "%" + q.trim().toLowerCase() + "%";

            // Adjust field names to match your entity
            var nameExpr     = cb.lower(root.get("productDisplayName"));
            var categoryExpr = cb.lower(root.get("category"));
            var colorExpr    = cb.lower(root.get("baseColor"));
            var genderExpr   = cb.lower(root.get("gender"));
            var seasonExpr   = cb.lower(root.get("season"));

            return cb.or(
                    cb.like(nameExpr, like),
                    cb.like(categoryExpr, like),
                    cb.like(colorExpr, like),
                    cb.like(genderExpr, like),
                    cb.like(seasonExpr, like)
            );
        };
    }



    /*public static Specification<Product> hasCategory(String category) {
        return (root, q, cb) -> category == null || category.equalsIgnoreCase("All")
                ? null
                : cb.equal(cb.lower(root.get("category")), category.toLowerCase());
    }
    public static Specification<Product> hasColor(String color) {
        return (root, q, cb) -> color == null || color.isEmpty()
                ? null
                : cb.equal(cb.lower(root.get("color")), color.toLowerCase());
    }
    public static Specification<Product> hasSize(String gender) {
        return (root, q, cb) -> gender == null || gender.isEmpty()
                ? null
                : cb.equal(cb.lower(root.get("gender")), gender.toLowerCase());
    }

    *//**//*
    // ProductSpecs.java
    public static Specification<Product> minPrice(BigDecimal min) {
        return (root, q, cb) -> (min == null) ? null : cb.greaterThanOrEqualTo(root.get("price"), min);
    }
    public static Specification<Product> maxPrice(BigDecimal max) {
        return (root, q, cb) -> (max == null) ? null : cb.lessThanOrEqualTo(root.get("price"), max);
    }*/



}
