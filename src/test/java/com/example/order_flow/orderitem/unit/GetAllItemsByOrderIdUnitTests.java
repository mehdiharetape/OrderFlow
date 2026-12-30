package com.example.order_flow.orderitem.unit;

import com.example.order_flow.dto.order.OrderItemResponseDto;
import com.example.order_flow.entity.OrderItem;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GetAllItemsByOrderIdUnitTests {

    @Mock private OrderItemRepository itemRepository;
    @Mock private OrderRepository orderRepository;
    @InjectMocks private OrderItemService itemService;


    @Test
    void getItemsByOrderId_happyFlow(){

        OrderItem item1 = new OrderItem();
        item1.setOrderItemId(4001);
        item1.setOrderId(3001);
        item1.setUnitPrice(new BigDecimal("100.00"));
        item1.setProductId(1001);
        item1.setQuantity(1);

        OrderItem item2 = new OrderItem();
        item2.setOrderItemId(4002);
        item2.setOrderId(3001);
        item2.setUnitPrice(new BigDecimal("200.00"));
        item2.setProductId(1002);
        item2.setQuantity(2);

        when(itemRepository.findAllByOrderId(3001)).thenReturn(List.of(item1, item2));

        List<OrderItemResponseDto> result = itemService.getAllOrderItemsByOrderId(3001);

        assertEquals(4001, result.get(0).getOrderItemId());
        assertEquals(3001, result.get(0).getOrderId());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(result.get(0).getUnitPrice()));
        assertEquals(1, result.get(0).getQuantity());
        assertEquals(1001, result.get(0).getProductId());

        assertEquals(4002, result.get(1).getOrderItemId());
        assertEquals(3001, result.get(1).getOrderId());
        assertEquals(0, new BigDecimal("200.00")
                .compareTo(result.get(1).getUnitPrice()));
        assertEquals(2, result.get(1).getQuantity());
        assertEquals(1002, result.get(1).getProductId());

        verify(orderRepository, never()).existsById(3001);
        verify(itemRepository).findAllByOrderId(3001);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-5, 2999})
    void getItemsByOrderId_invalidOrderId(Integer orderId){

        assertThrows(IllegalOrNullArgumentException.class,
                () -> itemService.getAllOrderItemsByOrderId(orderId));

        verify(orderRepository, never()).existsById(anyInt());
        verify(itemRepository, never()).findAllByOrderId(anyInt());
    }

    @Test
    void getItemsByOrderId_orderNotFound(){

        when(itemRepository.findAllByOrderId(9999)).thenReturn(List.of());
        when(orderRepository.existsById(9999)).thenReturn(false);

        assertThrows(OrderNotFoundException.class,
                () -> itemService.getAllOrderItemsByOrderId(9999));

        verify(orderRepository).existsById(anyInt());
        verify(itemRepository).findAllByOrderId(anyInt());
    }

    @Test
    void getItemsByOrderId_emptyItemList(){

        when(orderRepository.existsById(3001)).thenReturn(true);
        when(itemRepository.findAllByOrderId(3001)).thenReturn(List.of());

        List<OrderItemResponseDto> result = itemService.getAllOrderItemsByOrderId(3001);

        assertTrue(result.isEmpty());

        verify(orderRepository).existsById(3001);
        verify(itemRepository).findAllByOrderId(3001);
    }
}
