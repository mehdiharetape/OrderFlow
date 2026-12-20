package com.example.order_flow.exceptions;

public class InvalidMovementException extends RuntimeException{
    public InvalidMovementException(String message){
        super(message);
    }
}
