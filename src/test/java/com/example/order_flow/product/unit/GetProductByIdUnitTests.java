package com.example.order_flow.product.unit;

import com.example.order_flow.dto.product.ProductDetailResponseDto;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetProductByIdUnitTests {
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;

    @Test
    void getProductById_happyFlow(){

        Integer pid = 1001;
        Product p = new Product();
        p.setProductId(pid);
        p.setStatus(ProductStatus.INACTIVE);
        p.setCurrentPrice(new BigDecimal("100.00"));
        p.setName("Test-Find-By-Id");

        when(productRepository.findById(pid)).thenReturn(Optional.of(p));

        ProductDetailResponseDto result =
                productService.getProductById(pid);

        assertEquals(pid, result.getProductId());
        assertEquals("Test-Find-By-Id", result.getName());
        assertEquals(0, result.getCurrentPrice()
                .compareTo(new BigDecimal("100.00")));
        assertEquals("INACTIVE", result.getStatus());
    }

    @Test
    void getProductById_productNotFound(){

        when(productRepository.findById(99999)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> productService.getProductById(99999));
    }
}
