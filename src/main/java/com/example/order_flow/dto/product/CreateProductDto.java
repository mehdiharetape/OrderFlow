package com.example.order_flow.dto.product;

import lombok.Data;

@Data
public class CreateProductDto {

    private String name;
    private double currentPrice;

}
