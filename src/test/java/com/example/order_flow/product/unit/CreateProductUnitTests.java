package com.example.order_flow.product.unit;

import com.example.order_flow.dto.product.CreateProductDto;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.ProductExistsException;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateProductUnitTests {
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;

    //create happy flow
    @Test
    void createProductHappyFlow(){
        CreateProductDto dto = new CreateProductDto();
        dto.setName("Product");
        dto.setCurrentPrice(BigDecimal.valueOf(56.91));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product product = invocation.getArgument(0);
                    product.setProductId(1001);
                    return product;
                });

        Integer result = productService.createProduct(dto);
        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        assertEquals(1001, result);

        verify(productRepository).save(captor.capture());
        assertEquals("Product", captor.getValue().getName());
        assertEquals(0, new BigDecimal("56.91")
                .compareTo(captor.getValue().getCurrentPrice()));
        assertEquals(ProductStatus.INACTIVE, captor.getValue().getStatus());
    }

    @Test
    void productAlreadyExist_catchDuplicateKeyException(){
        CreateProductDto dto = new CreateProductDto();
        dto.setName("Product");
        dto.setCurrentPrice(BigDecimal.valueOf(56.91));

        DuplicateKeyException original = new DuplicateKeyException("dup");
        when(productRepository.save(any(Product.class)))
                .thenThrow(original);

        ProductExistsException e = assertThrows(ProductExistsException.class,
                () -> productService.createProduct(dto));

        assertSame(original, e.getCause());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void productAlreadyExist_otherNotTranslatedExceptions(){
        CreateProductDto dto = new CreateProductDto();
        dto.setName("Product");
        dto.setCurrentPrice(BigDecimal.valueOf(56.91));

        DataIntegrityViolationException original = new DataIntegrityViolationException("fk");
        when(productRepository.save(any(Product.class))).thenThrow(original);

        DataIntegrityViolationException thrown = assertThrows(DataIntegrityViolationException.class,
                () -> productService.createProduct(dto));

        assertSame(original, thrown);
        verify(productRepository).save(any(Product.class));
    }

    //-------------dto tests-----------------
    @Test
    void setName_trimsSurroundingSpaces() {
        CreateProductDto dto = new CreateProductDto();
        dto.setName("  Phone  ");
        assertEquals("Phone", dto.getName());
    }

    @Test
    void setName_null_staysNull() {
        CreateProductDto dto = new CreateProductDto();
        dto.setName(null);
        assertNull(dto.getName());
    }
}
