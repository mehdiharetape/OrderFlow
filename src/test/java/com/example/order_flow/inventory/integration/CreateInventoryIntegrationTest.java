package com.example.order_flow.inventory.integration;

import com.example.order_flow.dto.inventory.CreateInventoryDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.InventoryProductExistException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryMovementService;
import com.example.order_flow.service.InventoryService;
import com.example.order_flow.utils.records.InventoryResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

@SpringBootTest
@AutoConfigureMockMvc
//@ActiveProfiles("test")
@Transactional
public class CreateInventoryIntegrationTest {

    private int productId;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private InventoryMovementRepository movementRepository;

    @BeforeEach
    void setUp(){
        Product product = new Product();
        product.setName("TEST-INVENTORY");
        product.setStatus(ProductStatus.ACTIVE);
        product.setCurrentPrice(BigDecimal.valueOf(80.45));

        Product saves = productRepository.save(product);
        productId = saves.getProductId();
    }

    @Test
    void createInventory_positiveQuantity_persistsInventoryAndMovement()
            throws Exception
    {
        postInventory(productId, 10)
                .andExpect(status().isCreated());

        List<InventoryMovement> movements = StreamSupport.stream(movementRepository
                        .findMovementsByProductId(productId).spliterator(), false)
                .toList();

        assertEquals(1, movements.size());

        InventoryMovement movement = movements.get(0);
        assertEquals(10, movement.getPhysicalChange());
        assertEquals(0, movement.getReservedChange());
        assertEquals(MovementReason.INITIAL_STOCK, movement.getReason());
        assertNotNull(movement.getCreatedAt());
    }

    @Test
    void createInventory_zeroQuantity_persistsInventoryWithoutMovement()
        throws Exception
    {
        postInventory(productId, 0)
                .andExpect(status().isCreated());

        List<InventoryMovement> movements = StreamSupport.stream(movementRepository
                        .findMovementsByProductId(productId).spliterator(), false)
                .toList();

        assertTrue(inventoryRepository.existsByProductId(productId));
        assertEquals(0, movements.size());
    }

    @Test
    void createInventory_duplicate_returnsConflictAndKeepsSingleInventory()
        throws Exception
    {
        postInventory(productId, 10).andExpect(status().isCreated());
        postInventory(productId, 5).andExpect(status().isConflict());

        List<InventoryMovement> movements = StreamSupport.stream(movementRepository
                        .findMovementsByProductId(productId).spliterator(), false)
                .toList();

        assertEquals(1, inventoryRepository.findByProductId(productId).stream().count());
        assertEquals(1, movements.size());
    }

    //
    private ResultActions postInventory(int productId, int quantity)
            throws Exception
    {
        CreateInventoryDto dto = new CreateInventoryDto();
        dto.setProductId(productId);
        dto.setTotalQuantity(quantity);

        return mockMvc.perform(post("/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)));
    }

}
