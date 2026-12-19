package com.example.order_flow.dto.product;

import lombok.Data;

@Data
public class UpdateProductNamePriceDto {

    private String name;
    private double newPrice;

}
