package com.example.order_flow.inventory.unit;

import com.example.order_flow.dto.inventory.ReservationChangeDto;
import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.InvalidReservationAmountException;
import com.example.order_flow.exceptions.InventoryFailException;
import com.example.order_flow.exceptions.InventoryNotFoundForProductException;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
public class CancelReserveUnitTests {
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
    void cancelReserveInventoryHappyFlow(){
        Integer pid = 1001;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(5);

        Inventory inventory = new Inventory(2009);
        inventory.setProductId(pid);
        inventory.setTotalQuantity(15);
        inventory.setReservedQuantity(9);

        given(inventoryRepository.findByProductId(pid))
                .willReturn(Optional.of(inventory));

        when(movementService.createInventoryMovement(any(CreateMovementDto.class)))
                .thenReturn(5014);

        when(inventoryRepository.cancelReserveQuantity(2009, 5))
                .thenReturn(1);

        //act
        InventoryResult result = service.cancelReservation(pid, dto);

        assertNotNull(result);
        assertEquals(2009, result.inventory());
        assertEquals(5014, result.inventoryMovement());

        verify(inventoryRepository).findByProductId(pid);
        verify(inventoryRepository).cancelReserveQuantity(2009, 5);

        ArgumentCaptor<CreateMovementDto> captor =
                ArgumentCaptor.forClass(CreateMovementDto.class);

        verify(movementService).createInventoryMovement(captor.capture());
        assertEquals(3001, captor.getValue().getOrderId());
        assertEquals(pid, captor.getValue().getProductId());
        assertEquals(0, captor.getValue().getPhysicalChange());
        assertEquals(-5, captor.getValue().getReservedChange());
        assertEquals(LocalDateTime.of(
                2026, 11, 1, 10,0,0),
                captor.getValue().getCreatedAt());
        assertEquals(MovementReason.CANCEL_RESERVATION, captor.getValue().getReason());
    }

    //when raw not update in db
    @Test
    void cancelReservation_whenUpdateAffectsNoRows_throwsInvalidReservationAmount(){
        Integer pid = 1001;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(3);

        Inventory inventory = new Inventory(2008);
        inventory.setProductId(pid);
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(2);

        given(inventoryRepository.findByProductId(pid)).
                willReturn(Optional.of(inventory));
        when(inventoryRepository.cancelReserveQuantity(anyInt(), anyInt()))
                .thenReturn(0);

        //act
        assertThrows(InvalidReservationAmountException.class,
                () -> service.cancelReservation(pid, dto));


        verify(inventoryRepository).findByProductId(pid);
        verify(inventoryRepository).
                cancelReserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(
                any(CreateMovementDto.class));
    }

    //null or invalid amount
    @Test
    void nullCancelReserveAmount(){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.cancelReservation(1001, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(inventoryRepository, never()).
                cancelReserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void invalidCancelReserveAmount(int amount){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(amount);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.cancelReservation(1001, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(inventoryRepository, never()).
                cancelReserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }

    //null product id
    @Test
    void nullProductIdTest(){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(3);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.cancelReservation(null, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(inventoryRepository, never()).
                cancelReserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }

    //invalid product id
    @ParameterizedTest
    @ValueSource(ints = {-1, 999})
    void invalidProductIdTest(int productId){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(3);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.cancelReservation(productId, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(inventoryRepository, never()).
                cancelReserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }


    //not found inventory for this product in inventory table
    @Test
    void notFoundInventoryForProductTest(){
        Integer pid = 16000;
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(3001);
        dto.setReserveAmount(3);

        given(inventoryRepository.findByProductId(pid))
                .willReturn(Optional.empty());

        assertThrows(InventoryNotFoundForProductException.class,
                () -> service.cancelReservation(pid, dto));

        verify(inventoryRepository).findByProductId(pid);
        verify(inventoryRepository, never()).
                cancelReserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }

    //null order id
    @Test
    void nullOrderIdTest(){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setReserveAmount(3);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.cancelReservation(1001, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(inventoryRepository, never()).
                cancelReserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }

    //invalid order id
    @ParameterizedTest
    @ValueSource(ints = {-1, 2999})
    void invalidOrderIdTest(int orderId){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(orderId);
        dto.setReserveAmount(3);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.cancelReservation(1001, dto));

        verify(inventoryRepository, never()).findByProductId(anyInt());
        verify(inventoryRepository, never()).
                cancelReserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }

    @Test
    void nullEntryDto(){
        Integer pid = 1001;

        assertThrows(IllegalOrNullArgumentException.class,
                () -> service.cancelReservation(pid, null));

        verify(inventoryRepository, never()).findByProductId(pid);
        verify(inventoryRepository, never()).
                cancelReserveQuantity(anyInt(), anyInt());
        verify(movementService, never()).createInventoryMovement(any(CreateMovementDto.class));
    }
}
