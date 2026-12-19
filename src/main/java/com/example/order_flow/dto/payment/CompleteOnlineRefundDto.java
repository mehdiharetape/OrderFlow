package com.example.order_flow.dto.payment;

import lombok.Data;

@Data
public class CompleteOnlineRefundDto {

    private Integer refundId;
    private boolean success;
    private String refundReference;

}
