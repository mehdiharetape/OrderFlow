package com.example.order_flow.inventory.web;

import com.example.order_flow.controller.InventoryController;
import com.example.order_flow.dto.inventory.InventoryDetailResponseDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
public class GetAllInventoriesWebMvcTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private InventoryService inventoryService;

    @Test
    void getAllInventoriesHappyFlow() throws Exception{

        InventoryDetailResponseDto i1 = new InventoryDetailResponseDto();
        i1.setInventoryId(2004);
        i1.setProductId(1001);
        i1.setTotalQuantity(10);
        i1.setReservedQuantity(3);
        i1.setAvailable(7);

        InventoryDetailResponseDto i2 = new InventoryDetailResponseDto();
        i2.setInventoryId(2005);
        i2.setProductId(1002);
        i2.setTotalQuantity(9);
        i2.setReservedQuantity(5);
        i2.setAvailable(4);

        when(inventoryService.getAllInventories())
                .thenReturn(List.of(i1, i2));

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].inventoryId",
                        containsInAnyOrder(2004, 2005)))
                .andExpect(jsonPath("$[*].productId",
                        containsInAnyOrder(1001, 1002)))
                .andExpect(jsonPath("$[*].totalQuantity",
                        containsInAnyOrder(10,9)))
                .andExpect(jsonPath("$[*].reservedQuantity",
                        containsInAnyOrder(3, 5)))
                .andExpect(jsonPath("$[*].available",
                        containsInAnyOrder(7, 4)));
    }

}
