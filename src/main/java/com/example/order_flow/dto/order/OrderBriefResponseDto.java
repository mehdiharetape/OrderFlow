package com.example.order_flow.dto.order;

import com.example.order_flow.entity.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderBriefResponseDto {

    private Integer orderId;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private LocalDateTime expireAt;

}
