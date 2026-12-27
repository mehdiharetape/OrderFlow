package com.example.order_flow.product.web;

import com.example.order_flow.controller.ProductController;
import com.example.order_flow.dto.product.ProductDetailResponseDto;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
public class GetAllProductsWebMvcTests {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ProductService productService;

    @Test
    void getAllProducts_whenEmpty_Returns200Response() throws Exception{
        when(productService.getAllProducts(isNull(),
                any(Pageable.class))).thenReturn(pagedOf(List.of(),0, 5, 0));

        mockMvc.perform(get("/product")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page.totalElements").value(0));

    }

    @Test
    void getAllProducts_nullStatus() throws Exception{
        ProductDetailResponseDto p1 = createProductResponse(1001,"Product-web-test-1",
                new BigDecimal("100.00"), ProductStatus.INACTIVE);
        ProductDetailResponseDto p2 = createProductResponse(1002,"Product-web-test-2",
                new BigDecimal("200.00"), ProductStatus.ACTIVE);

        when(productService.getAllProducts(isNull(),
                any(Pageable.class))).thenReturn(pagedOf(List.of(p1, p2), 0, 5, 11));


        mockMvc.perform(get("/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].productId")
                        .value(1001))
                .andExpect(jsonPath("$.content[0].status")
                        .value("INACTIVE"))
                .andExpect(jsonPath("$.content[1].productId")
                        .value(1002))
                .andExpect(jsonPath("$.content[1].status")
                        .value("ACTIVE"))
                .andExpect(jsonPath("$.page.totalElements").value(11))
                .andExpect(jsonPath("$.page.totalPages").value(3));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACTIVE", "INACTIVE"})
    void getAllProducts_notNullStatus(String status) throws Exception {
        ProductStatus expected = ProductStatus.valueOf(status);

        ProductDetailResponseDto p = createProductResponse(1001,"Product-web-test",
                new BigDecimal("100.00"), expected);

        when(productService.getAllProducts(eq(expected),
                any(Pageable.class))).thenReturn(pagedOf(List.of(p), 0, 5, 11));

        mockMvc.perform(get("/product").param("status", status))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value(status));
    }

    @ParameterizedTest
    @ValueSource(strings = {"FOO", "active", "0", "1"}) //"" -> accept as no filter
    void getAllProducts_invalidStatus(String status) throws Exception{

        mockMvc.perform(get("/product").param("status",status))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void getAllProducts_usesDefaultPageAndSize_andPassesExplicitParams()
        throws Exception
    {
        when(productService.getAllProducts(isNull(),any(Pageable.class)))
                .thenReturn(pagedOf(List.of(), 0, 20, 0));

        mockMvc.perform(get("/product")).andExpect(status().isOk());
        mockMvc.perform(get("/product").param("page","2")
                .param("size", "5")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productService, times(2))
                .getAllProducts(isNull(), captor.capture());

        assertEquals(0, captor.getAllValues().get(0).getPageNumber());
        assertEquals(20, captor.getAllValues().get(0).getPageSize());
        assertEquals(2, captor.getAllValues().get(1).getPageNumber());
        assertEquals(5, captor.getAllValues().get(1).getPageSize());
    }

    //------------------------

    private ProductDetailResponseDto createProductResponse(Integer id, String name,
                                                           BigDecimal price, ProductStatus status)
    {
        ProductDetailResponseDto p = new ProductDetailResponseDto();
        p.setProductId(id);
        p.setCurrentPrice(price);
        p.setName(name);
        p.setStatus(status.toString());

        return p;
    }

    private static PagedModel<ProductDetailResponseDto> pagedOf(
            List<ProductDetailResponseDto> content, int page, int size, int total)
    {
        return new PagedModel<>(new PageImpl<>(content, PageRequest.of(page, size), total));
    }
}
