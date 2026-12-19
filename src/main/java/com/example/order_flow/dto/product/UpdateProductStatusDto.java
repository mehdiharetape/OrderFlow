package com.example.order_flow.dto.product;

import com.example.order_flow.entity.enums.ProductStatus;
import lombok.Data;

@Data
public class UpdateProductStatusDto {

    private ProductStatus status;

}
