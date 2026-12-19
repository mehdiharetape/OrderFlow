package com.example.order_flow.inventory.web;

import com.example.order_flow.controller.InventoryController;
import com.example.order_flow.dto.inventory.CreateInventoryDto;
import com.example.order_flow.exceptions.InventoryProductExistException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.service.InventoryService;
import com.example.order_flow.utils.records.InventoryResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
public class CreateInventoryWebMvcTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private InventoryService inventoryService;

    private final int PRODUCT_ID = 1001;

    @Test
    public void createInventory_NotZeroQuantity() throws Exception{

        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(PRODUCT_ID);
        dto.setTotalQuantity(10);

        when(inventoryService.createInventory(dto))
                .thenReturn(new InventoryResult(2000, 5000));

        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(content().string("inventory with id '2000' and " +
                        "inventory movement with id '5000' created!"));

    }

    @Test
    public void createInventory_ZeroQuantity() throws Exception{

        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(PRODUCT_ID);
        dto.setTotalQuantity(0);

        when(inventoryService.createInventory(dto))
                .thenReturn(new InventoryResult(2000, null));

        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(content().string("inventory created with id '2000' and " +
                        "with no inventory movement!"));

    }

    @Test
    void createInventory_invalidDto() throws Exception{

        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(PRODUCT_ID);
        dto.setTotalQuantity(-1);

        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inventoryService);
    }

    @Test
    void createInventory_productNotFound() throws Exception{

        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(900000);
        dto.setTotalQuantity(10);

        when(inventoryService.createInventory(dto))
                .thenThrow(new ProductNotFoundException());

        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product not found!"));

    }

    @Test
    void createInventory_duplicatedInventoryForProduct() throws Exception{

        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(PRODUCT_ID);
        dto.setTotalQuantity(10);

        when(inventoryService.createInventory(dto))
                .thenThrow(new InventoryProductExistException());

        mockMvc.perform(post("/inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(content()
                        .string("Inventory for this product already exist!"));

    }
}
