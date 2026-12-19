package com.example.order_flow.dto.movement;

import com.example.order_flow.entity.enums.MovementReason;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InventoryMovementResponseDto {

    private Integer inventoryMovementId;
    private Integer orderId;
    private Integer productId;
    private Integer physicalChange;
    private Integer reservedChange;
    private LocalDateTime createdAt;
    private MovementReason reason;

}
