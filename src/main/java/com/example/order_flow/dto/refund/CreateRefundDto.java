package com.example.order_flow.dto.refund;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateRefundDto {

    private Integer paymentId;
    private BigDecimal amount;

}
