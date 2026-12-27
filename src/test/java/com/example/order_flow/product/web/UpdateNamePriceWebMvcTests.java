package com.example.order_flow.product.web;

import com.example.order_flow.controller.ProductController;
import com.example.order_flow.dto.product.UpdateProductNamePriceDto;
import com.example.order_flow.exceptions.ProductExistsException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
public class UpdateNamePriceWebMvcTests {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private ProductService productService;

    @ParameterizedTest(name = "name={0},price={1}")
    @MethodSource("productUpdateNamePriceArgs")
    void successfulUpdateNamePrice_withValidParameters(String name, BigDecimal price)
            throws Exception{

        UpdateProductNamePriceDto dto = new UpdateProductNamePriceDto();
        dto.setName(name);
        dto.setNewPrice(price);

        mockMvc.perform(patch("/product/{productId}", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Product '1001' updated successfully."));

        ArgumentCaptor<UpdateProductNamePriceDto> captor =
                ArgumentCaptor.forClass(UpdateProductNamePriceDto.class);
        verify(productService).updateNamePrice(eq(1001), captor.capture());

        if (name == null) assertNull(captor.getValue().getName());
        else assertEquals("Product-1", captor.getValue().getName());

        if (price == null) assertNull(captor.getValue().getNewPrice());
        else assertEquals(0, captor.getValue().getNewPrice()
                .compareTo(new BigDecimal("51.92")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"""
            {"name":null, "newPrice":null}""", "{}"})
    void updateNamePrice_bothNull_emptyJson(String content) throws Exception{

        mockMvc.perform(patch("/product/{productId}", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @ParameterizedTest //************************
    @ValueSource(strings = {"", "     ", "  ab   ", "abcd", "   abcd   "})
    void updateNamePrice_invalidName(String name) throws Exception{

        String content = """
                {"name" : "%s", "newPrice" : 56.91}""".formatted(name);

        mockMvc.perform(patch("/product/{productId}", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void updateNamePrice_nameToLong() throws Exception{

        String content = """
                {"name" : "%s", "newPrice" : 56.91}""".formatted("a".repeat(201));

        mockMvc.perform(patch("/product/{productId}", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "10.123", "99999999999.99", "\"abc\""})
    void updateNamePrice_invalidPrice(String price) throws Exception{
        String content = """
                {"name" : "Phone", "newPrice" : %s}""".formatted(price);

        mockMvc.perform(patch("/product/{productId}", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 200})
    void updateNamePrice_nameLengthIsOnBound(int length) throws Exception{
        String content = """
                {"name" : "%s", "newPrice" : 56.91}""".formatted("a".repeat(length));

        mockMvc.perform(patch("/product/{productId}", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isOk())
                .andExpect(content().string("Product '1001' updated successfully."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"9999999999.99", "0.01"})
    void updateNamePrice_priceLengthIsOnBound(String price) throws Exception{
        String content = """
                {"name" : "Product-1", "newPrice" : %s}""".formatted(price);

        mockMvc.perform(patch("/product/{productId}", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isOk())
                .andExpect(content().string("Product '1001' updated successfully."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"999", "-5", "\"abc\""})
    void updateNamePrice_invalidProductId(String productId) throws Exception{
        String content = """
                {"name" : "Product-1", "newPrice" : 56.91}""";

        mockMvc.perform(patch("/product/{productId}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void updateNamePrice_throws_ProductNotFoundException() throws Exception{
        String content = """
                {"name" : "Phone", "newPrice" : 56.91}""";

        doThrow(new ProductNotFoundException())
                .when(productService).updateNamePrice(anyInt(), any(UpdateProductNamePriceDto.class));

        mockMvc.perform(patch("/product/{productId}", 9999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product not found!"));
    }


    @Test
    void updateNamePrice_throws_ProductExistsException() throws Exception{
        String content = """
                {"name" : "Phone", "newPrice" : 56.91}""";

        doThrow(new ProductExistsException("example message"))
                .when(productService).updateNamePrice(anyInt(), any(UpdateProductNamePriceDto.class));

        mockMvc.perform(patch("/product/{productId}", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isConflict())
                .andExpect(content().string("example message"));

    }

    @Test
    void updateNamePrice_inCorrectJsonFormat() throws Exception{
        String content = """
                {"name" : "Phone", "newPrice" : 56.91""";

        mockMvc.perform(patch("/product/{productId}", 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    //---------------------
    private static Stream<Arguments> productUpdateNamePriceArgs(){
        BigDecimal price = new BigDecimal("51.92");
        return Stream.of(
                Arguments.of("   Product-1   ", price),
                Arguments.of("   Product-1   ", null),
                Arguments.of(null, price)
        );
    }
}
