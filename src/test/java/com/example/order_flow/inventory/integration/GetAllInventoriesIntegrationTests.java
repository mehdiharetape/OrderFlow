package com.example.order_flow.inventory.integration;

import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class GetAllInventoriesIntegrationTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private ProductRepository productRepository;

    private Integer productId1;
    private Integer productId2;

    private Integer inventoryId1;
    private Integer inventoryId2;

    //@BeforeEach
    void setUp(){
        Product product1 = new Product();
        product1.setName("TEST-INVENTORY-1");
        product1.setStatus(ProductStatus.ACTIVE);
        product1.setCurrentPrice(BigDecimal.valueOf(90.45));
        productId1 = productRepository.save(product1).getProductId();

        Product product2 = new Product();
        product2.setName("TEST-INVENTORY-2");
        product2.setStatus(ProductStatus.ACTIVE);
        product2.setCurrentPrice(BigDecimal.valueOf(100.59));
        productId2 = productRepository.save(product2).getProductId();

        Inventory inventory1 = new Inventory();
        inventory1.setProductId(productId1);
        inventory1.setReservedQuantity(3);
        inventory1.setTotalQuantity(10);
        inventoryId1 = inventoryRepository.save(inventory1).getInventoryId();

        Inventory inventory2 = new Inventory();
        inventory2.setProductId(productId2);
        inventory2.setReservedQuantity(4);
        inventory2.setTotalQuantity(9);
        inventoryId2 = inventoryRepository.save(inventory2).getInventoryId();
    }

    @Test
    void getAllInventoriesHappyFlow() throws Exception{
        setUp();

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].inventoryId",
                        containsInAnyOrder(inventoryId1, inventoryId2)))
                .andExpect(jsonPath("$[*].productId",
                        containsInAnyOrder(productId1, productId2)))
                .andExpect(jsonPath("$[*].totalQuantity",
                        containsInAnyOrder(10,9)))
                .andExpect(jsonPath("$[*].reservedQuantity",
                        containsInAnyOrder(3, 4)))
                .andExpect(jsonPath("$[*].available",
                        containsInAnyOrder(7, 5)));
    }

    @Test
    void getAllInventories_ButEmptyInventoryList() throws Exception{

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].inventoryId", empty()))
                .andExpect(jsonPath("$[*].productId", empty()))
                .andExpect(jsonPath("$[*].totalQuantity", empty()))
                .andExpect(jsonPath("$[*].reservedQuantity", empty()))
                .andExpect(jsonPath("$[*].available", empty()));
    }
}
