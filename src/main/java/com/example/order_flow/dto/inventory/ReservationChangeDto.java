package com.example.order_flow.dto.inventory;

import lombok.Data;

@Data
public class ReservationChangeDto {

    private Integer orderId;
    private Integer reserveAmount;

}
