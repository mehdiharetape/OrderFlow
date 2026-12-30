package com.example.order_flow.validation;

import com.example.order_flow.exceptions.IllegalOrNullArgumentException;


public class ProductValidation {

    public static void productIdValidation(Integer productId){
        if(productId == null || productId < 1000)
            throw new IllegalOrNullArgumentException();
    }
}
