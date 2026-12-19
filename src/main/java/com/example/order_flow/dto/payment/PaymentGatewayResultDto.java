package com.example.order_flow.dto.payment;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentGatewayResultDto {

    private String transactionReference;
    private PaymentGatewayStatus paymentStatus;
    private String cardNumber;
    private LocalDateTime createdAt;
    private BigDecimal amount;

}
