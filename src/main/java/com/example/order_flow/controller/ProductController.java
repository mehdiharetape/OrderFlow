package com.example.order_flow.controller;

import com.example.order_flow.dto.product.CreateProductDto;
import com.example.order_flow.dto.product.ProductDetailResponseDto;
import com.example.order_flow.dto.product.UpdateProductNamePriceDto;
import com.example.order_flow.dto.product.UpdateProductStatusDto;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
public class ProductController {
    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService){
        this.productService = productService;
    }

    //
    @PostMapping("/product")
    public ResponseEntity<String> createProduct(
            @RequestBody @Valid CreateProductDto productDto)
    {
        Integer id = productService.createProduct(productDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Product created successfully with id '" + id + "'.");
    }

    //
    @GetMapping("/product/{productId}")
    public ResponseEntity<ProductDetailResponseDto> getProductById(
            @PathVariable @Min(value = 1000, message = "Invalid product id.") Integer productId)
    {
        var product = productService.getProductById(productId);
        return ResponseEntity.status(HttpStatus.OK).body(product);
    }

    //
    @GetMapping("/product")
    public ResponseEntity<PagedModel<ProductDetailResponseDto>> getAllProducts(
            @RequestParam(required = false) ProductStatus status,
            @PageableDefault(size = 20) Pageable pageable)
    {
        var products = productService.getAllProducts(status ,pageable);
        return ResponseEntity.status(HttpStatus.OK)
                .body(products);
    }

    //
    @PatchMapping("/product/{productId}")
    public ResponseEntity<String> updateProductNamePrice(
            @PathVariable @Min(value = 1000, message = "Invalid product id.") Integer productId,
            @RequestBody @Valid UpdateProductNamePriceDto dto)
    {
        productService.updateNamePrice(productId, dto);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Product '" + productId + "' updated successfully.");
    }

    @PatchMapping("/product/{productId}/status")
    public ResponseEntity<String> updateProductStatus(
            @PathVariable @Min(value = 1000, message = "Invalid product id.") Integer productId,
            @RequestBody @Valid UpdateProductStatusDto dto)
    {
        productService.updateProductStatus(productId, dto);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Product status updated successfully.");
    }
}
