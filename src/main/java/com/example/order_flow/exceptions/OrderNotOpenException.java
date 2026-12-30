package com.example.order_flow.exceptions;

public class OrderNotOpenException extends RuntimeException{
    public OrderNotOpenException(Integer orderId){
        super("Order '" + orderId + "' is not available!");
    }
}
