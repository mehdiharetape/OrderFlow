package com.example.order_flow.orderitem.integration;

import com.example.order_flow.dto.order.OrderItemRequestDto;
import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.OrderItem;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.repository.orderflow.OrderItemRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.OrderItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class CreateOrderItemAtomicityTest {

    @Autowired private ProductRepository productRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderItemService orderItemService;
    @Autowired private OrderItemRepository orderItemRepository;

    private Integer orderId;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp(){
        Order order = new Order();
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setExpireAt(LocalDateTime.now().plusMinutes(60));
        order.setTotalAmount(BigDecimal.ZERO);
        orderId = orderRepository.save(order).getOrderId();

        Product p1 = new Product();
        p1.setName("Test-Item-1-"+ UUID.randomUUID().toString().substring(0,8));
        p1.setStatus(ProductStatus.ACTIVE);
        p1.setCurrentPrice(new BigDecimal("100.00"));
        product1 = productRepository.save(p1);

        Product p2 = new Product();
        p2.setName("Test-Item-2-"+ UUID.randomUUID().toString().substring(0,8));
        p2.setStatus(ProductStatus.ACTIVE);
        p2.setCurrentPrice(new BigDecimal("200.00"));
        product2 = productRepository.save(p2);
    }

    @AfterEach
    void cleanUp() {
        if (orderId != null) {
            orderItemRepository.deleteAll(itemsOf(orderId));
            orderRepository.deleteById(orderId);
        }
        if (product1 != null) productRepository.deleteById(product1.getProductId());
        if (product2 != null) productRepository.deleteById(product2.getProductId());
    }

    @Test
    void createOrderItem_mustRollback_whenSaveItemFailed(){

        Integer productId1 = product1.getProductId();
        Integer productId2 = product2.getProductId();

        OrderItemRequestDto r1 = createRequest(productId1, 2);
        OrderItemRequestDto r2 = createRequest(productId2, 1);
        OrderItemRequestDto r3 = createRequest(Integer.MAX_VALUE, 1);

        assertThrows(ProductNotFoundException.class,
                () -> orderItemService.createOrderItems(orderId, List.of(r1, r2, r3)));

        assertTrue(itemsOf(orderId).isEmpty());

    }

    //-----------------------
    private OrderItemRequestDto createRequest(int productId, int quantity){
        OrderItemRequestDto request = new OrderItemRequestDto();
        request.setProductId(productId);
        request.setQuantity(quantity);
        return request;
    }

    private List<OrderItem> itemsOf(Integer orderId){
        return StreamSupport.stream(orderItemRepository.findAll()
                        .spliterator(), false)
                .filter(i -> Objects.equals(i.getOrderId(), orderId)).toList();
    }
}
