package com.example.order_flow.inventory.unit;

import com.example.order_flow.dto.inventory.ChangeTotalQuantityDto;
import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.exceptions.InvalidQuantityChangeException;
import com.example.order_flow.exceptions.InventoryNotFoundForProductException;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryMovementService;
import com.example.order_flow.service.InventoryService;
import com.example.order_flow.utils.records.InventoryResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChangeInventoryTotalQuantityUnitTests {
    @Mock
    private InventoryRepository inventoryRepository;
    @Mock
    private InventoryMovementService movementService;
    @Mock
    private ProductRepository productRepository;

    private InventoryService service;
    private final Clock clock = Clock.fixed(
            Instant.parse("2026-11-01T10:00:00Z"),
            ZoneOffset.UTC
    );

    @BeforeEach
    void setUp(){
        service = new InventoryService(inventoryRepository,
                productRepository, movementService, clock);
    }

    @Test
    void changeInventoryTotalQuantityHappyFlow(){
        Integer pid = 1001;
        Integer iid = 2001;
        Integer amount = 5; //or negative

        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setProductId(pid);
        dto.setAmount(amount);

        Inventory inventory = new Inventory(iid);
        inventory.setProductId(pid);
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(3);

        given(inventoryRepository.findByProductId(dto.getProductId())).
                willReturn(Optional.of(inventory));

        when(movementService.createInventoryMovement(any(CreateMovementDto.class)))
                .thenReturn(5001);
        when(inventoryRepository.changeTotalQuantity(anyInt(), anyInt()))
                .thenReturn(1);

        //act
        InventoryResult result = service.changeTotalQuantity(dto);

        assertEquals(2001 , result.inventory());
        assertEquals(5001, result.inventoryMovement());


        verify(inventoryRepository).changeTotalQuantity(2001, 5);
        ArgumentCaptor<CreateMovementDto> captor =
                ArgumentCaptor.forClass(CreateMovementDto.class);

        verify(movementService).createInventoryMovement(captor.capture());
        assertNull(captor.getValue().getOrderId());
        assertEquals(pid, captor.getValue().getProductId());
        assertEquals(amount, captor.getValue().getPhysicalChange());
        assertEquals(0, captor.getValue().getReservedChange());
        assertEquals(LocalDateTime.now(clock), captor.getValue().getCreatedAt());
        assertEquals(MovementReason.CHANGE_TOTAL_QUANTITY,
                captor.getValue().getReason());
    }

    @Test //new amount is less than reservation
    void changeTotalQuantity_whenUpdateAffectsNoRows_throwsInvalidQuantityChange(){
        Integer pid = 1001;
        Integer iid = 2001;
        Integer amount = -5;

        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setAmount(amount);
        dto.setProductId(pid);

        Inventory inventory = new Inventory(iid);
        inventory.setProductId(pid);
        inventory.setTotalQuantity(7);
        inventory.setReservedQuantity(3);

        given(inventoryRepository.findByProductId(pid)).
                willReturn(Optional.of(inventory));
        
        when(inventoryRepository.changeTotalQuantity(iid, -5))
                .thenReturn(0);

        //act
        assertThrows(InvalidQuantityChangeException.class,
                () -> service.changeTotalQuantity(dto));

        verify(inventoryRepository).changeTotalQuantity(2001, -5);
        verify(movementService, never())
                .createInventoryMovement(any(CreateMovementDto.class));
    }

    @Test //inventory not found
    void inventoryNotFoundForThisProductTest(){
        Integer pid = 20000;
        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setAmount(1);
        dto.setProductId(20000);

        given(inventoryRepository.findByProductId(pid)).
                willReturn(Optional.empty());

        assertThrows(InventoryNotFoundForProductException.class,
                () -> service.changeTotalQuantity(dto));

        verify(inventoryRepository, never())
                .changeTotalQuantity(anyInt(), anyInt());
        verify(movementService, never())
                .createInventoryMovement(any(CreateMovementDto.class));
    }

}
