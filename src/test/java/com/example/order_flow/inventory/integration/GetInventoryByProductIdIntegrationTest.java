package com.example.order_flow.inventory.integration;

import com.example.order_flow.dto.inventory.InventoryDetailResponseDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.InventoryNotFoundException;
import com.example.order_flow.exceptions.InventoryNotFoundForProductException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class GetInventoryByProductIdIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private ProductRepository productRepository;

    private Integer inventoryId;
    private Integer productId;

    @BeforeEach
    void setUp(){
        Product product = new Product();
        product.setName("TEST-INVENTORY");
        product.setStatus(ProductStatus.ACTIVE);
        product.setCurrentPrice(BigDecimal.valueOf(80.45));

        Product saves = productRepository.save(product);
        productId = saves.getProductId();

        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setReservedQuantity(3);
        inventory.setTotalQuantity(10);

        inventoryId = inventoryRepository.save(inventory).getInventoryId();
    }

    @Test
    public void getInventoryByProductIdHappyFlow()
            throws Exception
    {
        mockMvc.perform(get("/inventory/{productId}/product", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inventoryId").value(inventoryId))
                .andExpect(jsonPath("$.productId").value(productId))
                .andExpect(jsonPath("$.totalQuantity").value(10))
                .andExpect(jsonPath("$.reservedQuantity").value(3))
                .andExpect(jsonPath("$.available").value(7));
    }
}
