package org.nu.recommender.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;


@Entity
@Table(name = "product",
        indexes = {
                @Index(name = "idx_product_name", columnList = "productDisplayName"),
                @Index(name = "idx_product_category", columnList = "category"),
                @Index(name = "idx_product_color", columnList = "baseColor"),
                @Index(name = "idx_product_gender", columnList = "gender"),
                @Index(name="idx_products_price", columnList="price")
        })

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    private String id;
    private String gender;
    private String category;
    private String subCategory;
    private String articleType;
    private String baseColor;
    private String season;
    @Column(name = "usage_type")
    private String usage;
    private String productDisplayName;
    /*private String size;*/
    private BigDecimal price;
    private String imageFilename;
    private String thumbnailFilename;

    private String imageUrl;
    private String thumbnailUrl;

    @Column(nullable = false)
    private long views = 0;
    @Column(nullable = false)
    private long clicks = 0;
    @Column(nullable = false)
    private long purchases = 0;
    @Column(nullable = false)
    private double popularityScore = 0.0;

    @Column(nullable = false, updatable = false)
    private java.time.Instant createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = java.time.Instant.now();
        }
    }

    public void setImageUrl(String imageFilename) {
        this.imageFilename = imageFilename;
        if (imageFilename != null) {
            this.imageUrl = "http://localhost:8080/images/full/" + imageFilename;
        }
    }

    public void setThumbnailUrl(String thumbnailFilename) {
        this.thumbnailFilename = thumbnailFilename;
        if (thumbnailFilename != null) {
            this.thumbnailUrl = "http://localhost:8080/images/thumbs/" + thumbnailFilename;
        }
    }

}
