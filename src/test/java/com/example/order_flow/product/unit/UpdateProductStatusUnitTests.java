package com.example.order_flow.product.unit;


import com.example.order_flow.dto.product.UpdateProductStatusDto;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.ProductHasNoInventoryException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UpdateProductStatusUnitTests {
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;

    @Test
    void changeStatus_successfulActivate_rowAffected(){

        UpdateProductStatusDto dto = new UpdateProductStatusDto();
        dto.setStatus(ProductStatus.ACTIVE);

        when(productRepository.activate(1001))
                .thenReturn(1);

        assertDoesNotThrow(() -> productService.updateProductStatus(1001, dto));

        verify(productRepository).activate(1001);
        verify(productRepository, never()).deactivate(anyInt());
        verify(productRepository, never()).existsById(anyInt());
    }

    @Test
    void changeStatus_successfulInactive_rowAffected(){

        UpdateProductStatusDto dto = new UpdateProductStatusDto();
        dto.setStatus(ProductStatus.INACTIVE);

        when(productRepository.deactivate(1001))
                .thenReturn(1);

        assertDoesNotThrow(() -> productService.updateProductStatus(1001, dto));

        verify(productRepository).deactivate(1001);
        verify(productRepository, never()).activate(anyInt());
        verify(productRepository, never()).existsById(anyInt());
    }

    @Test
    void changeStatus_unsuccessfulActive_RowNotAffected_ProductNotFound(){

        UpdateProductStatusDto dto = new UpdateProductStatusDto();
        dto.setStatus(ProductStatus.ACTIVE);

        when(productRepository.activate(1001))
                .thenReturn(0);
        when(productRepository.existsById(1001))
                .thenReturn(false);

        assertThrows(ProductNotFoundException.class,
                () -> productService.updateProductStatus(1001, dto));

        verify(productRepository).activate(1001);
        verify(productRepository, never()).deactivate(anyInt());
        verify(productRepository).existsById(1001);
    }

    @Test
    void changeStatus_unsuccessfulActive_ProductHasNoInventoryException(){

        UpdateProductStatusDto dto = new UpdateProductStatusDto();
        dto.setStatus(ProductStatus.ACTIVE);

        when(productRepository.activate(1001))
                .thenReturn(0);
        when(productRepository.existsById(1001))
                .thenReturn(true);

        assertThrows(ProductHasNoInventoryException.class,
                () -> productService.updateProductStatus(1001, dto));

        verify(productRepository).activate(1001);
        verify(productRepository, never()).deactivate(anyInt());
        verify(productRepository).existsById(1001);
    }

    @Test
    void changeStatus_unsuccessfulInactive_RowNotAffected_ProductNotFound(){

        UpdateProductStatusDto dto = new UpdateProductStatusDto();
        dto.setStatus(ProductStatus.INACTIVE);

        when(productRepository.deactivate(1001))
                .thenReturn(0);
        when(productRepository.existsById(1001))
                .thenReturn(false);

        assertThrows(ProductNotFoundException.class,
                () -> productService.updateProductStatus(1001, dto));

        verify(productRepository).deactivate(1001);
        verify(productRepository, never()).activate(anyInt());
        verify(productRepository).existsById(1001);
    }
}
