package com.example.order_flow.inventory.integration;

import com.example.order_flow.dto.inventory.ChangeTotalQuantityDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ChangeTotalQuantityIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private InventoryMovementRepository movementRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ObjectMapper objectMapper;

    private Integer inventoryId;
    private Integer productId;

    @BeforeEach
    void setUp(){
        Product product = new Product();
        product.setName("Test-Change-Total");
        product.setStatus(ProductStatus.ACTIVE);
        product.setCurrentPrice(BigDecimal.valueOf(100.41));
        productId = productRepository.save(product).getProductId();


        Inventory inventory = new Inventory();
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(3);
        inventory.setProductId(productId);
        inventoryId = inventoryRepository.save(inventory).getInventoryId();
    }

    @Test
    public void changeTotalQuantity_successPositiveAmount() throws Exception{
        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setAmount(5);
        dto.setProductId(productId);

        mockMvc.perform(patch("/inventory/product")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();
        List<InventoryMovement> movements = movementsOfProduct();

        //inventory asserts
        assertEquals(15, inventory.getTotalQuantity());
        assertEquals(3, inventory.getReservedQuantity());
        assertEquals(productId, inventory.getProductId());

        //movements asserts
        assertEquals(1, movements.size());
        assertEquals(MovementReason.CHANGE_TOTAL_QUANTITY,
                movements.get(0).getReason());
        assertEquals(5, movements.get(0).getPhysicalChange());
        assertEquals(0, movements.get(0).getReservedChange());
        assertNull(movements.get(0).getOrderId());
        assertEquals(productId, movements.get(0).getProductId());
    }

    @Test
    public void changeTotalQuantity_successNegativeAmount() throws Exception{
        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setAmount(-7);
        dto.setProductId(productId);

        mockMvc.perform(patch("/inventory/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();
        List<InventoryMovement> movements = movementsOfProduct();

        //inventory asserts
        assertEquals(3, inventory.getTotalQuantity());
        assertEquals(3, inventory.getReservedQuantity());
        assertEquals(productId, inventory.getProductId());

        //movements asserts
        assertEquals(1, movements.size());
        assertEquals(MovementReason.CHANGE_TOTAL_QUANTITY,
                movements.get(0).getReason());
        assertEquals(-7, movements.get(0).getPhysicalChange());
        assertEquals(0, movements.get(0).getReservedChange());
        assertNull(movements.get(0).getOrderId());
        assertEquals(productId, movements.get(0).getProductId());
    }

    @Test
    public void changeTotalQuantity_whenBelowReserved_returns400AndKeepsData()
            throws Exception{
        ChangeTotalQuantityDto dto = new ChangeTotalQuantityDto();
        dto.setAmount(-8);
        dto.setProductId(productId);

        mockMvc.perform(patch("/inventory/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(
                        "Invalid amount to change quantity!"));

        Inventory inventory = inventoryRepository.findById(inventoryId).orElseThrow();

        //inventory asserts
        assertEquals(10, inventory.getTotalQuantity());
        assertEquals(3, inventory.getReservedQuantity());
        assertEquals(productId, inventory.getProductId());

        //movements asserts
        assertEquals(0, movementsOfProduct().size());
    }

    //---------------------
    private List<InventoryMovement> movementsOfProduct() {
        return StreamSupport.stream(movementRepository.findAll().spliterator(), false)
                .filter(m -> productId.equals(m.getProductId()))
                .toList();
    }
}
