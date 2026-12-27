package com.example.order_flow.product.web;

import com.example.order_flow.controller.ProductController;
import com.example.order_flow.dto.product.CreateProductDto;
import com.example.order_flow.exceptions.ProductExistsException;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
public class CreateProductWebmvcTests {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ProductService productService;

    @Test
    //successful and check name trim
    void createProductSuccessful() throws Exception{
        String content = """
                {"name" : "  Glass  ", "currentPrice" : 56.91}
                """;

        when(productService.createProduct(any(CreateProductDto.class)))
                .thenReturn(1001);

        mockMvc.perform(post("/product")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
                .andExpect(status().isCreated())
                .andExpect(content()
                        .string("Product created successfully with id '1001'."));

        ArgumentCaptor<CreateProductDto> captor =
                ArgumentCaptor.forClass(CreateProductDto.class);
        verify(productService).createProduct(captor.capture());

        assertEquals("Glass", captor.getValue().getName());
        assertEquals(0, new BigDecimal("56.91")
                .compareTo(captor.getValue().getCurrentPrice()));
    }

    //chack name
    @Test
    void createProductUnsuccessful_fieldNameNotExists() throws Exception{
        String content = """
                {"currentPrice" : 56.91}
                """;

        mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON)
                .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @ParameterizedTest
    @ValueSource(strings =
            {"", "   ", "  ab   ", "  abcd  ","abcd"})
    void createProductUnsuccessful_invalidProductName(String name) throws Exception{
        String content = """
                {"name" : "%s", "currentPrice" : 56.91}""".formatted(name);

        mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void createProductUnsuccessful_nameTooLong() throws Exception {
        String content = """
            {"name" : "%s", "currentPrice" : 56.91}""".formatted("a".repeat(201));

        mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    //price check
    @Test
    void createProductUnsuccessful_fieldCurrentPriceNotExists() throws Exception{
        String content = """
                {"name" : "Glass"}
                """;

        mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-1", "10.123", "99999999999.99", "\"abc\""})
    void createProductUnsuccessful_invalidCurrentPrice(String currentPrice) throws Exception{
        String content = """
                {"name" : "Glass", "currentPrice" : %s}""".formatted(currentPrice);

        mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    //on bound parameters
    @ParameterizedTest
    @ValueSource(ints = {5, 200})
    void createProductSuccessful_nameLengthIsOnBound(int length) throws Exception{
        String content = """
                {"name" : "%s", "currentPrice" : 56.91}""".formatted("a".repeat(length));

        when(productService.createProduct(any(CreateProductDto.class)))
                .thenReturn(1001);

        mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isCreated())
                .andExpect(content()
                        .string("Product created successfully with id '1001'."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.01", "9999999999.99"})
    void createProductSuccessful_currentPriceIsOnBound(String currentPrice) throws Exception{
        String content = """
                {"name" : "Glass", "currentPrice" : %s}""".formatted(currentPrice);

        when(productService.createProduct(any(CreateProductDto.class)))
                .thenReturn(1001);

        mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isCreated())
                .andExpect(content()
                        .string("Product created successfully with id '1001'."));

    }

    //duplicate name
    @Test
    void createProduct_DuplicateProductName() throws Exception{
        String content = """
                {"name" : "  Glass  ", "currentPrice" : 56.91}
                """;

        DuplicateKeyException e = new DuplicateKeyException("dup");
        when(productService.createProduct(any(CreateProductDto.class)))
                .thenThrow(new ProductExistsException("product exists.", e));

        mockMvc.perform(post("/product")
                .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isConflict())
                .andExpect(content().string("product exists."));
    }

    @Test
    void createProduct_invalidJsonFormat() throws Exception{
        String content = """
                {"name" : "  Glass  ", "currentPrice" : 56.91
                """;

        mockMvc.perform(post("/product")
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }
}
