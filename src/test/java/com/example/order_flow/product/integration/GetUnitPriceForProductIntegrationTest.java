package com.example.order_flow.product.integration;

import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.ProductNotAvailableException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
public class GetUnitPriceForProductIntegrationTest {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ProductService productService;

    private Integer productId_A;
    private Integer productId_B;

    @BeforeEach
    void setUp(){
        String name_A = "Test-List-A"+ UUID.randomUUID().toString().substring(0,8);
        Product productA = new Product();
        productA.setName(name_A);
        productA.setCurrentPrice(new BigDecimal("100.00"));
        productA.setStatus(ProductStatus.ACTIVE);
        productId_A = productRepository.save(productA).getProductId();

        String name_B = "Test-List-B"+ UUID.randomUUID().toString().substring(0,8);
        Product productB = new Product();
        productB.setName(name_B);
        productB.setCurrentPrice(new BigDecimal("110.00"));
        productB.setStatus(ProductStatus.INACTIVE);
        productId_B = productRepository.save(productB).getProductId();
    }


    @Test
    void getUnitPriceForProduct_happyFlow(){
        BigDecimal result = productService.getUnitPriceForOrder(productId_A);

        assertEquals(0, new BigDecimal("100.00")
                .compareTo(result));

        Product product = productRepository.findById(productId_A).orElseThrow();
        assertEquals(ProductStatus.ACTIVE, product.getStatus());
        assertEquals(0, result.compareTo(product.getCurrentPrice()));
    }

    @Test
    void getUnitPriceForProduct_productNotFound(){
        assertThrows(ProductNotFoundException.class,
                () -> productService.getUnitPriceForOrder(Integer.MAX_VALUE));
    }

    @Test
    void getUnitPriceForProduct_notActiveProduct(){
        assertThrows(ProductNotAvailableException.class,
                () -> productService.getUnitPriceForOrder(productId_B));
    }
}
