package com.example.order_flow.inventory.web;

import com.example.order_flow.controller.InventoryController;
import com.example.order_flow.dto.inventory.InventoryDetailResponseDto;
import com.example.order_flow.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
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
    void getAllInventories_returnsPagedJson() throws Exception{

        InventoryDetailResponseDto i1 = new InventoryDetailResponseDto();
        i1.setInventoryId(2004);
        i1.setProductId(1001);
        i1.setTotalQuantity(10);
        i1.setReservedQuantity(3);
        i1.setAvailable(7);

        when(inventoryService.getAllInventories(any(Pageable.class)))
                .thenReturn(pagedOf(List.of(i1), 0, 20, 21));

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].inventoryId")
                        .value(2004))
                .andExpect(jsonPath("$.content[0].productId")
                        .value(1001))
                .andExpect(jsonPath("$.content[0].totalQuantity")
                        .value(10))
                .andExpect(jsonPath("$.content[0].reservedQuantity")
                        .value(3))
                .andExpect(jsonPath("$.content[0].available").value(7))
                .andExpect(jsonPath("$.page.totalElements").value(21))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }

    @Test
    void getAllInventories_usesDefaultPageAndSize_andPassesExplicitParams() throws Exception{
        when(inventoryService.getAllInventories(any(Pageable.class)))
                .thenReturn(pagedOf(List.of(), 0, 20, 0));

        mockMvc.perform(get("/inventory")).andExpect(status().isOk());
        mockMvc.perform(get("/inventory").param("page","2")
                .param("size", "5")).andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(inventoryService, times(2))
                .getAllInventories(captor.capture());

        assertEquals(0, captor.getAllValues().get(0).getPageNumber());
        assertEquals(20, captor.getAllValues().get(0).getPageSize());
        assertEquals(2, captor.getAllValues().get(1).getPageNumber());
        assertEquals(5, captor.getAllValues().get(1).getPageSize());
    }

    @Test
    void getAllInventories_whenEmpty_returns200WithEmptyContent() throws Exception {
        when(inventoryService.getAllInventories(any(Pageable.class)))
                .thenReturn(pagedOf(List.of(), 0, 20, 0));

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    //------------------helpers--------------------
    private static PagedModel<InventoryDetailResponseDto> pagedOf(
            List<InventoryDetailResponseDto> content, int page, int size, long total) {
        return new PagedModel<>(new PageImpl<>(content, PageRequest.of(page, size), total));
    }
}
