package com.example.order_flow.orderitem.unit;

import com.example.order_flow.dto.order.OrderItemRequestDto;
import com.example.order_flow.entity.OrderItem;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.OrderNotFoundException;
import com.example.order_flow.exceptions.OrderNotOpenException;
import com.example.order_flow.exceptions.ProductNotAvailableException;
import com.example.order_flow.repository.orderflow.OrderItemRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.service.OrderItemService;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateOrderItemUnitTests {

    @Mock private OrderRepository orderRepository;
    @Mock private ProductService productService;
    @Mock private OrderItemRepository orderItemRepository;
    @InjectMocks private OrderItemService orderItemService;

    @Test
    void createOrderItem_invalidEntry_validationIsWorking(){

        assertThrows(IllegalOrNullArgumentException.class,
                () -> orderItemService.createOrderItems(3001, List.of()));

        verify(orderRepository, never()).existsByOrderIdAndStatus(anyInt(), any(OrderStatus.class));
        verify(orderRepository, never()).existsById(anyInt());
        verify(productService, never()).getUnitPriceForOrder(anyInt());
        verify(orderItemRepository, never()).save(any(OrderItem.class));

    }

    @Test
    void createOrderItem_orderNotFound(){

        Integer orderId = 9999;
        OrderItemRequestDto dto = createRequest(1001, 3);
        when(orderRepository.existsByOrderIdAndStatus(orderId, OrderStatus.PENDING_PAYMENT))
                .thenReturn(false);
        when(orderRepository.existsById(orderId)).thenReturn(false);

        assertThrows(OrderNotFoundException.class,
                () -> orderItemService.createOrderItems(orderId, List.of(dto)));

        verify(orderRepository).existsByOrderIdAndStatus(anyInt(), any(OrderStatus.class));
        verify(orderRepository).existsById(orderId);
        verify(productService, never()).getUnitPriceForOrder(anyInt());
        verify(orderItemRepository, never()).save(any(OrderItem.class));
    }

    @Test
    void createOrderItem_orderNotOpen(){

        Integer orderId = 3001;
        OrderItemRequestDto dto = createRequest(1001, 3);
        when(orderRepository.existsByOrderIdAndStatus(orderId, OrderStatus.PENDING_PAYMENT))
                .thenReturn(false);
        when(orderRepository.existsById(orderId)).thenReturn(true);

        assertThrows(OrderNotOpenException.class,
                () -> orderItemService.createOrderItems(orderId, List.of(dto)));

        verify(orderRepository).existsByOrderIdAndStatus(anyInt(), any(OrderStatus.class));
        verify(orderRepository).existsById(orderId);
        verify(productService, never()).getUnitPriceForOrder(anyInt());
        verify(orderItemRepository, never()).save(any(OrderItem.class));
    }

    @Test
    void createOrderItem_successful_multipleItems(){

        Integer orderId = 3001;
        OrderItemRequestDto r1 = createRequest(1001, 1);
        OrderItemRequestDto r2 = createRequest(1002, 2);

        when(orderRepository.existsByOrderIdAndStatus(orderId, OrderStatus.PENDING_PAYMENT))
                .thenReturn(true);

        when(productService.getUnitPriceForOrder(1001))
                .thenReturn(new BigDecimal("100.00"));
        when(productService.getUnitPriceForOrder(1002))
                .thenReturn(new BigDecimal("110.00"));


        when(orderItemRepository.save(any(OrderItem.class))).thenAnswer(invocation -> {
                    OrderItem result = invocation.getArgument(0);
                    result.setOrderItemId(4001);
                    return result;}).thenAnswer(invocation -> {
            OrderItem result = invocation.getArgument(0);
            result.setOrderItemId(4002);
            return result;});

        List<Integer> ids = orderItemService.createOrderItems(orderId, List.of(r1, r2));

        assertEquals(List.of(4001, 4002), ids);
        assertEquals(4001, ids.get(0));
        assertEquals(4002, ids.get(1));

        ArgumentCaptor<OrderItem> captor = ArgumentCaptor.forClass(OrderItem.class);
        verify(orderItemRepository, times(2)).save(captor.capture());
        List<OrderItem> captured = captor.getAllValues();

        assertEquals(orderId, captured.get(0).getOrderId());
        assertEquals(1001, captured.get(0).getProductId());
        assertEquals(1, captured.get(0).getQuantity());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(captured.get(0).getUnitPrice()));

        assertEquals(orderId, captured.get(1).getOrderId());
        assertEquals(1002, captured.get(1).getProductId());
        assertEquals(2, captured.get(1).getQuantity());
        assertEquals(0, new BigDecimal("110.00")
                .compareTo(captured.get(1).getUnitPrice()));

        verify(orderRepository).existsByOrderIdAndStatus(anyInt(), any(OrderStatus.class));
        verify(orderRepository, never()).existsById(orderId);
        verify(productService, times(2)).getUnitPriceForOrder(anyInt());
    }

    @Test
    void createOrderItem_getUnitPriceFailed_throwsException(){

        Integer orderId = 3001;
        OrderItemRequestDto r1 = createRequest(1001, 1);
        OrderItemRequestDto r2 = createRequest(1002, 2);
        OrderItemRequestDto r3 = createRequest(1003, 3);

        when(orderRepository.existsByOrderIdAndStatus(orderId, OrderStatus.PENDING_PAYMENT))
                .thenReturn(true);

        when(productService.getUnitPriceForOrder(1001))
                .thenReturn(new BigDecimal("100.00"));
        when(productService.getUnitPriceForOrder(1002))
                .thenThrow(new ProductNotAvailableException());


        when(orderItemRepository.save(any(OrderItem.class))).thenAnswer(invocation -> {
            OrderItem result = invocation.getArgument(0);
            result.setOrderItemId(4001);
            return result;});

        assertThrows(ProductNotAvailableException.class,
                () -> orderItemService.createOrderItems(orderId, List.of(r1, r2, r3)));

        ArgumentCaptor<OrderItem> captor = ArgumentCaptor.forClass(OrderItem.class);
        verify(orderItemRepository).save(captor.capture());

        assertEquals(orderId, captor.getValue().getOrderId());
        assertEquals(1001, captor.getValue().getProductId());
        assertEquals(1, captor.getValue().getQuantity());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(captor.getValue().getUnitPrice()));


        verify(orderRepository).existsByOrderIdAndStatus(anyInt(), any(OrderStatus.class));
        verify(orderRepository, never()).existsById(orderId);
        verify(productService, never()).getUnitPriceForOrder(eq(1003));
    }

    //--------------------------
    private OrderItemRequestDto createRequest(int productId, int quantity){
        OrderItemRequestDto request = new OrderItemRequestDto();
        request.setProductId(productId);
        request.setQuantity(quantity);
        return request;
    }
}
