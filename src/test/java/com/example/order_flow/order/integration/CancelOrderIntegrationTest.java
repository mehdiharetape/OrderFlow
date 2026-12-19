package com.example.order_flow.order.integration;

import com.example.order_flow.dto.order.OrderItemRequestDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.OrderCancelFailException;
import com.example.order_flow.exceptions.OrderNotFoundException;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class CancelOrderIntegrationTest {
    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderRepository orderRepository;

    //@Test
    public void orderCancelHappyFlow(){
        Integer orderId = 3023;

        Integer id = orderService.cancelOrder(orderId);
        Optional<Order> order = orderRepository.findById(orderId);

        assertEquals(orderId, id);
        assertEquals(OrderStatus.CANCELED, order.get().getStatus());
    }

    //wrong order status
    //@Test
    public void wrongOrderStatusCancelTest(){
        Integer orderId = 3019;

        assertThrows(OrderCancelFailException.class,
                () -> orderService.cancelOrder(orderId));

        Optional<Order> order = orderRepository.findById(orderId);
        assertEquals(OrderStatus.PAID, order.get().getStatus());
    }

    //order not found
    @Test
    public void orderNotFoundCancelOrderTest(){
        Integer orderId = 3900;

        assertThrows(OrderNotFoundException.class,
                () -> orderService.cancelOrder(orderId));
    }

    //مهم : حذف نشود و برای تست خطای لغو دوباره یک سفارش است
//    @Test
//    void cancelReserveFailed_whenCancelOrderIsDuplicate(){
//        Product product = new Product();
//        product.setName("Test-Duplicate");
//        product.setStatus(ProductStatus.ACTIVE);
//        product.setCurrentPrice(BigDecimal.valueOf(120.45));
//        Integer productId = productRepository.save(product).getProductId();
//
//        Inventory inventory = new Inventory();
//        inventory.setTotalQuantity(10);
//        inventory.setReservedQuantity(0);
//        inventory.setProductId(productId);
//        Integer inventoryId = inventoryRepository.save(inventory).getInventoryId();
//
//        Order order_A = orderService.createOrder(List.of(
//                new OrderItemRequestDto(productId, 3)));
//        Order order_B = orderService.createOrder(List.of(
//                new OrderItemRequestDto(productId, 3)));
//
//        //-----------------------------
//
//
//        Inventory before = inventoryRepository.findById(inventoryId).orElseThrow();
//        assertEquals(6, before.getReservedQuantity());
//
//        orderService.cancelOrder(order_A.getOrderId());
//
//        Exception e = assertThrows(OrderCancelFailException.class,
//                () -> orderService.cancelOrder(order_A.getOrderId()));
//
//
//        Inventory after = inventoryRepository.findById(inventoryId).orElseThrow();
//
//
//        assertEquals("can't cancel order " + order_A.getOrderId(),
//                e.getMessage());
//        assertEquals(3, after.getReservedQuantity());
//
//    }
}
