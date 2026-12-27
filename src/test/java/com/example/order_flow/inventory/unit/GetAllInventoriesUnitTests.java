package com.example.order_flow.inventory.unit;

import com.example.order_flow.dto.inventory.InventoryDetailResponseDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.web.PagedModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetAllInventoriesUnitTests {
    @Mock
    private InventoryRepository inventoryRepository;
    @InjectMocks
    private InventoryService service;

    @Test
    void getAllInventories_mapsEntitiesAndPageMetadata(){
        Inventory i1 = new Inventory(2004);
        i1.setTotalQuantity(10);
        i1.setReservedQuantity(1);
        i1.setProductId(1002);

        Page<Inventory> page = new PageImpl<>(List.of(i1),
                PageRequest.of(1, 5),11);
        when(inventoryRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedModel<InventoryDetailResponseDto> result =
                service.getAllInventories(PageRequest.of(1, 5));

        assertEquals(1, result.getContent().size());
        assertEquals(2004, result.getContent().get(0).getInventoryId());
        assertEquals(1002, result.getContent().get(0).getProductId());
        assertEquals(3, result.getMetadata().totalPages());
        assertEquals(11, result.getMetadata().totalElements());
        assertEquals(10, result.getContent().get(0).getTotalQuantity());
        assertEquals(1, result.getContent().get(0).getReservedQuantity());
        assertEquals(9, result.getContent().get(0).getAvailable());
    }

    @Test
    void getAllInventories_keepsPageAndSize_butForcesSortByInventoryId(){
        when(inventoryRepository.findAll(any(Pageable.class)))
                .thenReturn(Page.empty());

        service.getAllInventories(PageRequest.of(2, 5,
                Sort.by("totalQuantity"))); //this should ignore client's sort

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(inventoryRepository).findAll(captor.capture());
        Pageable captured = captor.getValue();

        assertEquals(2, captured.getPageNumber());
        assertEquals(5, captured.getPageSize());
        assertEquals(Sort.Direction.DESC,
                captured.getSort().getOrderFor("inventoryId").getDirection());
        assertNull(captured.getSort().getOrderFor("totalQuantity"));
    }

    @Test
    void getAllInventories_whenNoInventories_returnsEmptyPage() {
        when(inventoryRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        PagedModel<InventoryDetailResponseDto> result =
                service.getAllInventories(PageRequest.of(0, 20));

        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getMetadata().totalElements());
    }
}
