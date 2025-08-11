package org.nu.recommender.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.nu.recommender.dto.ProductPage;
import org.nu.recommender.service.ProductService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String color,
            @RequestParam(name = "clothingSize", required = false) String sex
    ) {
        if (page < 0) page = 0;
        if (size <= 0) size = 20;

        CacheControl cacheControl = CacheControl.maxAge(60, TimeUnit.SECONDS)
                .mustRevalidate();
        ProductPage productPage = productService.filteredPage(category, color, sex, page, size);
        return ResponseEntity.ok()
                .cacheControl(cacheControl).body(productPage);
    }

}
