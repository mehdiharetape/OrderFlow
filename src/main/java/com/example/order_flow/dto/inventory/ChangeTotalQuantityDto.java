package com.example.order_flow.dto.inventory;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeTotalQuantityDto {

    @Min(value = 1000, message = "Invalid Product Id.")
    private Integer productId;

    @Min(value = -1_000_000, message = "amount is too small!")
    @Max(value = 1_000_000, message = "amount is too large!")
    private int amount;

    @AssertTrue(message = "amount can't be zero")
    private boolean isAmountNonZero(){
        return amount != 0;
    }
}
