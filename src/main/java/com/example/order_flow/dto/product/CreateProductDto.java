package com.example.order_flow.dto.product;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateProductDto {

    @NotBlank(message = "Product name is required.")
    @Size(min = 5, max = 200, message = "Product name must be between 5 and 200 characters.")
    private String name;

    @NotNull(message = "Product price is required.")
    @DecimalMin(value = "0", inclusive = false, message = "invalid product price.")
    @Digits(integer = 10, fraction = 2, message = "invalid product price.")
    private BigDecimal currentPrice;

    public void setName(String name){
        this.name = (name == null) ? null : name.trim();
    }

}
