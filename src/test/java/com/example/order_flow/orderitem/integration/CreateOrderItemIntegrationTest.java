package com.example.order_flow.orderitem.integration;

import com.example.order_flow.dto.order.OrderItemRequestDto;
import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.OrderItem;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.OrderNotFoundException;
import com.example.order_flow.exceptions.OrderNotOpenException;
import com.example.order_flow.exceptions.ProductNotAvailableException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.repository.orderflow.OrderItemRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.OrderItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CreateOrderItemIntegrationTest {

    @Autowired private ProductRepository productRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderItemService orderItemService;
    @Autowired private OrderItemRepository orderItemRepository;

    private Product product1;
    private Product product2;
    private Product product3;
    private Integer orderId;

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

        Product p3 = new Product();
        p3.setName("Test-Item-3-"+ UUID.randomUUID().toString().substring(0,8));
        p3.setStatus(ProductStatus.INACTIVE);
        p3.setCurrentPrice(new BigDecimal("400.00"));
        product3 = productRepository.save(p3);
    }

    @Test
    void createOrderItems_happyFlow(){
        Integer productId1 = product1.getProductId();
        Integer productId2 = product2.getProductId();

        OrderItemRequestDto r1 = createRequest(productId1, 2);
        OrderItemRequestDto r2 = createRequest(productId2, 1);

        List<Integer> ids = orderItemService.createOrderItems(orderId, List.of(r1, r2));

        OrderItem item_1 = orderItemRepository.findById(ids.get(0)).orElseThrow();
        OrderItem item_2 = orderItemRepository.findById(ids.get(1)).orElseThrow();

        assertEquals(orderId, item_1.getOrderId());
        assertEquals(productId1, item_1.getProductId());
        assertEquals(2, item_1.getQuantity());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(item_1.getUnitPrice()));

        assertEquals(orderId, item_2.getOrderId());
        assertEquals(productId2, item_2.getProductId());
        assertEquals(1, item_2.getQuantity());
        assertEquals(0, new BigDecimal("200.00")
                .compareTo(item_2.getUnitPrice()));
    }

    @Test
    void createOrderItems_priceIsSnapshot(){

        OrderItemRequestDto r1 = createRequest(product1.getProductId(), 2);
        List<Integer> ids = orderItemService.createOrderItems(orderId, List.of(r1));

        productRepository.updateProductNamePrice(product1.getProductId(), null,
                new BigDecimal("300.00"));

        assertEquals(0, new BigDecimal("300.00")
                .compareTo(productRepository.findById(product1.getProductId()).orElseThrow()
                        .getCurrentPrice()));

        OrderItem reloaded = orderItemRepository.findById(ids.get(0)).orElseThrow();
        assertEquals(0, new BigDecimal("100.00").compareTo(reloaded.getUnitPrice()));
    }

    @Test
    void createOrderItems_inactiveProduct_throws_ProductNotAvailableException(){
        OrderItemRequestDto r1 = createRequest(product3.getProductId(), 2);

        assertThrows(ProductNotAvailableException.class,
                () -> orderItemService.createOrderItems(orderId, List.of(r1)));

        assertTrue(itemsOf(orderId).isEmpty());
    }

    @Test
    void createOrderItems_ProductNotFound(){
        OrderItemRequestDto r1 = createRequest(Integer.MAX_VALUE, 1);

        assertThrows(ProductNotFoundException.class,
                () -> orderItemService.createOrderItems(orderId, List.of(r1)));

        assertTrue(itemsOf(orderId).isEmpty());
    }

    @Test
    void createOrderItems_OrderNotFound(){
        OrderItemRequestDto r1 = createRequest(product1.getProductId(), 1);

        assertThrows(OrderNotFoundException.class,
                () -> orderItemService.createOrderItems(Integer.MAX_VALUE, List.of(r1)));

        assertTrue(itemsOf(orderId).isEmpty());
    }

    @ParameterizedTest
    @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = "PENDING_PAYMENT")
    void createOrderItems_OrderNotOpen(OrderStatus status){

        Order order = new Order();
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(status);
        order.setExpireAt(LocalDateTime.now().plusMinutes(60));
        order.setTotalAmount(BigDecimal.ZERO);
        Integer oid = orderRepository.save(order).getOrderId();

        OrderItemRequestDto r1 = createRequest(product1.getProductId(), 1);
        assertThrows(OrderNotOpenException.class,
                () -> orderItemService.createOrderItems(oid, List.of(r1)));

        assertTrue(itemsOf(orderId).isEmpty());
    }

    //---------------------------------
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
