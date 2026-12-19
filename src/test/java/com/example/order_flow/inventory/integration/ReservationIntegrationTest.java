package com.example.order_flow.inventory.integration;

import com.example.order_flow.dto.inventory.ReservationChangeDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.InvalidReservationAmountException;
import com.example.order_flow.exceptions.InventoryNotFoundForProductException;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryService;
import com.example.order_flow.utils.records.InventoryResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ReservationIntegrationTest {
    @Autowired
    private InventoryMovementRepository movementRepository;
    @Autowired
    private InventoryService service;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;

    private Integer productId;
    private Integer inventoryId;
    private Integer orderId;

    @BeforeEach
    void setUp(){
        Product product = new Product();
        product.setName("Test-Reservation");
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
        inventory.setReservedQuantity(3);
        inventory.setProductId(productId);
        inventoryId = inventoryRepository.save(inventory).getInventoryId();
    }

    @Test
    public void reservationInventoryHappyFlow(){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(orderId);
        dto.setReserveAmount(7);

        //act
        InventoryResult result = service.reservation(productId, dto);

        Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();
        InventoryMovement movement = movementRepository
                .findById(result.inventoryMovement()).orElseThrow();

        //inventory
        assertNotNull(result);
        assertEquals(10, inventory.getReservedQuantity());
        assertEquals(productId, inventory.getProductId());
        assertEquals(10, inventory.getTotalQuantity());

        //movement
        assertEquals(result.inventoryMovement(), movement.getInventoryMovementId());
        assertEquals(7, movement.getReservedChange());
        assertEquals(0, movement.getPhysicalChange());
        assertEquals(productId, movement.getProductId());
        assertEquals(orderId, movement.getOrderId());
        assertEquals(MovementReason.RESERVATION, movement.getReason());
    }

    @Test
    public void invalidReservationAmountTest(){
        ReservationChangeDto dto = new ReservationChangeDto();
        dto.setOrderId(orderId);
        dto.setReserveAmount(8);

        //act
        assertThrows(InvalidReservationAmountException.class,
                () -> service.reservation(productId, dto));

        Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();
        List<InventoryMovement> movements = StreamSupport.stream(movementRepository
                .findAll().spliterator(), false).filter(
                        x -> Objects.equals(x.getProductId(), productId)).toList();

        //inventory
        assertEquals(3, inventory.getReservedQuantity());
        assertEquals(productId, inventory.getProductId());
        assertEquals(10, inventory.getTotalQuantity());

        //movement
        assertEquals(0, movements.size());
    }

}
