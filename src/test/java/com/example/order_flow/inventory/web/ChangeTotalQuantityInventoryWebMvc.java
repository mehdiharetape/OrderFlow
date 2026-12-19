package com.example.order_flow.inventory.web;

import com.example.order_flow.controller.InventoryController;
import com.example.order_flow.dto.inventory.ChangeTotalQuantityDto;
import com.example.order_flow.exceptions.InvalidQuantityChangeException;
import com.example.order_flow.exceptions.InventoryNotFoundForProductException;
import com.example.order_flow.service.InventoryMovementService;
import com.example.order_flow.service.InventoryService;
import com.example.order_flow.utils.records.InventoryResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
public class ChangeTotalQuantityInventoryWebMvc {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private InventoryService inventoryService;

    @Test
    void changeTotalQuantityHappyFlow() throws Exception{

        Integer productId = 1001;
        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setProductId(productId);
        dto.setAmount(6);

        InventoryResult result = new InventoryResult(2001,5001);

        when(inventoryService.changeTotalQuantity(dto))
                .thenReturn(result);

        mockMvc.perform(patch("/inventory/product")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Inventory with product id '1001' " +
                                "changed by amount '6' and movement '5001' created."));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1000001, -1000001})
    void changeTotalQuantity_invalidOrOutOfBoundAmount(int amount)
            throws Exception{
        Integer productId = 1001;
        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setProductId(productId);
        dto.setAmount(amount);

        mockMvc.perform(patch("/inventory/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);

    }

    @ParameterizedTest
    @ValueSource(ints = {999, -5})
    void changeTotalQuantity_invalidProductId(int productId)
            throws Exception{

        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setProductId(productId);
        dto.setAmount(6);

        mockMvc.perform(patch("/inventory/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);

    }

    @Test
    void changeTotalQuantity_inventoryNotFoundForProduct()
            throws Exception{

        Integer productId = 1100;
        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setProductId(productId);
        dto.setAmount(6);

        when(inventoryService.changeTotalQuantity(dto))
                .thenThrow(new InventoryNotFoundForProductException());

        mockMvc.perform(patch("/inventory/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(
                        "Inventory not found for this product!"));
    }

    @Test
    void changeTotalQuantity_invalidQuantityChange()
            throws Exception{

        Integer productId = 1001;
        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setProductId(productId);
        dto.setAmount(6);

        when(inventoryService.changeTotalQuantity(dto))
                .thenThrow(new InvalidQuantityChangeException());

        mockMvc.perform(patch("/inventory/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        "Invalid amount to change quantity!"));
    }
}
