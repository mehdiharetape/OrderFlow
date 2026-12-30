package com.example.order_flow.exceptions;

public class EmptyItemsListForOrderException extends RuntimeException{
    public EmptyItemsListForOrderException(Integer orderId){
        super("Order '" + orderId + "' has not items.");
    }
}
