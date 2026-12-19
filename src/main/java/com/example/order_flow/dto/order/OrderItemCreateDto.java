package com.example.order_flow.dto.order;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemCreateDto {

    private Integer orderId;
    private Integer productId;
    private Integer quantity;
    private BigDecimal unitPrice;

}
