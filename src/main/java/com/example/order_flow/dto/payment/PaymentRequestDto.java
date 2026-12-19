package com.example.order_flow.dto.payment;

import lombok.Data;

@Data
public class PaymentRequestDto {

    private Integer orderId;
    private String cardNumber;

}
