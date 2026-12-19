package com.example.order_flow.inventory.unit;

import com.example.order_flow.dto.inventory.CreateInventoryDto;
import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.exceptions.InventoryProductExistException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryMovementService;
import com.example.order_flow.service.InventoryService;
import com.example.order_flow.utils.records.InventoryResult;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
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
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateInventoryUnitTests {
    @Mock
    private InventoryRepository inventoryRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private InventoryMovementService movementService;

    private final int PRODUCT_ID = 1001;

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
    void createInitialInventoryHappyFlow(){
        //Arrange
        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(PRODUCT_ID);
        dto.setTotalQuantity(10);

        when(productRepository.existsById(PRODUCT_ID)).thenReturn(true);
        when(inventoryRepository.existsByProductId(PRODUCT_ID)).thenReturn(false);

        when(inventoryRepository.save(any(Inventory.class)))
                .thenAnswer(invocation -> {
                    Inventory save = invocation.getArgument(0);
                    save.setInventoryId(2000);
                    return save;
                });

        when(movementService.createInventoryMovement(any(CreateMovementDto.class)))
                .thenReturn(5000);

        //Act
        InventoryResult result = service.createInventory(dto);

        //Assert
        ArgumentCaptor<CreateMovementDto> captor = ArgumentCaptor
                .forClass(CreateMovementDto.class);

        verify(movementService).createInventoryMovement(captor.capture());
        assertNull(captor.getValue().getOrderId());
        assertEquals(PRODUCT_ID, captor.getValue().getProductId());
        assertEquals(10, captor.getValue().getPhysicalChange());
        assertEquals(0, captor.getValue().getReservedChange());
        assertEquals(LocalDateTime.of(2026, 11, 1, 10, 0),
                captor.getValue().getCreatedAt());
        assertEquals(MovementReason.INITIAL_STOCK, captor.getValue().getReason());

        assertNotNull(result);
        assertEquals(2000, result.inventory());
        assertEquals(5000, result.inventoryMovement());

        verify(productRepository).existsById(PRODUCT_ID);
        verify(inventoryRepository).save(any(Inventory.class));
    }

    @Test
    void createInitialInventoryZeroTotalQuantityHappyFlow(){
        //Arrange
        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(PRODUCT_ID);
        dto.setTotalQuantity(0);

        when(productRepository.existsById(PRODUCT_ID)).thenReturn(true);
        when(inventoryRepository.existsByProductId(PRODUCT_ID)).thenReturn(false);

        when(inventoryRepository.save(any(Inventory.class)))
                .thenAnswer(invocation -> {
                    Inventory save = invocation.getArgument(0);
                    save.setInventoryId(2000);
                    return save;
                });

        //Act
        InventoryResult result = service.createInventory(dto);

        assertNotNull(result);
        assertEquals(2000, result.inventory());
        assertNull(result.inventoryMovement());

        verify(productRepository).existsById(PRODUCT_ID);
        verify(inventoryRepository).save(any(Inventory.class));
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }

    @Test
    void productNotFoundTest(){
        //Arrange
        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(99999);
        dto.setTotalQuantity(10);

        when(productRepository.existsById(99999)).thenReturn(false);

        assertThrows(ProductNotFoundException.class,
                () -> service.createInventory(dto));

        verify(productRepository).existsById(99999);
        verify(inventoryRepository, never()).save(any(Inventory.class));
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }

    @Test
    void repetitiveProductIdTest(){
        //Arrange
        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(PRODUCT_ID);
        dto.setTotalQuantity(10);

        when(productRepository.existsById(PRODUCT_ID)).thenReturn(true);
        when(inventoryRepository.existsByProductId(PRODUCT_ID)).thenReturn(true);

        //Act
        assertThrows(InventoryProductExistException.class,
                () -> service.createInventory(dto));


        verify(productRepository).existsById(PRODUCT_ID);
        verify(inventoryRepository, never()).save(any(Inventory.class));
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }
}
