package com.example.order_flow.entity;

import com.example.order_flow.entity.enums.MovementReason;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("inventory_movement")
@Getter
@Setter
@NoArgsConstructor
public class InventoryMovement {

    @Id
    private Integer inventoryMovementId;
    private Integer orderId;
    private Integer productId;
    private Integer physicalChange;
    private Integer reservedChange;
    private LocalDateTime createdAt;
    private MovementReason reason;

    public InventoryMovement(Integer inventoryMovementId){
        this.inventoryMovementId = inventoryMovementId;
    }

}
