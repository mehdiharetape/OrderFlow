package com.example.order_flow.movement.unit;

import com.example.order_flow.dto.movement.InventoryMovementResponseDto;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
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
import org.springframework.data.domain.*;
import org.springframework.data.web.PagedModel;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovementQueryUnitTests {

    @Mock
    private InventoryMovementRepository movementRepository;
    @InjectMocks
    private InventoryMovementService movementService;

    private static final LocalDateTime T =
            LocalDateTime.of(2026, 11, 1, 10, 0);


    @Test
    void getAllMovements_keepsPageAndSize_butForcesNewestFirstSort() {
        when(movementRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        movementService.getAllMovements(PageRequest.of(2, 5,
                Sort.by("reason")));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(movementRepository).findAll(captor.capture());
        assertPageAndNewestFirst(captor.getValue());
    }

    @Test
    void getMovementListByProductId_keepsPageAndSize_butForcesNewestFirstSort(){
        when(movementRepository.findByProductId(eq(1001), any(Pageable.class)))
                .thenReturn(Page.empty());

        movementService.getMovementListByProductId(1001,
                PageRequest.of(2, 5, Sort.by("reason")));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(movementRepository).findByProductId(eq(1001), captor.capture());
        assertPageAndNewestFirst(captor.getValue());
    }

    @Test
    void getMovementListByProductId_mapsEntitiesAndPageMetadata() {
        InventoryMovement m = movement(5001, 3001, 1001,
                0, 2, T, MovementReason.RESERVATION);

        Page<InventoryMovement> page = new PageImpl<>(List.of(m),
                PageRequest.of(2, 5), 11);
        when(movementRepository.findByProductId(eq(1001),
                any(Pageable.class))).thenReturn(page);

        PagedModel<InventoryMovementResponseDto> result =
                movementService.getMovementListByProductId(1001,
                        PageRequest.of(2, 5));

        assertEquals(1, result.getContent().size());
        InventoryMovementResponseDto dto = result.getContent().get(0);
        assertEquals(5001, dto.getInventoryMovementId());
        assertEquals(3001, dto.getOrderId());
        assertEquals(1001, dto.getProductId());
        assertEquals(2, dto.getReservedChange());
        assertEquals(MovementReason.RESERVATION, dto.getReason());

        assertEquals(11, result.getMetadata().totalElements());
        assertEquals(3, result.getMetadata().totalPages());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-1, 2999})
    void getMovementListByOrderId_invalidOrderId_throws(Integer orderId) {
        assertThrows(IllegalOrNullArgumentException.class,
                () -> movementService.getMovementListByOrderId(orderId));

        verifyNoInteractions(movementRepository);
    }

    @Test
    void getMovementListByOrderId_valid_mapsInRepositoryOrder() {
        InventoryMovement newer = movement(5002, 3001, 1001, 0,
                -2, T.plusMinutes(5), MovementReason.CANCEL_RESERVATION);
        InventoryMovement older = movement(5001, 3001, 1001,
                0, 2, T, MovementReason.RESERVATION);
        when(movementRepository.findMovementsByOrderId(3001)).thenReturn(List.of(newer, older));

        List<InventoryMovementResponseDto> result = movementService.getMovementListByOrderId(3001);

        assertEquals(2, result.size());
        assertEquals(5002, result.get(0).getInventoryMovementId());
        assertEquals(5001, result.get(1).getInventoryMovementId());
    }

    // ---------- helper ----------

    private static InventoryMovement movement(Integer id, Integer orderId, Integer productId,
                                              int physical, int reserved,
                                              LocalDateTime createdAt, MovementReason reason) {
        InventoryMovement m = new InventoryMovement();
        m.setInventoryMovementId(id);
        m.setOrderId(orderId);
        m.setProductId(productId);
        m.setPhysicalChange(physical);
        m.setReservedChange(reserved);
        m.setCreatedAt(createdAt);
        m.setReason(reason);
        return m;
    }

    private static void assertPageAndNewestFirst(Pageable sent) {
        assertEquals(2, sent.getPageNumber());
        assertEquals(5, sent.getPageSize());
        assertEquals(Sort.Direction.DESC, sent.getSort()
                .getOrderFor("createdAt").getDirection());
        assertEquals(Sort.Direction.DESC, sent.getSort()
                .getOrderFor("inventoryMovementId").getDirection());
        assertNull(sent.getSort().getOrderFor("reason"));
    }

}
