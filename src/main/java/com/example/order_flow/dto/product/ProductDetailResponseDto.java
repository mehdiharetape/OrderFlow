package com.example.order_flow.dto.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDetailResponseDto {

    private Integer productId;
    private String name;
    private String status;
    private BigDecimal currentPrice;

}
