package com.example.order_flow.product.unit;

import com.example.order_flow.dto.product.ProductDetailResponseDto;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.web.PagedModel;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GetAllProductsUnitTests {
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;

    @Test
    void getAllProducts_nullStatus(){

        Product p1 = createProduct(1001, "Product-Test-1", new BigDecimal("100.00"),
                ProductStatus.INACTIVE);
        Product p2 = createProduct(1002, "Product-Test-2", new BigDecimal("200.00"),
                ProductStatus.ACTIVE);

        Page<Product> page = new PageImpl<>(List.of(p1, p2),
                PageRequest.of(0, 6), 10);
        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedModel<ProductDetailResponseDto> result =
                productService.getAllProducts(null, PageRequest.of(0, 6));

        assertEquals(2, result.getContent().size());
        assertEquals(2, result.getMetadata().totalPages());
        assertEquals(10, result.getMetadata().totalElements());


        assertEquals("Product-Test-1", result.getContent().get(0).getName());
        assertEquals(ProductStatus.INACTIVE,
                ProductStatus.valueOf(result.getContent().get(0).getStatus()));
        assertEquals(1001, result.getContent().get(0).getProductId());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(result.getContent().get(0).getCurrentPrice()));

        assertEquals("Product-Test-2", result.getContent().get(1).getName());
        assertEquals(ProductStatus.ACTIVE,
                ProductStatus.valueOf(result.getContent().get(1).getStatus()));
        assertEquals(1002, result.getContent().get(1).getProductId());
        assertEquals(0, new BigDecimal("200.00")
                .compareTo(result.getContent().get(1).getCurrentPrice()));

        verify(productRepository).findAll(any(Pageable.class));
        verify(productRepository, never())
                .findByStatus(any(ProductStatus.class), any(Pageable.class));
    }

    @ParameterizedTest
    @EnumSource(ProductStatus.class)
    void getAllProducts_notNullStatus(ProductStatus status){
        Product p = createProduct(1001, "Product-Test-1", new BigDecimal("100.00"),
                status);

        when(productRepository.findByStatus(eq(status),any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(p),
                        PageRequest.of(1,5), 11));

        PagedModel<ProductDetailResponseDto> result = productService.getAllProducts(status,
                        PageRequest.of(1,5));

        assertEquals(1, result.getContent().size());
        assertEquals(status.name(), result.getContent().get(0).getStatus());

        verify(productRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void getAllProducts_keepsPageAndSize_notNullStatus_butForcesSortByProductId(){
        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(Page.empty());

        productService.getAllProducts(null, PageRequest.of(1, 5,
                Sort.by("currentPrice")));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productRepository).findAll(captor.capture());
        Pageable captured = captor.getValue();

        assertEquals(1, captured.getPageNumber());
        assertEquals(5, captured.getPageSize());
        assertEquals(Sort.Direction.DESC,
                captured.getSort().getOrderFor("productId").getDirection());
        assertNull(captured.getSort().getOrderFor("currentPrice"));
    }

    @ParameterizedTest
    @EnumSource(ProductStatus.class)
    void getAllProducts_withStatus_alsoForcesSortByProductId(ProductStatus status) {
        when(productRepository.findByStatus(eq(status), any(Pageable.class))).thenReturn(Page.empty());

        productService.getAllProducts(status, PageRequest.of(1, 5,
                Sort.by("currentPrice")));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productRepository).findByStatus(eq(status), captor.capture());
        assertEquals(Sort.Direction.DESC,
                captor.getValue().getSort().getOrderFor("productId").getDirection());
        assertNull(captor.getValue().getSort().getOrderFor("currentPrice"));
    }

    @Test
    void getAllProducts_emptyContent(){
        when(productRepository.findAll(any(Pageable.class)))
                .thenReturn(Page.empty());

        PagedModel<ProductDetailResponseDto> result =
        productService.getAllProducts(null, PageRequest.of(1, 5));

        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getMetadata().totalElements());
    }
    //----------------------------
    private Product createProduct(Integer id, String name,
                                  BigDecimal price, ProductStatus status){
        Product p = new Product();
        p.setProductId(id);
        p.setName(name);
        p.setCurrentPrice(price);
        p.setStatus(status);

        return p;
    }
}
