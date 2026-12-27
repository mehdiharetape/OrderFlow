package com.example.order_flow.product.integration;

import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.repository.orderflow.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class CreateProductIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ProductRepository productRepository;

    @Test
    public void createProduct_successfulPath() throws Exception{
        String name = "Product-" + UUID.randomUUID().toString().substring(0, 8);
        String content = """
                {"name" : "%s", "currentPrice" : 56.91}""".formatted(name);

        MvcResult result = mockMvc.perform(post("/product")
                .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isCreated())
                .andReturn();

        Integer id = extractId(result);

        Product product = productRepository.findById(id).orElseThrow();

        assertEquals(name, product.getName());
        assertEquals(ProductStatus.INACTIVE, product.getStatus());
        assertEquals(0, new BigDecimal("56.91")
                .compareTo(product.getCurrentPrice()));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void createProduct_duplicateProductName(boolean padSecondName) throws Exception{

        String name = "Product-" + UUID.randomUUID().toString().substring(0, 8);
        String secondName = padSecondName ? "   " + name + "   " : name;

        String content_1 = """
                {"name" : "%s", "currentPrice" : 56.91}""".formatted(name);
        String content_2 = """
                {"name" : "%s", "currentPrice" : 60.65}""".formatted(secondName);

        MvcResult result = mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON).content(content_1))
                .andExpect(status().isCreated()).andReturn();
        mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON).content(content_2))
                .andExpect(status().isConflict())
                .andExpect(content().string("Product name already exists!"));

        Product product = productRepository.findById(extractId(result)).orElseThrow();

        assertEquals(name, product.getName());
        assertEquals(ProductStatus.INACTIVE, product.getStatus());
        assertEquals(0, new BigDecimal("56.91")
                .compareTo(product.getCurrentPrice()));
    }

    @Test
    void createProduct_successful_MaxCurrentPrice_MaxNameChars() throws Exception{
        String name = UUID.randomUUID().toString().substring(0, 8) + "a".repeat(192);

        String content = """
                {"name" : "%s", "currentPrice" : 9999999999.99}
                """.formatted(name);

        MvcResult result = mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isCreated())
                .andReturn();

        Product product = productRepository.findById(extractId(result)).orElseThrow();
        assertEquals(name, product.getName());
        assertEquals(0, new BigDecimal("9999999999.99")
                .compareTo(product.getCurrentPrice()));
    }

    //------------------------
    private Integer extractId(MvcResult result) throws Exception{
        String body = result.getResponse().getContentAsString();
        Matcher m = Pattern.compile("id '(\\d+)'").matcher(body);
        assertTrue(m.find());
        return Integer.valueOf(m.group(1));
    }
}
