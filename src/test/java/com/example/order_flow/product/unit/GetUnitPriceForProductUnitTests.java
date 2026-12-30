package com.example.order_flow.product.unit;

import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.ProductNotAvailableException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GetUnitPriceForProductUnitTests {

    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;

    @Test
    void getUnitPriceForProduct_happyFlow(){

        Product p = new Product();
        p.setProductId(1001);
        p.setName("Test-Unit");
        p.setCurrentPrice(new BigDecimal("100.00"));
        p.setStatus(ProductStatus.ACTIVE);

        when(productRepository.findById(1001)).thenReturn(Optional.of(p));

        BigDecimal result = productService.getUnitPriceForOrder(1001);

        assertEquals(0, new BigDecimal("100.00")
                .compareTo(result));
        verify(productRepository).findById(1001);
    }

    @Test
    void getUnitPriceForProduct_productFound_butNotActive(){

        Product p = new Product();
        p.setProductId(1001);
        p.setName("Test-Unit");
        p.setCurrentPrice(new BigDecimal("100.00"));
        p.setStatus(ProductStatus.INACTIVE);

        when(productRepository.findById(1001)).thenReturn(Optional.of(p));

        assertThrows(ProductNotAvailableException.class,
                () -> productService.getUnitPriceForOrder(1001));

        verify(productRepository).findById(1001);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {999, -5})
    void getUnitPriceForProduct_invalidProductId(Integer id){
        assertThrows(IllegalOrNullArgumentException.class,
                () -> productService.getUnitPriceForOrder(id));

        verify(productRepository, never()).findById(anyInt());
    }

    @Test
    void getUnitPriceForProduct_productNotFound(){
        when(productRepository.findById(99999)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> productService.getUnitPriceForOrder(99999));

        verify(productRepository).findById(99999);
    }


}
