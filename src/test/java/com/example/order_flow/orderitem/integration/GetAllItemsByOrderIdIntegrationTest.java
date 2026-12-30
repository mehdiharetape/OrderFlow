package com.example.order_flow.orderitem.integration;

import com.example.order_flow.dto.order.OrderItemResponseDto;
import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.OrderItem;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.OrderNotFoundException;
import com.example.order_flow.repository.orderflow.OrderItemRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.OrderItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class GetAllItemsByOrderIdIntegrationTest {

    @Autowired
    private ProductRepository productRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderItemRepository orderItemRepository;
    @Autowired private OrderItemService orderItemService;

    private Order orderA;
    private Order orderB;
    private Order orderC;

    private OrderItem item1;
    private OrderItem item2;
    private OrderItem item3;

    @BeforeEach
    void setUp(){
        Product product1 = createProduct("Test-Sum-1", new BigDecimal("100.00"));
        Product product2 = createProduct("Test-Sum-2", new BigDecimal("200.00"));
        Product product3 = createProduct("Test-Sum-3", new BigDecimal("10.50"));

        orderA = createOrder();
        orderB = createOrder();
        orderC = createOrder();

        item1 = createOrderItem(orderA.getOrderId(), product1.getProductId(),
                2, product1.getCurrentPrice());
        item2 = createOrderItem(orderA.getOrderId(), product2.getProductId(),
                1, product2.getCurrentPrice());
        item3 = createOrderItem(orderA.getOrderId(), product3.getProductId(),
                3, product3.getCurrentPrice());

        createOrderItem(orderB.getOrderId(), product1.getProductId(),
                3, product3.getCurrentPrice());
    }

    @Test
    void getAllItemsByOrderId_checkDirectionAndItems(){
        List<OrderItemResponseDto> result = orderItemService
                .getAllOrderItemsByOrderId(orderA.getOrderId());

        assertEquals(3, result.size());
        assertTrue(result.stream()
                .allMatch(i -> Objects.equals(i.getOrderId(), orderA.getOrderId())));

        assertEquals(item1.getOrderItemId(), result.get(0).getOrderItemId());
        assertEquals(item1.getOrderId() ,result.get(0).getOrderId());
        assertEquals(item1.getProductId(), result.get(0).getProductId());
        assertEquals(item1.getQuantity(), result.get(0).getQuantity());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(result.get(0).getUnitPrice()));

        assertEquals(item2.getOrderItemId(), result.get(1).getOrderItemId());
        assertEquals(item2.getOrderId() ,result.get(1).getOrderId());
        assertEquals(item2.getProductId(), result.get(1).getProductId());
        assertEquals(item2.getQuantity(), result.get(1).getQuantity());
        assertEquals(0, new BigDecimal("200.00")
                .compareTo(result.get(1).getUnitPrice()));

        assertEquals(item3.getOrderItemId(), result.get(2).getOrderItemId());
        assertEquals(item3.getOrderId() ,result.get(2).getOrderId());
        assertEquals(item3.getProductId(), result.get(2).getProductId());
        assertEquals(item3.getQuantity(), result.get(2).getQuantity());
        assertEquals(0, new BigDecimal("10.50")
                .compareTo(result.get(2).getUnitPrice()));
    }

    @Test
    void getAllItemsByOrderId_emptyItemList(){
        List<OrderItemResponseDto> result = orderItemService
                .getAllOrderItemsByOrderId(orderC.getOrderId());

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllItemsByOrderId_orderNotFound(){
        assertThrows(OrderNotFoundException.class,
                () -> orderItemService.getAllOrderItemsByOrderId(Integer.MAX_VALUE));
    }

    //--------------------------
    private Product createProduct(String name, BigDecimal price){
        Product p = new Product();
        p.setName(name + "-" + UUID.randomUUID().toString().substring(0,8));
        p.setStatus(ProductStatus.ACTIVE);
        p.setCurrentPrice(price);
        return productRepository.save(p);
    }

    private Order createOrder(){
        Order order = new Order();
        order.setTotalAmount(BigDecimal.ZERO);
        order.setCreatedAt(LocalDateTime.now());
        order.setExpireAt(LocalDateTime.now().plusMinutes(60));
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        return orderRepository.save(order);
    }

    private OrderItem createOrderItem(Integer orderId, Integer productId, Integer quantity,
                                 BigDecimal unitPrice) {
        OrderItem item = new OrderItem();
        item.setOrderId(orderId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        return orderItemRepository.save(item);
    }

}
