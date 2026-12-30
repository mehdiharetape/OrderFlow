package com.example.order_flow.orderitem.unit;

import com.example.order_flow.dto.order.OrderItemRequestDto;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.InvalidOrderItemException;
import com.example.order_flow.validation.OrderItemValidation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderItemValidationTests {

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-4, 2999})
    void validation_invalidOrderId(Integer orderId){
        OrderItemRequestDto dto = new OrderItemRequestDto();
        dto.setQuantity(4);
        dto.setProductId(1001);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> OrderItemValidation.createOrderItemValidation(orderId,List.of(dto)));
    }

    @Test
    void validation_nullList(){
        assertThrows(IllegalOrNullArgumentException.class,
                () -> OrderItemValidation.createOrderItemValidation(3001,null));
    }

    @Test
    void validation_emptyList(){
        assertThrows(IllegalOrNullArgumentException.class,
                () -> OrderItemValidation.createOrderItemValidation(3001
                        ,List.of()));
    }

    @Test
    void validation_notNullList_oneItemInListIsNull(){
        OrderItemRequestDto dto = new OrderItemRequestDto();
        dto.setQuantity(4);
        dto.setProductId(1001);

        assertThrows(InvalidOrderItemException.class,
                () -> OrderItemValidation.createOrderItemValidation(
                        3001, Arrays.asList(dto, null)));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-5, 999})
    void validation_invalidProductId(Integer id){
        OrderItemRequestDto dto = new OrderItemRequestDto();
        dto.setQuantity(4);
        dto.setProductId(id);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> OrderItemValidation.createOrderItemValidation(3001,List.of(dto)));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void validation_invalidQuantity(Integer quantity){
        OrderItemRequestDto dto = new OrderItemRequestDto();
        dto.setQuantity(quantity);
        dto.setProductId(1001);

        assertThrows(InvalidOrderItemException.class,
                () -> OrderItemValidation.createOrderItemValidation(3001,List.of(dto)));
    }

    @Test
    void validation_repetitiveProductId(){
        OrderItemRequestDto dto1 = new OrderItemRequestDto();
        dto1.setQuantity(1);
        dto1.setProductId(1001);

        OrderItemRequestDto dto2 = new OrderItemRequestDto();
        dto2.setQuantity(2);
        dto2.setProductId(1002);

        OrderItemRequestDto dto3 = new OrderItemRequestDto();
        dto3.setQuantity(3);
        dto3.setProductId(1001);

        assertThrows(InvalidOrderItemException.class,
                () -> OrderItemValidation.createOrderItemValidation(3001
                        ,List.of(dto1, dto2, dto3)));
    }

    @Test
    void validation_validRequest_oneItem(){
        OrderItemRequestDto dto = new OrderItemRequestDto();
        dto.setQuantity(4);
        dto.setProductId(1001);

        assertDoesNotThrow(() -> OrderItemValidation
                .createOrderItemValidation(3001,List.of(dto)));
    }

    @Test
    void validation_validRequest_multipleItems(){
        OrderItemRequestDto dto1 = new OrderItemRequestDto();
        dto1.setQuantity(1);
        dto1.setProductId(1001);

        OrderItemRequestDto dto2 = new OrderItemRequestDto();
        dto2.setQuantity(2);
        dto2.setProductId(1002);

        OrderItemRequestDto dto3 = new OrderItemRequestDto();
        dto3.setQuantity(3);
        dto3.setProductId(1003);

        assertDoesNotThrow(() -> OrderItemValidation.createOrderItemValidation(3001
                        ,List.of(dto1, dto2, dto3)));
    }
}
