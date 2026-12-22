package com.example.order_flow.inventory.integration;

import com.example.order_flow.dto.inventory.InventoryDetailResponseDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    @Autowired
    private InventoryService inventoryService;

    @Test
    void getAllInventories_newestInventoryComesFirst(){
        Integer olderProduct = createProduct("Product-old");
        Integer newerProduct = createProduct("Product-new");
        Inventory older = inventory(olderProduct, 10, 0);
        Inventory newer = inventory(newerProduct, 5, 1);

        PagedModel<InventoryDetailResponseDto> result =
                inventoryService.getAllInventories(PageRequest.of(0, 10));

        assertEquals(newer.getInventoryId(), result.getContent().get(0).getInventoryId());
        assertEquals(older.getInventoryId(), result.getContent().get(1).getInventoryId());
        assertTrue(result.getContent().size() <= 10);

    }

    @Test
    void getAllInventoriesHappyFlow() throws Exception{

        Integer productId1 = createProduct("Product-1");
        Integer productId2 = createProduct("Product-2");
        Integer inventoryId1 = inventory(productId1, 10, 0).getInventoryId();
        Integer inventoryId2 = inventory(productId2, 5, 1).getInventoryId();


        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[1].inventoryId")
                        .value(inventoryId1))
                .andExpect(jsonPath("$.content[1].productId")
                        .value(productId1))
                .andExpect(jsonPath("$.content[1].totalQuantity")
                        .value(10))
                .andExpect(jsonPath("$.content[1].reservedQuantity")
                        .value(0))
                .andExpect(jsonPath("$.content[1].available")
                        .value(10))
                .andExpect(jsonPath("$.content[0].inventoryId")
                        .value(inventoryId2))
                .andExpect(jsonPath("$.content[0].productId")
                        .value(productId2))
                .andExpect(jsonPath("$.content[0].totalQuantity")
                        .value(5))
                .andExpect(jsonPath("$.content[0].reservedQuantity")
                        .value(1))
                .andExpect(jsonPath("$.content[0].available")
                        .value(4));
    }

    @Test
    void getAllInventories_pageBeyondLast_returnsEmptyContent() throws Exception {
        mockMvc.perform(get("/inventory").param("page",
                        "100000").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    //------------helpers------------
    private Integer createProduct(String productName){
        Product product = new Product();
        product.setName(productName);
        product.setStatus(ProductStatus.ACTIVE);
        product.setCurrentPrice(BigDecimal.valueOf(90.45));
        return productRepository.save(product).getProductId();
    }

    private Inventory inventory(Integer productId, int total,
                                int reserved)
    {
        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setTotalQuantity(total);
        inventory.setReservedQuantity(reserved);
        return inventoryRepository.save(inventory);
    }
}
