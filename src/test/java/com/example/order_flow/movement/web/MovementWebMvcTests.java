package com.example.order_flow.movement.web;

import com.example.order_flow.controller.InventoryMovementController;
import com.example.order_flow.dto.movement.InventoryMovementResponseDto;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.service.InventoryMovementService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryMovementController.class)
public class MovementWebMvcTests {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private InventoryMovementService movementService;

    //---------------GET /movement tests--------------------

    @Test
    void getAllMovements_ReturnPagedJson() throws Exception{
        InventoryMovementResponseDto dto = responseDto(5001, 3001,1001,
                0, 2, MovementReason.RESERVATION);

        when(movementService.getAllMovements(any(Pageable.class)))
                .thenReturn(pagedOf(List.of(dto), 0, 20, 21));

        mockMvc.perform(get("/movement"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].inventoryMovementId").value(5001))  // ADAPT: نام فیلدهای JSON
                .andExpect(jsonPath("$.content[0].orderId").value(3001))
                .andExpect(jsonPath("$.content[0].productId").value(1001))
                .andExpect(jsonPath("$.content[0].physicalChange").value(0))
                .andExpect(jsonPath("$.content[0].reservedChange").value(2))
                .andExpect(jsonPath("$.content[0].reason").value("RESERVATION"))
                .andExpect(jsonPath("$.page.totalElements").value(21))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }

    @Test
    void getAllMovements_withoutParams_usesDefaultPageAndSize() throws Exception{
        //without request parameters service should return page 0 with size 20(default)
        when(movementService.getAllMovements(any(Pageable.class)))
                .thenReturn(pagedOf(List.of(), 0, 20, 0));

        mockMvc.perform(get("/movement")).andExpect(status().isOk());

        Pageable sent = capturedPageableOfGetAll();
        assertEquals(0, sent.getPageNumber());
        assertEquals(20, sent.getPageSize());
    }

    @Test
    void getAllMovements_withExplicitParams_passesThemToService()
        throws Exception {
        //without request parameters should return page and size that request
        when(movementService.getAllMovements(any(Pageable.class)))
                .thenReturn(pagedOf(List.of(), 2, 5, 0));

        mockMvc.perform(get("/movement").param("page", "2")
                .param("size", "5")).andExpect(status().isOk());

        Pageable sent = capturedPageableOfGetAll();
        assertEquals(2, sent.getPageNumber());
        assertEquals(5, sent.getPageSize());
    }

    //------------------GET /movement/{productId} Tests-----------------

    @Test
    void getMovementsByProductId_returnsPagedJson_andPassesArgumentsToService()
        throws Exception {
        InventoryMovementResponseDto dto = responseDto(5002, 3001, 1001,
                        0, -2, MovementReason.CANCEL_RESERVATION);
        when(movementService.getMovementListByProductId(eq(1001), any(Pageable.class)))
                .thenReturn(pagedOf(List.of(dto), 1, 10, 11));

        mockMvc.perform(get("/movement/{productId}", 1001)
                        .param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].inventoryMovementId")
                        .value(5002))
                .andExpect(jsonPath("$.content[0].reservedChange")
                        .value(-2))
                .andExpect(jsonPath("$.content[0].reason")
                        .value("CANCEL_RESERVATION"))
                .andExpect(jsonPath("$.page.number").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(11));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(movementService).getMovementListByProductId(eq(1001), captor.capture());
        assertEquals(1, captor.getValue().getPageNumber());
        assertEquals(10, captor.getValue().getPageSize());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "999", "abc"})
    void getMovementsByProductId_invalidProductId_returns400(String productId) throws Exception{
        mockMvc.perform(get("/movement/{productId}", productId))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(movementService);
    }

    @Test
    void getMovementsByProductId_whenNoMovements_returns200WithEmptyContent() throws Exception {
        when(movementService.getMovementListByProductId(eq(1001), any(Pageable.class)))
                .thenReturn(pagedOf(List.of(), 0, 20, 0));

        mockMvc.perform(get("/movement/{productId}", 1001))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void getAllMovements_withOutOfRangeParams_fallsBackToDefaults() throws Exception {
        when(movementService.getAllMovements(any(Pageable.class)))
                .thenReturn(pagedOf(List.of(), 0, 20, 0));

        mockMvc.perform(get("/movement").param("page", "-1")
                        .param("size", "0"))
                .andExpect(status().isOk());

        Pageable sent = capturedPageableOfGetAll();
        assertEquals(0, sent.getPageNumber());
        assertEquals(20, sent.getPageSize());
    }

    //--------------helpers--------------
    private Pageable capturedPageableOfGetAll(){
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(movementService).getAllMovements(captor.capture());
        return captor.getValue();
    }

    private static PagedModel<InventoryMovementResponseDto> pagedOf(
            List<InventoryMovementResponseDto> content, int page, int size, long total) {
        return new PagedModel<>(new PageImpl<>(content, PageRequest.of(page, size), total));
    }

    private InventoryMovementResponseDto responseDto(Integer movementId,
                                                     Integer orderId, Integer productId,
                                                     Integer physicalChange, Integer reservedChange,
                                                     MovementReason reason) {
        InventoryMovementResponseDto dto = new InventoryMovementResponseDto();
        dto.setInventoryMovementId(movementId);
        dto.setOrderId(orderId);
        dto.setProductId(productId);
        dto.setPhysicalChange(physicalChange);
        dto.setReservedChange(reservedChange);
        dto.setCreatedAt(LocalDateTime.of(2026, 11, 1, 10, 0));
        dto.setReason(reason);
        return dto;
    }
}
