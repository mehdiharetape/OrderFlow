package com.example.order_flow.dto.payment;

import com.example.order_flow.entity.enums.PaymentStatus;
import com.example.order_flow.entity.enums.RefundStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProcessPaymentResultDto {

    private Integer paymentId;
    private Integer orderId;
    private Integer refundId;
    private PaymentStatus paymentStatus;
    private RefundStatus refundStatus;
    private String transactionReference;
    private LocalDateTime createdAt;
    private BigDecimal amount;

}
