package com.example.order_flow.product.web;

import com.example.order_flow.controller.ProductController;
import com.example.order_flow.dto.product.ProductDetailResponseDto;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;

@WebMvcTest(ProductController.class)
public class GetProductByIdWebMvcTests {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ProductService productService;

    @Test
    void getProductById_happyFlow() throws Exception{

        Integer pid = 1001;
        ProductDetailResponseDto dto = new ProductDetailResponseDto();
        dto.setProductId(pid);
        dto.setStatus(ProductStatus.INACTIVE.toString());
        dto.setCurrentPrice(new BigDecimal("100.00"));
        dto.setName("Test-Product-Id");

        when(productService.getProductById(pid)).thenReturn(dto);

        mockMvc.perform(get("/product/{productId}", pid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(pid))
                .andExpect(jsonPath("$.name")
                        .value("Test-Product-Id"))
                .andExpect(jsonPath("$.currentPrice")
                        .value(100.00))
                .andExpect(jsonPath("$.status")
                        .value("INACTIVE"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-5", "999", "abc"})
    void getProductById_invalidProductId(String id) throws Exception{

        mockMvc.perform(get("/product/{productId}", id))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void getProductById_productNotFound() throws Exception{

        Integer pid = 99999;

        when(productService.getProductById(pid))
                .thenThrow(new ProductNotFoundException());

        mockMvc.perform(get("/product/{productId}", pid))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product not found!"));
    }
}
