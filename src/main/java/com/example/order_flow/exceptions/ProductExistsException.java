package com.example.order_flow.exceptions;

import org.springframework.dao.DuplicateKeyException;

public class ProductExistsException extends RuntimeException{
    public ProductExistsException(String message, DuplicateKeyException e){
        super(message, e);
    }

    public ProductExistsException(String message){
        super(message);
    }
}
