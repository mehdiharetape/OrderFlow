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
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CancelReservationDuplicateGuardTest {
    @Autowired
    private InventoryMovementRepository movementRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private InventoryService inventoryService;

    private Integer productId;
    private Integer inventoryId;
    private Integer orderA;
    private Integer orderB;

    @BeforeEach
    void setUp() {
        Product product = new Product();
        product.setName("Test-Cancel-Duplicate");
        product.setStatus(ProductStatus.ACTIVE);
        product.setCurrentPrice(BigDecimal.valueOf(100.41));
        productId = productRepository.save(product).getProductId();

        Inventory inventory = new Inventory();
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(0);
        inventory.setProductId(productId);
        inventoryId = inventoryRepository.save(inventory).getInventoryId();

        orderA = createOrder();
        orderB = createOrder();

        inventoryService.reservation(productId, dto(orderA, 3));
        inventoryService.reservation(productId, dto(orderB, 3));
    }

    @AfterEach
    void cleanUp() {
        movementRepository.deleteAll(movementsOfProduct());
        inventoryRepository.deleteById(inventoryId);
        orderRepository.deleteById(orderA);
        orderRepository.deleteById(orderB);
        productRepository.deleteById(productId);
    }

    @Test
    void cancelReservation_rejectCancelReserveForSameOrder(){

        assertEquals(6, reservedQuantity());

        inventoryService.cancelReservation(productId, dto(orderA, 3));
        assertEquals(3, reservedQuantity());

        RuntimeException e = assertThrows(RuntimeException.class,
                () -> inventoryService.cancelReservation(productId, dto(orderA, 3)));
        assertFalse(e instanceof InvalidReservationAmountException);

        assertEquals(3, reservedQuantity());
        long cancelAmountOfA = movementsOfProduct().stream()
                .filter(m -> Objects.equals(m.getOrderId(), orderA))
                .filter(m -> m.getReason() == MovementReason.CANCEL_RESERVATION)
                .count();
        assertEquals(1, cancelAmountOfA);
    }

    //-------------helpers------------------
    private List<InventoryMovement> movementsOfProduct(){
        return StreamSupport.stream(movementRepository
                .findAll().spliterator(), false).filter(
                x -> Objects.equals(x.getProductId(), productId)).toList();
    }

    private Integer reservedQuantity(){
        return inventoryRepository.findById(inventoryId)
                .orElseThrow().getReservedQuantity();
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
