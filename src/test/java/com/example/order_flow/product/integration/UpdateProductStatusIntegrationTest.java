package com.example.order_flow.product.integration;

import com.example.order_flow.entity.Inventory;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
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

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class UpdateProductStatusIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private ProductRepository productRepository;

    private Integer productId;
    private Integer productId_C;
    private String name;
    private String nameC;

    @BeforeEach
    void setUp(){
        name = "Test-Upd-A"+ UUID.randomUUID().toString().substring(0,8);
        Product product = new Product();
        product.setName(name);
        product.setCurrentPrice(new BigDecimal("100.00"));
        product.setStatus(ProductStatus.INACTIVE);
        productId = productRepository.save(product).getProductId();

        //----------------------------

        Product productB = new Product();
        productB.setName("Test-Upd-B"+ UUID.randomUUID().toString().substring(0,8));
        productB.setCurrentPrice(new BigDecimal("110.00"));
        productB.setStatus(ProductStatus.INACTIVE);
        Integer productIdB = productRepository.save(productB).getProductId();

        Inventory inventory = new Inventory();
        inventory.setProductId(productIdB);
        inventory.setTotalQuantity(11);
        inventory.setReservedQuantity(2);
        inventoryRepository.save(inventory);

        //-----------------------
        nameC = "Test-Upd-C"+ UUID.randomUUID().toString().substring(0,8);
        Product productC = new Product();
        productC.setName(nameC);
        productC.setCurrentPrice(new BigDecimal("120.00"));
        productC.setStatus(ProductStatus.ACTIVE);
        productId_C = productRepository.save(productC).getProductId();

        Inventory inventory1 = new Inventory();
        inventory1.setProductId(productId_C);
        inventory1.setTotalQuantity(12);
        inventory1.setReservedQuantity(1);
        inventoryRepository.save(inventory1);
    }

    @Test
    void updateStaus_activate_withInventory() throws Exception{

        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setTotalQuantity(10);
        inventory.setReservedQuantity(3);
        inventoryRepository.save(inventory);

        String content = """
                {"status" : "ACTIVE"}""";

        mockMvc.perform(patch("/product/{productId}/status", productId)
                .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isOk())
                .andExpect(content()
                        .string("Product status updated successfully."));

        Product product = productRepository.findById(productId).orElseThrow();
        assertEquals(name, product.getName());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(product.getCurrentPrice()));
        assertEquals(ProductStatus.ACTIVE, product.getStatus());
    }

    @Test
    void updateStaus_activate_withOutInventory_conflict() throws Exception{

        String content = """
                {"status" : "ACTIVE"}""";

        mockMvc.perform(patch("/product/{productId}/status", productId)
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isConflict())
                .andExpect(content()
                        .string("There is no inventory for this product."));

        Product product = productRepository.findById(productId).orElseThrow();
        assertEquals(name, product.getName());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(product.getCurrentPrice()));
        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }

    @Test
    void updateStaus_activateAgain() throws Exception{

        String content = """
                {"status" : "ACTIVE"}""";

        mockMvc.perform(patch("/product/{productId}/status", productId_C)
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isOk())
                .andExpect(content()
                        .string("Product status updated successfully."));

        Product product = productRepository.findById(productId_C).orElseThrow();
        assertEquals(nameC, product.getName());
        assertEquals(0, new BigDecimal("120.00")
                .compareTo(product.getCurrentPrice()));
        assertEquals(ProductStatus.ACTIVE, product.getStatus());
    }

    @Test
    void updateStaus_productNotFound() throws Exception{
        String content = """
                {"status" : "ACTIVE"}""";

        mockMvc.perform(patch("/product/{productId}/status", Integer.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isNotFound())
                .andExpect(content()
                        .string("Product not found!"));
    }

    @Test
    void updateStatus_inactivate_productWithInventoryAndReservation_isAllowed() throws Exception{
        String content = """
                {"status" : "INACTIVE"}""";

        mockMvc.perform(patch("/product/{productId}/status", productId_C)
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isOk())
                .andExpect(content()
                        .string("Product status updated successfully."));

        Product product = productRepository.findById(productId_C).orElseThrow();
        assertEquals(nameC, product.getName());
        assertEquals(0, new BigDecimal("120.00")
                .compareTo(product.getCurrentPrice()));
        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }
}
