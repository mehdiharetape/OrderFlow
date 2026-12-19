package com.example.order_flow.dto.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class CreateInventoryDto {

    @Min(value = 1000 , message = "Product ID can't be less than 1000.")
    private int productId;

    @PositiveOrZero(message = "Total quantity can't be negative.")
    private int totalQuantity;

}
