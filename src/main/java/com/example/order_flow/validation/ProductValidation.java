package com.example.order_flow.validation;

import com.example.order_flow.dto.product.UpdateProductNamePriceDto;
import com.example.order_flow.dto.product.UpdateProductStatusDto;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;

import java.math.BigDecimal;

public class ProductValidation {

    //update validation
    public static void updateNamePriceValidation(UpdateProductNamePriceDto dto){

        if(dto == null)
            throw new IllegalOrNullArgumentException();

        String name = dto.getName();
        BigDecimal currentPrice = dto.getNewPrice();

        if(name == null || name.isBlank())
            throw new IllegalOrNullArgumentException();

        if (currentPrice.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalOrNullArgumentException();
    }

    //update status validation
    public static void UpdateStatusValidation(UpdateProductStatusDto statusDto)
    {
        ProductStatus newStatus = statusDto.getStatus();

        if (newStatus == null)
            throw new IllegalOrNullArgumentException();

    }

    public static void productIdValidation(Integer productId){
        if(productId == null || productId < 1000)
            throw new IllegalOrNullArgumentException();
    }
}
