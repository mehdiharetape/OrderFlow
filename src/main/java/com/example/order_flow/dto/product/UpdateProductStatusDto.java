package com.example.order_flow.dto.product;

import com.example.order_flow.entity.enums.ProductStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateProductStatusDto {

    //jackson refuse invalid enum value and it is Case sensitive
    @NotNull(message = "Product status is required.")
    private ProductStatus status;
}
