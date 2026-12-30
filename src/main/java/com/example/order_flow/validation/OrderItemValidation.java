package com.example.order_flow.validation;

import com.example.order_flow.dto.order.OrderItemRequestDto;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.InvalidOrderItemException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OrderItemValidation {
    public static void createOrderItemValidation(Integer orderId ,
                                                 List<OrderItemRequestDto> requestsDto)
    {
        if(requestsDto == null || requestsDto.isEmpty()){
            throw new IllegalOrNullArgumentException();
        }

        OrderValidation.orderIdValidation(orderId);

        Set<Integer> seenProducts = new HashSet<>();
        for (OrderItemRequestDto request : requestsDto){
            if(request == null)
                throw new InvalidOrderItemException();

            ProductValidation.productIdValidation(request.getProductId());

            if(request.getQuantity() == null || request.getQuantity() <= 0)
                throw new InvalidOrderItemException();

            if(!seenProducts.add(request.getProductId())) //for repetitive products
                throw new InvalidOrderItemException();
        }
    }
}
