package org.nu.recommender.data;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
public class Product {

    private String id;
    private String name;
    private String color;
    private String size;
    private String style;
    private BigDecimal price;

    @Setter
    private String imageUrl;

    public Product() {}

    public Product(String id, String name, String color, String size, String style, BigDecimal price, String imageUrl) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.size = size;
        this.style = style;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

}
