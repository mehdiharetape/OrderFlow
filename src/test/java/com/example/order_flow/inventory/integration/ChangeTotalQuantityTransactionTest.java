package com.example.order_flow.inventory.integration;

import com.example.order_flow.dto.inventory.ChangeTotalQuantityDto;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@SpringBootTest
public class ChangeTotalQuantityTransactionTest {

    @Autowired
    private InventoryService service;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private InventoryMovementRepository movementRepository;
    @Autowired
    private ProductRepository productRepository;

    @MockitoSpyBean
    private InventoryMovementService movementService;

    private Integer productId;
    private Integer inventoryId;

    @BeforeEach
    void setUp() {
        Product product = new Product();
        product.setName("Test-Tx-Change-Total");
        product.setStatus(ProductStatus.ACTIVE);
        product.setCurrentPrice(BigDecimal.valueOf(100.41));
        productId = productRepository.save(product).getProductId();

        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(3);
        inventoryId = inventoryRepository.save(inventory).getInventoryId();
    }

    @AfterEach //because we have no @Transactional here
    void cleanUp() {
        movementRepository.deleteAll(movementsOfProduct());
        inventoryRepository.deleteById(inventoryId);
        productRepository.deleteById(productId);
    }

    @Test
    void changeTotalQuantity_rollsBackQuantityChange_whenMovementFails(){

        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setProductId(productId);
        dto.setAmount(5);

        doThrow(new IllegalStateException("Simulated Exception"))
                .when(movementService).createInventoryMovement(any(CreateMovementDto.class));

        assertThrows(IllegalStateException.class,
                () -> service.changeTotalQuantity(dto));

        Inventory after = inventoryRepository.findById(inventoryId).orElseThrow();
        assertEquals(10, after.getTotalQuantity());
        assertEquals(0, movementsOfProduct().size());

        verify(movementService).createInventoryMovement(any(CreateMovementDto.class));
    }

    @Test
    void changeTotalQuantity_concurrentIncrements_noLostUpdate()
        throws Exception{

        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setProductId(productId);
        dto.setAmount(1);

        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++){
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                return service.changeTotalQuantity(dto);
            }));
        }

        ready.await();
        start.countDown();

        for(Future<?> f : futures){
            f.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();

        Inventory after = inventoryRepository.findById(inventoryId).orElseThrow();
        assertEquals(30, after.getTotalQuantity());  // 10 + 20
        assertEquals(20, movementsOfProduct().size());
    }

    //-----------------
    private List<InventoryMovement> movementsOfProduct() {
        return StreamSupport.stream(movementRepository.findAll().spliterator(), false)
                .filter(m -> productId.equals(m.getProductId()))
                .toList();
    }
}
