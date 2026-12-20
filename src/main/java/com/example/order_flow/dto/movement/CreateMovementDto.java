package com.example.order_flow.dto.movement;

import com.example.order_flow.entity.enums.MovementReason;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateMovementDto {

    private Integer inventoryMovementId;
    private Integer orderId;
    private Integer productId;
    private Integer physicalChange;
    private Integer reservedChange;
    private LocalDateTime createdAt;
    private MovementReason reason;


    public static CreateMovementDto initialStock(Integer productId, Integer physicalChange,
                                                 LocalDateTime createdAt) {
        return of(null, productId, physicalChange, 0,
                createdAt, MovementReason.INITIAL_STOCK);
    }

    public static CreateMovementDto changeTotalQuantity(Integer productId, int physicalChange,
                                                        LocalDateTime createdAt) {
        return of(null, productId, physicalChange, 0,
                createdAt, MovementReason.CHANGE_TOTAL_QUANTITY);
    }

    public static CreateMovementDto reservation(Integer orderId, Integer productId,
                                                Integer reservedChange,
                                                LocalDateTime createdAt) {
        return of(orderId, productId, 0, reservedChange, createdAt,
                MovementReason.RESERVATION);
    }

    public static CreateMovementDto cancelReservation(Integer orderId, Integer productId,
                                                      Integer reservedChange,
                                                LocalDateTime createdAt) {
        return of(orderId, productId, 0, -reservedChange, createdAt,
                MovementReason.CANCEL_RESERVATION);
    }

    private static CreateMovementDto of(Integer orderId, Integer productId, Integer physicalChange,
                                        Integer reservedChange,LocalDateTime createdAt,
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
