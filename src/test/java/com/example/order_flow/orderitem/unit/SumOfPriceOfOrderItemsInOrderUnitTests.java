package com.example.order_flow.orderitem.unit;

import com.example.order_flow.exceptions.EmptyItemsListForOrderException;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.OrderNotFoundException;
import com.example.order_flow.repository.orderflow.OrderItemRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.service.OrderItemService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SumOfPriceOfOrderItemsInOrderUnitTests {

    @Mock private OrderItemRepository itemRepository;
    @Mock private OrderRepository orderRepository;
    @InjectMocks private OrderItemService itemService;

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-5, 2999})
    void sumOfItemsPrice_invalidOrderId(Integer orderId){

        assertThrows(IllegalOrNullArgumentException.class,
                () -> itemService.sumOfPriceOfOrderItemsInOrder(orderId));

        verify(orderRepository, never()).existsById(anyInt());
        verify(itemRepository, never()).findItemsPriceByOrderId(anyInt());
    }

    @Test
    void sumOfItemsPrice_orderNotFound(){
        when(itemRepository.findItemsPriceByOrderId(9999)).thenReturn(List.of());
        when(orderRepository.existsById(9999)).thenReturn(false);

        assertThrows(OrderNotFoundException.class,
                () -> itemService.sumOfPriceOfOrderItemsInOrder(9999));

        verify(itemRepository).findItemsPriceByOrderId(anyInt());
        verify(orderRepository).existsById(anyInt());
    }

    @Test
    void sumOfItemsPrice_emptyPriceListForThisOrder(){
        when(itemRepository.findItemsPriceByOrderId(3001)).thenReturn(List.of());
        when(orderRepository.existsById(3001)).thenReturn(true);

        assertThrows(EmptyItemsListForOrderException.class,
                () -> itemService.sumOfPriceOfOrderItemsInOrder(3001));

        verify(itemRepository).findItemsPriceByOrderId(anyInt());
        verify(orderRepository).existsById(anyInt());
    }

    @Test
    void sumOfItemsPrice_happyFlow(){


        when(itemRepository.findItemsPriceByOrderId(3001)).thenReturn(List.of(
                new BigDecimal("10.50"), new BigDecimal("5.25"),
                new BigDecimal("20.00")));

        BigDecimal result = itemService.sumOfPriceOfOrderItemsInOrder(3001);

        assertEquals(0, new BigDecimal("35.75")
                .compareTo(result));

        verify(orderRepository, never()).existsById(anyInt());
        verify(itemRepository).findItemsPriceByOrderId(anyInt());
    }
}
