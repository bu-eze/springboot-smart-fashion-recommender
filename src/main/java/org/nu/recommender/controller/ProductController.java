package org.nu.recommender.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.nu.recommender.dto.ProductPage;
import org.nu.recommender.model.Product;
import org.nu.recommender.service.ProductService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController(value = "/api")
@Tag(name = "Products", description = "Filter and retrieve products by user criteria")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Get products by filter",
            description = "Returns all products matching optional color, size, style, price-range criteria")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filtered product list"),
            @ApiResponse(responseCode = "400", description = "Invalid price range supplied")
    })
//    @CrossOrigin("http://localhost:3000/")
    @GetMapping("/products")
    public ResponseEntity<ProductPage> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String season,
            @RequestParam(name = "clothingSex", required = false) String sex,
            @RequestParam(required=false) BigDecimal minPrice,
            @RequestParam(required=false) BigDecimal maxPrice,
            @RequestParam(required=false) String sort
    ) {
        if (page < 0) page = 0;
        if (size <= 0) size = 24;

        /*CacheControl cacheControl = CacheControl.maxAge(60, TimeUnit.SECONDS)
                .mustRevalidate();*/
        var result = productService.findPaged(q, category, color, season ,productName, sex, minPrice, maxPrice, page, size, sort);
//        ProductPage result = productService.findPaged(category, color, sex, page, size);
        /*return ResponseEntity.ok()
                .cacheControl(cacheControl).body(result);*/
        return ResponseEntity.ok(result);
    }

    @GetMapping("/products/{id}")
    public Product getById(@PathVariable String id) {
        return productService.findProduct(id);
    }

    /*@GetMapping("/products/{id}/related")
    public List<Product> getRelated(@PathVariable String id) {
        return productService.findTop8ByCategoryAndIdNotOrderByPopularityScoreDesc(id);
    }*/

    @GetMapping("/products/{id}/related")
    public List<Product> related(@PathVariable String id,
                                 @RequestParam(defaultValue = "8") int limit) {
        return productService.findRelatedSmart(id, limit);
    }


    @PostMapping("/products/{id}/event")
    public ResponseEntity<Void> track(@PathVariable String id, @RequestParam String type) {
        productService.trackEvent(id, type);
        return ResponseEntity.accepted().build();
    }

}
