package com.example.order_flow.inventory.integration;

import com.example.order_flow.dto.inventory.CreateInventoryDto;
import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryMovementService;
import com.example.order_flow.service.InventoryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@SpringBootTest
public class CreateInventoryTransactionalTest {
    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private InventoryMovementRepository movementRepository;
    @MockitoSpyBean
    private InventoryMovementService movementService;

    private Integer productId;

    @BeforeEach
    void setUp(){
        Product product = new Product();
        product.setName("Test-Tx-Change-Total");
        product.setStatus(ProductStatus.ACTIVE);
        product.setCurrentPrice(BigDecimal.valueOf(100.41));
        productId = productRepository.save(product).getProductId();
    }

    @AfterEach
    void cleanUp(){
        movementRepository.deleteAll(movementsOfProduct());
        inventoryRepository.deleteById(inventoryRepository
                .findByProductId(productId).get().getInventoryId());
        productRepository.deleteById(productId);
    }

    @Test
    void createInventory_rollbackWhenMovementFails(){

        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(productId);
        dto.setTotalQuantity(15);

        doThrow(new IllegalStateException("Simulated Exception."))
                .when(movementService).createInventoryMovement(any(CreateMovementDto.class));

        assertThrows(IllegalStateException.class,
                () -> inventoryService.createInventory(dto));

        assertFalse(inventoryRepository.existsByProductId(productId));
        assertEquals(0, movementsOfProduct().size());

        verify(movementService).createInventoryMovement(any(CreateMovementDto.class));
    }

    private List<InventoryMovement> movementsOfProduct(){
        return StreamSupport.stream(movementRepository
                .findAll().spliterator(), false).filter(
                x -> Objects.equals(x.getProductId(), productId)).toList();
    }
}
