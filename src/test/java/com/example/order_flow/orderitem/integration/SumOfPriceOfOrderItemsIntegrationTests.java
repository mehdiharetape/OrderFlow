package com.example.order_flow.orderitem.integration;

import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.OrderItem;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.EmptyItemsListForOrderException;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
public class SumOfPriceOfOrderItemsIntegrationTests {

    @Autowired private ProductRepository productRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderItemRepository orderItemRepository;
    @Autowired private OrderItemService orderItemService;

    private Order orderA;
    private Order orderB;
    private Order orderC;

    @BeforeEach
    void setUp(){
        Product product1 = createProduct("Test-Sum-1", new BigDecimal("100.00"));
        Product product2 = createProduct("Test-Sum-2", new BigDecimal("200.00"));
        Product product3 = createProduct("Test-Sum-3", new BigDecimal("10.50"));

        orderA = createOrder();
        orderB = createOrder();
        orderC = createOrder();

        createOrderItem(orderA.getOrderId(), product1.getProductId(),2, product1.getCurrentPrice());
        createOrderItem(orderA.getOrderId(), product2.getProductId(),1, product2.getCurrentPrice());
        createOrderItem(orderA.getOrderId(), product3.getProductId(), 3, product3.getCurrentPrice());

        createOrderItem(orderB.getOrderId(), product1.getProductId(),3, product1.getCurrentPrice());
    }


    @Test
    void orderItems_multipleItems_sumOfPrices(){

        BigDecimal result = orderItemService.sumOfPriceOfOrderItemsInOrder(orderA.getOrderId());

        assertEquals(0, new BigDecimal("431.50").compareTo(result));
    }

    @Test
    void orderItems_singleItems_sumOfPrices(){

        BigDecimal result = orderItemService.sumOfPriceOfOrderItemsInOrder(orderB.getOrderId());

        assertEquals(0, new BigDecimal("300.00").compareTo(result));
    }

    @Test
    void orderItems_noItemsInOrder_throwsException(){
        assertThrows(EmptyItemsListForOrderException.class,
                () -> orderItemService.sumOfPriceOfOrderItemsInOrder(orderC.getOrderId()));
    }

    @Test
    void orderItems_orderNotFound_throwsException(){
        assertThrows(OrderNotFoundException.class,
                () -> orderItemService.sumOfPriceOfOrderItemsInOrder(Integer.MAX_VALUE));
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

    private void createOrderItem(Integer orderId, Integer productId, Integer quantity,
                                      BigDecimal unitPrice) {
        OrderItem item = new OrderItem();
        item.setOrderId(orderId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        orderItemRepository.save(item);
    }
}
