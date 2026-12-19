package com.example.order_flow.inventory.web;

import com.example.order_flow.controller.InventoryController;
import com.example.order_flow.dto.inventory.InventoryDetailResponseDto;
import com.example.order_flow.exceptions.InventoryNotFoundException;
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
public class GetInventoryByIdMvcTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private InventoryService inventoryService;

    @Test
    void getInventoryByIdHappyFlow() throws
            Exception
    {

        Integer id = 2004;
        InventoryDetailResponseDto inventory = new InventoryDetailResponseDto();
        inventory.setInventoryId(id);
        inventory.setProductId(1001);
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(3);
        inventory.setAvailable(7);

        when(inventoryService.getInventoryById(id))
                .thenReturn(inventory);

        mockMvc.perform(get("/inventory/{inventoryId}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inventoryId").value(2004))
                .andExpect(jsonPath("$.productId").value(1001))
                .andExpect(jsonPath("$.totalQuantity").value(10))
                .andExpect(jsonPath("$.reservedQuantity").value(3))
                .andExpect(jsonPath("$.available").value(7));

    }

    @ParameterizedTest //for many invalid parameters
    @ValueSource(strings = {"abc", "1999", "-5"})
    void getInventoryById_invalidId(String id)
            throws Exception
    {
        mockMvc.perform(get("/inventory/{inventoryId}", id))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }

    @Test
    void getInventoryById_validId_butInventoryNotFound()
        throws Exception
    {
        when(inventoryService.getInventoryById(9999))
                .thenThrow(new InventoryNotFoundException());

        mockMvc.perform(get("/inventory/{inventoryId}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Inventory with this id not found!"));
    }
}
