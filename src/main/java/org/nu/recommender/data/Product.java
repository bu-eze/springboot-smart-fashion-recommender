package org.nu.recommender.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class Product {

    private String id;
    private String gender;
    private String category;
    private String subCategory;
    private String articleType;
    private String baseColor;
    private String season;
    private String usage;
    private String productDisplayName;
    /*private String size;
    private BigDecimal price;*/

    private String imageUrl;
    private String thumbnailUrl;

}
