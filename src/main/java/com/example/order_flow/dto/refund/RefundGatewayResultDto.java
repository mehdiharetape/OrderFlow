package com.example.order_flow.dto.refund;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RefundGatewayResultDto {

    private String transactionReference;
    private String cardNumber;
    private LocalDateTime createdAt;
    private BigDecimal amount;
    private RefundGatewayStatus status;
}
