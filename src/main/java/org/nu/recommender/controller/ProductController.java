package org.nu.recommender.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.nu.recommender.data.Product;
import org.nu.recommender.service.ProductService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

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
    public List<Product> getProducts(
            @Parameter(description = "Color name, e.g. red") @RequestParam(required = false) String color,
            @Parameter(description = "Size, e.g. M, L") @RequestParam(required = false) String size,
            @Parameter(description = "Style category") @RequestParam(required = false) String style,
            @Parameter(description = "Minimum price") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price") @RequestParam(required = false) BigDecimal maxPrice
    ) {
        return productService.filter(color, size, style, minPrice, maxPrice);
    }

}
