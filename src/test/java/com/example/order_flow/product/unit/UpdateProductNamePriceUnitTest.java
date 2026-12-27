package com.example.order_flow.product.unit;

import com.example.order_flow.dto.product.UpdateProductNamePriceDto;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.ProductExistsException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.exceptions.UpdateProductFailException;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UpdateProductNamePriceUnitTest {
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;

    @ParameterizedTest(name = "name={0}, price={1}")
    @MethodSource("productUpdateNamePriceArgs")
    void successfulUpdateNamePrice_Arguments(String name, BigDecimal price){

        UpdateProductNamePriceDto dto = new UpdateProductNamePriceDto();
        dto.setName(name);
        dto.setNewPrice(price);

        when(productRepository.updateProductNamePrice(1001, name, price))
                .thenReturn(1);

        assertDoesNotThrow(() ->
                productService.updateNamePrice(1001, dto));

        verify(productRepository).updateProductNamePrice(1001, name, price);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void updateNamePrice_changeIsZero_onlyThrowsProductNotFoundException(){
        when(productRepository.updateProductNamePrice(anyInt(),
                anyString(), any(BigDecimal.class)))
                .thenReturn(0);

        UpdateProductNamePriceDto dto =
                new UpdateProductNamePriceDto();
        dto.setName("Product-1");
        dto.setNewPrice(new BigDecimal("40.43"));

        assertThrows(ProductNotFoundException.class,
                () -> productService.updateNamePrice(1900, dto));

        verify(productRepository).updateProductNamePrice(anyInt(),
                anyString(), any(BigDecimal.class));
    }

    @Test
    void updateNamePrice_TranslatedDuplicateException_whenUpdate(){

        UpdateProductNamePriceDto dto =
                new UpdateProductNamePriceDto();
        dto.setName("Product-1");
        dto.setNewPrice(new BigDecimal("40.43"));

        DuplicateKeyException original = new DuplicateKeyException("dke");
        when(productRepository.updateProductNamePrice(anyInt(),
                anyString(), any(BigDecimal.class)))
                .thenThrow(original);

        ProductExistsException e = assertThrows(ProductExistsException.class,
                () -> productService.updateNamePrice(1001, dto));

        assertSame(original, e.getCause());
        verify(productRepository).updateProductNamePrice(anyInt(),
                anyString(), any(BigDecimal.class));
    }

    @Test
    void updateNamePrice_notTranslatedException_whenUpdate(){

        UpdateProductNamePriceDto dto =
                new UpdateProductNamePriceDto();
        dto.setName("Product-1");
        dto.setNewPrice(new BigDecimal("40.43"));

        DataIntegrityViolationException original = new
                DataIntegrityViolationException("div");
        when(productRepository.updateProductNamePrice(anyInt(),
                anyString(), any(BigDecimal.class)))
                .thenThrow(original);

        DataIntegrityViolationException e = assertThrows(DataIntegrityViolationException.class,
                () -> productService.updateNamePrice(1001, dto));

        assertSame(original, e);
        verify(productRepository).updateProductNamePrice(anyInt(),
                anyString(), any(BigDecimal.class));

    }

    //----------dto tests-----------------

    @Test
    void trimSpace(){
        UpdateProductNamePriceDto dto = new UpdateProductNamePriceDto();
        dto.setName("    Phone    ");
        assertEquals("Phone", dto.getName());
    }

    @Test
    void staysNull(){
        UpdateProductNamePriceDto dto = new UpdateProductNamePriceDto();
        dto.setName(null);
        assertNull(dto.getName());
    }

    //-----------------------
    private static Stream<Arguments> productUpdateNamePriceArgs(){
        BigDecimal price = new BigDecimal("51.92");
        return Stream.of(
                Arguments.of("Product-1", price),
                Arguments.of("Product-1", null),
                Arguments.of(null, price)
        );
    }
}
