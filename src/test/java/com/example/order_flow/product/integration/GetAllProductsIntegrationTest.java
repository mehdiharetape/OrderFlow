package com.example.order_flow.product.integration;

import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.repository.orderflow.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.UUID;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class GetAllProductsIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ProductRepository productRepository;

    private Integer productId_A;
    private Integer productId_B;
    private String name_A;
    private String name_B;

    @BeforeEach
    void setUp(){
        name_A = "Test-List-A"+ UUID.randomUUID().toString().substring(0,8);
        Product productA = new Product();
        productA.setName(name_A);
        productA.setCurrentPrice(new BigDecimal("100.00"));
        productA.setStatus(ProductStatus.ACTIVE);
        productId_A = productRepository.save(productA).getProductId();

        name_B = "Test-List-B"+ UUID.randomUUID().toString().substring(0,8);
        Product productB = new Product();
        productB.setName(name_B);
        productB.setCurrentPrice(new BigDecimal("110.00"));
        productB.setStatus(ProductStatus.INACTIVE);
        productId_B = productRepository.save(productB).getProductId();
    }

    @Test
    void getAllProducts_newestFirst_nullStatus() throws Exception{
        mockMvc.perform(get("/product")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].productId")
                        .value(productId_B))
                .andExpect(jsonPath("$.content[0].status")
                        .value("INACTIVE"))
                .andExpect(jsonPath("$.content[1].productId")
                        .value(productId_A))
                .andExpect(jsonPath("$.content[1].status")
                        .value("ACTIVE"));

    }

    @Test
    void getAllProducts_statusIsActive() throws Exception{

        mockMvc.perform(get("/product").param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].productId")
                        .value(productId_A))
                .andExpect(jsonPath("$.content[0].status")
                        .value("ACTIVE"))
                .andExpect(jsonPath("$.content[0].name")
                        .value(name_A))
                .andExpect(jsonPath("$.content[?(@.status != 'ACTIVE')]").isEmpty());

    }

    @Test
    void getAllProducts_statusIsInActive() throws Exception{

        mockMvc.perform(get("/product").param("status", "INACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].productId")
                        .value(productId_B))
                .andExpect(jsonPath("$.content[0].status")
                        .value("INACTIVE"))
                .andExpect(jsonPath("$.content[0].name")
                        .value(name_B))
                .andExpect(jsonPath("$.content[?(@.status != 'INACTIVE')]").isEmpty());

    }

    @Test
    void getAllProducts_pageBeyondLast_returnsEmptyContent() throws Exception{

        mockMvc.perform(get("/product")
                .param("page", "10000").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());

    }
}
