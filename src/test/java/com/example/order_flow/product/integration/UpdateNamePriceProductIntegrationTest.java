package com.example.order_flow.product.integration;

import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.repository.orderflow.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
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
public class UpdateNamePriceProductIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ProductRepository productRepository;

    private Integer productId_A;
    private Integer productId_B;
    private String name_A;
    private String name_B;

    @BeforeEach
    void setUp(){
        name_A = "Test-Upd-A"+ UUID.randomUUID().toString().substring(0,8);
        Product productA = new Product();
        productA.setName(name_A);
        productA.setCurrentPrice(new BigDecimal("100.00"));
        productA.setStatus(ProductStatus.INACTIVE);
        productId_A = productRepository.save(productA).getProductId();

        name_B = "Test-Upd-B"+ UUID.randomUUID().toString().substring(0,8);
        Product productB = new Product();
        productB.setName(name_B);
        productB.setCurrentPrice(new BigDecimal("110.00"));
        productB.setStatus(ProductStatus.INACTIVE);
        productId_B = productRepository.save(productB).getProductId();
    }

    @Test
    void updateProductNamePrice_NameChangedOnly() throws Exception{
        String uuid = UUID.randomUUID().toString().substring(0,8);
        String newName = "   NewName-" + uuid + "   ";

        String content = """
                {"name" : "%s"}""".formatted(newName);

        mockMvc.perform(patch("/product/{productId}", productId_A)
                .contentType(MediaType.APPLICATION_JSON)
                .content(content)).andExpect(status().isOk())
                .andExpect(content()
                        .string("Product '" + productId_A + "' updated successfully."));

        Product product = productRepository.findById(productId_A).orElseThrow();

        assertEquals("NewName-" + uuid, product.getName());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(product.getCurrentPrice()));
        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }

    @Test
    void updateProductNamePrice_PriceChangedOnly() throws Exception{

        String content = """
                {"newPrice" : %s}""".formatted("120.11");

        mockMvc.perform(patch("/product/{productId}", productId_A)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content)).andExpect(status().isOk())
                .andExpect(content()
                        .string("Product '" + productId_A + "' updated successfully."));

        Product product = productRepository.findById(productId_A).orElseThrow();

        assertEquals(name_A, product.getName());
        assertEquals(0, new BigDecimal("120.11")
                .compareTo(product.getCurrentPrice()));
        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }

    @Test
    void updateProductNamePrice_ChangeNameAndPrice() throws Exception{

        String uuid = UUID.randomUUID().toString().substring(0,8);
        String newName = "   NewName-" + uuid + "   ";
        String content = """
                {"name":"%s" ,"newPrice" : %s}""".formatted(newName ,"120.11");

        mockMvc.perform(patch("/product/{productId}", productId_A)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content)).andExpect(status().isOk())
                .andExpect(content()
                        .string("Product '" + productId_A + "' updated successfully."));

        Product product = productRepository.findById(productId_A).orElseThrow();

        assertEquals("NewName-" + uuid, product.getName());
        assertEquals(0, new BigDecimal("120.11")
                .compareTo(product.getCurrentPrice()));
        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }

    @Test
    void updateProductNamePrice_sameValues() throws Exception{

        String content = """
                {"name":"%s" ,"newPrice" : %s}""".formatted(name_A,"100.00");

        mockMvc.perform(patch("/product/{productId}", productId_A)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content)).andExpect(status().isOk())
                .andExpect(content()
                        .string("Product '" + productId_A + "' updated successfully."));

        Product product = productRepository.findById(productId_A).orElseThrow();

        assertEquals(name_A, product.getName());
        assertEquals(0, new BigDecimal("100.00")
                .compareTo(product.getCurrentPrice()));
        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }


    @ParameterizedTest
    @ValueSource(strings = {"", "     "})
    void updateProductNamePrice_DuplicateWhenChangeName(String space) throws Exception{
        String content = """
                {"name": "%s", "newPrice" : %s}"""
                .formatted(space+name_A,"99.11");

        mockMvc.perform(patch("/product/{productId}", productId_B)
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
                .andExpect(status().isConflict());

        Product product = productRepository.findById(productId_B).orElseThrow();

        assertEquals(name_B, product.getName());
        assertEquals(0, new BigDecimal("110.00")
                .compareTo(product.getCurrentPrice()));
        assertEquals(ProductStatus.INACTIVE, product.getStatus());
    }

    @Test
    void updateProductNamePrice_productNotFound() throws Exception{
        mockMvc.perform(patch("/product/{productId}", Integer.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name" : "Some-New-Name"}"""))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product not found!"));
    }
}
