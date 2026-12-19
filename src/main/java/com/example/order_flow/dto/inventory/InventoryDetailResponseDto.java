package com.example.order_flow.dto.inventory;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryDetailResponseDto {

    private int inventoryId;
    private int productId;
    private int totalQuantity;
    private int reservedQuantity;
    private int available;

}
