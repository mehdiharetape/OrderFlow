package com.example.order_flow.dto.payment;

import lombok.Data;

@Data
public class CompleteOnlinePaymentDto {

    private Integer paymentId;
    private boolean success;
    private String transactionalReference;

}
