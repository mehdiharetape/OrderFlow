package com.example.order_flow.inventory.integration;

import com.example.order_flow.dto.inventory.ReservationChangeDto;
import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.InvalidReservationAmountException;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryMovementService;
import com.example.order_flow.service.InventoryService;
import com.example.order_flow.service.OrderService;
import com.example.order_flow.utils.records.InventoryResult;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
public class CancelReservationTransactionalTest {
    @MockitoSpyBean
    private InventoryMovementService movementService;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private InventoryMovementRepository movementRepository;

    private final List<Integer> orderIds = new ArrayList<>();

    private Integer productId;
    private Integer orderId;
    private Integer inventoryId;

    @BeforeEach
    void setUp(){
        Product product = new Product();
        product.setName("Test-Cancel-Tx");
        product.setStatus(ProductStatus.ACTIVE);
        product.setCurrentPrice(BigDecimal.valueOf(100.41));
        productId = productRepository.save(product).getProductId();

        Order order = new Order();
        order.setTotalAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setCreatedAt(LocalDateTime.of(2026, 10, 9,
                11, 00, 00));
        order.setExpireAt(LocalDateTime.of(2026, 12, 29,
                11, 00, 00));
        orderId = orderRepository.save(order).getOrderId();

        Inventory inventory = new Inventory();
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(10);
        inventory.setProductId(productId);
        inventoryId = inventoryRepository.save(inventory).getInventoryId();

        for (int i = 0;i < 20; i++)
            orderIds.add(createOrder());

    }

    @AfterEach
    void cleanUp(){
        movementRepository.deleteAll(movementsOfProduct());
        inventoryRepository.deleteById(inventoryId);
        orderRepository.deleteById(orderId);
        orderIds.forEach(orderRepository::deleteById);
        productRepository.deleteById(productId);
    }

    @Test
    void cancelInventoryShouldRollBackWhenException(){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(orderId);
        dto.setReserveAmount(5);

        doThrow(new IllegalStateException("Simulated Exception."))
                .when(movementService).createInventoryMovement(any(CreateMovementDto.class));

        assertThrows(IllegalStateException.class,
                () -> inventoryService.cancelReservation(productId, dto));

        Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();


        assertEquals(10, inventory.getReservedQuantity());
        assertEquals(10, inventory.getTotalQuantity());

        assertEquals(0, movementsOfProduct().size());
    }

    @Test
    void cancelReservationConcurrent_neverCancelReserveLessThanReserveQuantity()
            throws Exception{

        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<InventoryResult>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++){
            int index = i;
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                return inventoryService
                        .cancelReservation(productId, dto(orderIds.get(index),1));
            }));
        }
        ready.await();
        start.countDown();

        int success = 0;
        int rejected = 0;
        for (Future<InventoryResult> f : futures){
            try {
                f.get(30, TimeUnit.SECONDS);
                success++;
            }
            catch (ExecutionException e){
                assertInstanceOf(InvalidReservationAmountException.class,
                        e.getCause());
                rejected++;
            }
        }
        pool.shutdown();

        assertEquals(10, success);
        assertEquals(10, rejected);

        Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();
        assertEquals(0, inventory.getReservedQuantity());
        assertEquals(10, movementsOfProduct().size());
    }

    //-------------helpers------------------
    private List<InventoryMovement> movementsOfProduct(){
        return StreamSupport.stream(movementRepository
                .findAll().spliterator(), false).filter(
                x -> Objects.equals(x.getProductId(), productId)).toList();
    }

    private Integer createOrder() {
        Order order = new Order();
        order.setTotalAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setCreatedAt(LocalDateTime.of(2026,
                10, 9, 11, 0, 0));
        order.setExpireAt(LocalDateTime.of(2026,
                12, 29, 11, 0, 0));
        return orderRepository.save(order).getOrderId();
    }

    private ReservationChangeDto dto(Integer orderId, int amount) {
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(orderId);
        dto.setReserveAmount(amount);
        return dto;
    }
}
