package com.example.order_flow.movement.unit;

import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.exceptions.*;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryMovementService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateInventoryMovementUnitTest {
    @Mock
    private InventoryMovementRepository movementRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private InventoryMovementService movementService;
    private static final LocalDateTime T =
            LocalDateTime.of(2026, 11, 1, 10, 0);

    //null dto
    @Test
    void nullCreateMovementDto(){
        assertThrows(IllegalOrNullArgumentException.class,
                () -> movementService.createInventoryMovement(null));

        verify(orderRepository,never()).existsById(anyInt());
        verify(productRepository,never()).existsById(anyInt());
        verify(movementRepository,never()).save(any(InventoryMovement.class));
    }

    //null or invalid product id
    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-1, 999})
    void productIdNegativeOrInvalid(Integer productId){
        CreateMovementDto dto = dto(3001, productId, 0, 2,
                T, MovementReason.RESERVATION);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> movementService.createInventoryMovement(dto));

        verify(orderRepository,never()).existsById(anyInt());
        verify(productRepository,never()).existsById(anyInt());
        verify(movementRepository,never()).save(any(InventoryMovement.class));
    }

    //invalid movement dto
    @Test
    void invalidCreateMovementDto(){
        CreateMovementDto dto = dto(3001, 1001, 0, -2,
                T, MovementReason.RESERVATION);

        assertThrows(InvalidMovementException.class,
                () -> movementService.createInventoryMovement(dto));

        verify(orderRepository,never()).existsById(anyInt());
        verify(productRepository,never()).existsById(anyInt());
        verify(movementRepository,never()).save(any(InventoryMovement.class));
    }

    //product not found
    @Test
    void productNotFound(){
        Integer productId = 99999;
        CreateMovementDto dto = dto(3001, productId, 0, 2,
                T, MovementReason.RESERVATION);

        given(productRepository.existsById(productId))
                .willReturn(false);

        assertThrows(ProductNotFoundException.class,
                () -> movementService.createInventoryMovement(dto));

        verify(orderRepository,never()).existsById(anyInt());
        verify(productRepository).existsById(productId);
        verify(movementRepository,never()).save(any(InventoryMovement.class));
    }

    //not null order not exists
    @Test
    void orderIdIsNotNull_ButOrderNotExists(){
        Integer productId = 1001;
        Integer orderId = 88888;

        CreateMovementDto dto = dto(orderId, productId, 0, 2,
                T, MovementReason.RESERVATION);

        given(productRepository.existsById(productId))
                .willReturn(true);
        given(orderRepository.existsById(orderId))
                .willReturn(false);

        assertThrows(OrderNotFoundException.class,
                () -> movementService.createInventoryMovement(dto));

        verify(orderRepository).existsById(orderId);
        verify(productRepository).existsById(productId);
        verify(movementRepository,never()).save(any(InventoryMovement.class));
    }

    @Test
    void successCreateMovement_NotNullOrder(){
        Integer productId = 1001;
        Integer orderId = 3001;

        CreateMovementDto dto = dto(orderId, productId, 0, 2,
                T, MovementReason.RESERVATION);

        given(productRepository.existsById(productId))
                .willReturn(true);
        given(orderRepository.existsById(orderId))
                .willReturn(true);
        when(movementRepository.save(any(InventoryMovement.class)))
                .thenAnswer(invocation -> {
                    InventoryMovement result = invocation.getArgument(0);
                    result.setInventoryMovementId(5001);
                    return result;
                });

        Integer movementId = movementService.createInventoryMovement(dto);

        //asserts
        assertEquals(5001, movementId);

        ArgumentCaptor<InventoryMovement> captor =
                ArgumentCaptor.forClass(InventoryMovement.class);

        verify(movementRepository).save(captor.capture());
        assertEquals(orderId, captor.getValue().getOrderId());
        assertEquals(productId, captor.getValue().getProductId());
        assertEquals(0, captor.getValue().getPhysicalChange());
        assertEquals(2, captor.getValue().getReservedChange());
        assertEquals(T, captor.getValue().getCreatedAt());
        assertEquals(MovementReason.RESERVATION, captor.getValue().getReason());

        verify(orderRepository).existsById(orderId);
        verify(productRepository).existsById(productId);
    }

    @Test
    void successCreateMovement_nullOrder(){
        Integer productId = 1001;

        CreateMovementDto dto = dto(null, productId, 2, 0,
                T, MovementReason.INITIAL_STOCK);

        given(productRepository.existsById(productId))
                .willReturn(true);
        when(movementRepository.save(any(InventoryMovement.class)))
                .thenAnswer(invocation -> {
                    InventoryMovement result = invocation.getArgument(0);
                    result.setInventoryMovementId(5001);
                    return result;
                });

        Integer movementId = movementService.createInventoryMovement(dto);

        //asserts
        assertEquals(5001, movementId);

        ArgumentCaptor<InventoryMovement> captor =
                ArgumentCaptor.forClass(InventoryMovement.class);

        verify(movementRepository).save(captor.capture());
        assertNull(captor.getValue().getOrderId());
        assertEquals(productId, captor.getValue().getProductId());
        assertEquals(2, captor.getValue().getPhysicalChange());
        assertEquals(0, captor.getValue().getReservedChange());
        assertEquals(T, captor.getValue().getCreatedAt());
        assertEquals(MovementReason.INITIAL_STOCK, captor.getValue().getReason());

        verify(orderRepository, never()).existsById(anyInt());
        verify(productRepository).existsById(productId);
    }

    //duplicate
    @Test
    void duplicateMovement_isTranslatedToDomainException_andKeepsOriginalCause(){
        Integer productId = 1001;
        Integer orderId = 3001;

        CreateMovementDto dto = dto(orderId, productId, 0, 2,
                T, MovementReason.RESERVATION);

        given(productRepository.existsById(productId))
                .willReturn(true);
        given(orderRepository.existsById(orderId))
                .willReturn(true);

        DuplicateKeyException original = new DuplicateKeyException("dup");
        when(movementRepository.save(any(InventoryMovement.class)))
                .thenThrow(original);

        DuplicateMovementException e = assertThrows(DuplicateMovementException.class,
                () -> movementService.createInventoryMovement(dto));

        assertEquals(original, e.getCause());
        verify(movementRepository).save(any(InventoryMovement.class));
    }

    @Test
    void otherIntegrityViolation_isNotTranslatedToDuplicate(){
        Integer productId = 1001;
        Integer orderId = 3001;

        CreateMovementDto dto = dto(orderId, productId, 0, 2,
                T, MovementReason.RESERVATION);

        given(productRepository.existsById(productId))
                .willReturn(true);
        given(orderRepository.existsById(orderId))
                .willReturn(true);

        DataIntegrityViolationException original = new DataIntegrityViolationException("fk");
        when(movementRepository.save(any(InventoryMovement.class)))
                .thenThrow(original);

        DataIntegrityViolationException e = assertThrows(DataIntegrityViolationException.class,
                () -> movementService.createInventoryMovement(dto));

        assertSame(original, e);
        verify(movementRepository).save(any(InventoryMovement.class));
    }

    //------------------------
    private static CreateMovementDto dto(Integer orderId, Integer productId, Integer physicalChange,
                                         Integer reservedChange, LocalDateTime createdAt,
                                         MovementReason reason)
    {
        CreateMovementDto dto = new CreateMovementDto();
        dto.setOrderId(orderId);
        dto.setProductId(productId);
        dto.setPhysicalChange(physicalChange);
        dto.setReservedChange(reservedChange);
        dto.setCreatedAt(createdAt);
        dto.setReason(reason);
        return dto;
    }
}
