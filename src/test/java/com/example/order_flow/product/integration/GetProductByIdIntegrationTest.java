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
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class GetProductByIdIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ProductRepository productRepository;

    private Integer productId;
    private String name_A;

    @BeforeEach
    void setUp(){
        name_A = "Test-Find-By-Id-"+ UUID.randomUUID().toString().substring(0,8);
        Product productA = new Product();
        productA.setName(name_A);
        productA.setCurrentPrice(new BigDecimal("100.00"));
        productA.setStatus(ProductStatus.INACTIVE);
        productId = productRepository.save(productA).getProductId();
    }

    @Test
    void getProductById_happyFlow() throws Exception{

        mockMvc.perform(get("/product/{productId}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(productId))
                .andExpect(jsonPath("$.name").value(name_A))
                .andExpect(jsonPath("$.currentPrice")
                        .value(100.00))
                .andExpect(jsonPath("$.status").value("INACTIVE"));

    }

    @Test
    void getProductById_productNotFound() throws Exception {
        mockMvc.perform(get("/product/{productId}", Integer.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product not found!"));
    }
}
