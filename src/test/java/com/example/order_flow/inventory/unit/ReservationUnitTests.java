package com.example.order_flow.inventory.unit;

import com.example.order_flow.dto.inventory.ReservationChangeDto;
import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.exceptions.*;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryMovementService;
import com.example.order_flow.service.InventoryService;
import com.example.order_flow.utils.records.InventoryResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationUnitTests {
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

    @Test //*
    void reservationHappyFlow(){
        Integer pid = 1001;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(3);

        Inventory inventory = new Inventory(2008);
        inventory.setProductId(pid);
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(3);

        given(inventoryRepository.findByProductId(pid)).
                willReturn(Optional.of(inventory));
        when(movementService.createInventoryMovement(any(CreateMovementDto.class)))
                .thenReturn(5001);
        when(inventoryRepository.reserveQuantity(2008, 3))
                .thenReturn(1);

        //act
        InventoryResult result = service.reservation(pid, dto);

        assertNotNull(result);
        assertEquals(2008, result.inventory());
        assertEquals(5001, result.inventoryMovement());

        verify(inventoryRepository).findByProductId(pid);
        verify(inventoryRepository).
                reserveQuantity(2008, 3);

        ArgumentCaptor<CreateMovementDto> captor =
                ArgumentCaptor.forClass(CreateMovementDto.class);

        verify(movementService).createInventoryMovement(captor.capture());
        assertEquals(3001, captor.getValue().getOrderId());
        assertEquals(pid, captor.getValue().getProductId());
        assertEquals(0, captor.getValue().getPhysicalChange());
        assertEquals(3, captor.getValue().getReservedChange());
        assertEquals(LocalDateTime.of(2026, 11, 1, 10, 0),
                captor.getValue().getCreatedAt());
        assertEquals(MovementReason.RESERVATION, captor.getValue().getReason());
    }

    //when raw not update in db
    @Test //*
    void updateInventoryFailTest(){
        Integer pid = 1001;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(3);

        Inventory inventory = new Inventory(2008);
        inventory.setProductId(pid);
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(3);

        given(inventoryRepository.findByProductId(pid)).
                willReturn(Optional.of(inventory));
        when(inventoryRepository.reserveQuantity(2008, 3))
                .thenReturn(0);

        //act
        assertThrows(InvalidReservationAmountException.class,
                () -> service.reservation(pid, dto));


        verify(inventoryRepository).findByProductId(pid);
        verify(inventoryRepository).
                reserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(
                any(CreateMovementDto.class));
    }

    //zero or negative reservation amount *
    @Test
    void nullReservationAmountTest(){
        Integer pid = 1001;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);

        //act
        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.reservation(pid, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
        verify(inventoryRepository, never()).reserveQuantity(anyInt(), anyInt());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void negativeOrZeroReservationAmountTest(int amount){
        Integer pid = 1001;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(amount);

        //act
        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.reservation(pid, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
        verify(inventoryRepository, never()).reserveQuantity(anyInt(), anyInt());
    }

    //null product id *
    @Test
    void nullProductIdTest(){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(3);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.reservation(null, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
        verify(inventoryRepository, never()).reserveQuantity(anyInt(), anyInt());
    }

    //invalid product id *
    @ParameterizedTest
    @ValueSource(ints = {-1, 999})
    void invalidProductIdTest(int productId){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(3);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.reservation(productId, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
        verify(inventoryRepository, never()).reserveQuantity(anyInt(), anyInt());
    }

    //not found inventory for this product in inventory table *
    @Test
    void notFoundInventoryForProductTest(){
        Integer pid = 16000;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(3);

        given(inventoryRepository.findByProductId(pid))
                .willReturn(Optional.empty());

        assertThrows(InventoryNotFoundForProductException.class,
                () -> service.reservation(pid, dto));

        verify(inventoryRepository).findByProductId(anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
        verify(inventoryRepository, never()).reserveQuantity(anyInt(), anyInt());
    }

    //null reserve dto
    @Test
    void nullEntryDtoClass(){
        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.reservation(1001, null));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
        verify(inventoryRepository, never()).reserveQuantity(anyInt(), anyInt());
    }

    //invalid or null order id
    @ParameterizedTest
    @ValueSource(ints = {-1, 2999})
    void reservationInvalidOrderId(int orderId){
        Integer pid = 1001;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(orderId);
        dto.setReserveAmount(3);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.reservation(pid, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
        verify(inventoryRepository, never()).reserveQuantity(anyInt(), anyInt());
    }

    @Test
    void nullOrderId(){
        Integer pid = 1001;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setReserveAmount(3);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.reservation(pid, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
        verify(inventoryRepository, never()).reserveQuantity(anyInt(), anyInt());
    }
}
