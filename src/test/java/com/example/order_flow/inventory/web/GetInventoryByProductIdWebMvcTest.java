package com.example.order_flow.inventory.web;

import com.example.order_flow.controller.InventoryController;
import com.example.order_flow.dto.inventory.InventoryDetailResponseDto;
import com.example.order_flow.exceptions.InventoryNotFoundForProductException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
public class GetInventoryByProductIdWebMvcTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private InventoryService inventoryService;

    @Test
    void getInventoryByProductIdHappyFlow() throws Exception{

        Integer id = 2004;
        Integer productId = 1001;
        InventoryDetailResponseDto inventory = new InventoryDetailResponseDto();
        inventory.setInventoryId(id);
        inventory.setProductId(productId);
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(3);
        inventory.setAvailable(7);

        when(inventoryService.getInventoryByProductId(productId))
                .thenReturn(inventory);

        mockMvc.perform(get("/inventory/{productId}/product", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inventoryId").value(id))
                .andExpect(jsonPath("$.productId").value(productId))
                .andExpect(jsonPath("$.totalQuantity").value(10))
                .andExpect(jsonPath("$.reservedQuantity").value(3))
                .andExpect(jsonPath("$.available").value(7));

    }


    @ParameterizedTest
    @ValueSource(strings = {"999", "-6", "abc"})
    void getInventoryByProductId_invalidProductId(String id) throws Exception {

        mockMvc.perform(get("/inventory/{productId}/product", id))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);

    }

    @Test
    void getInventoryByProductId_productNotExist() throws Exception{

        Integer pid = 99999;
        when(inventoryService.getInventoryByProductId(pid))
                .thenThrow(new  ProductNotFoundException());

        mockMvc.perform(get("/inventory/{productId}/product", pid))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product not found!"));

    }

    @Test
    void getInventoryByProductId_inventoryNotFound() throws Exception{

        Integer pid = 1001;
        when(inventoryService.getInventoryByProductId(pid))
                .thenThrow(new InventoryNotFoundForProductException());

        mockMvc.perform(get("/inventory/{productId}/product", pid))
                .andExpect(status().isNotFound())
                .andExpect(content().string(
                        "Inventory not found for this product!"));

    }
}
