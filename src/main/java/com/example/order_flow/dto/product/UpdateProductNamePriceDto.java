package com.example.order_flow.dto.product;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
public class UpdateProductNamePriceDto {

    //null means not change
    @Size(min = 5, max = 200, message = "Product name must be between 5 and 200 characters.")
    private String name;

    //null means not change
    @DecimalMin(value = "0", inclusive = false, message = "invalid product price.")
    @Digits(integer = 10, fraction = 2, message = "invalid product price.")
    private BigDecimal newPrice;

    //-------------------------
    public void setName(String name){
        this.name = (name == null) ? null : name.trim();
    }

    @AssertTrue(message = "At least one of name or currentPrice is required.")
    private boolean isAtLeastOneFieldPresent(){
        return name != null || newPrice != null;
    }
}
