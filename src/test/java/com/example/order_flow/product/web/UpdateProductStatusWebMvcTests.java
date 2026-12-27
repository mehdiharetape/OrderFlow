package com.example.order_flow.product.web;

import com.example.order_flow.controller.ProductController;
import com.example.order_flow.dto.product.UpdateProductStatusDto;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.ProductHasNoInventoryException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
public class UpdateProductStatusWebMvcTests {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ProductService productService;

    @ParameterizedTest
    @ValueSource(strings = {"ACTIVE", "INACTIVE"})
    void successfulStatusUpdate(String status) throws Exception{
        String content = """
                {"status" : "%s"}""".formatted(status);



        mockMvc.perform(patch("/product/{productId}/status", 1001)
                .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isOk())
                .andExpect(content().string("Product status updated successfully."));

        ArgumentCaptor<UpdateProductStatusDto> captor =
                ArgumentCaptor.forClass(UpdateProductStatusDto.class);
        verify(productService).updateProductStatus(eq(1001), captor.capture());

        assertEquals(ProductStatus.valueOf(status), captor.getValue().getStatus());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-5", "999", "abc"})
    void updateStatus_invalidProductId(String productId) throws Exception{

        String content = """
                {"status" : "ACTIVE"}""";

        mockMvc.perform(patch("/product/{productId}/status", productId)
                .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", """
            {"status" : null}"""})
    void updateStatus_nullOrRemovedStatus(String content) throws Exception{

        mockMvc.perform(patch("/product/{productId}/status", 1001)
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"FOO\"", "\"\"", "\"active\"", "0", "1", "true"})
    void updateStatus_invalidStatus(String status) throws Exception{

        String content = """
                {"status" : %s}""".formatted(status);

        mockMvc.perform(patch("/product/{productId}/status", 1001)
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void updateStatus_ProductNotFoundException() throws Exception{

        String content = """
                {"status" : "ACTIVE"}""";

        doThrow(new ProductNotFoundException()).when(productService)
                .updateProductStatus(anyInt(), any(UpdateProductStatusDto.class));

        mockMvc.perform(patch("/product/{productId}/status", 199999)
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product not found!"));
    }

    @Test
    void updateStatus_ProductHasNoInventoryException() throws Exception{

        String content = """
                {"status" : "ACTIVE"}""";

        doThrow(new ProductHasNoInventoryException()).when(productService)
                .updateProductStatus(anyInt(), any(UpdateProductStatusDto.class));

        mockMvc.perform(patch("/product/{productId}/status", 199999)
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isConflict())
                .andExpect(content()
                        .string("There is no inventory for this product."));
    }

    @Test
    void updateStatus_invalidJsonFormat() throws Exception{

        String content = """
                status" : "ACTIVE"}""";

        mockMvc.perform(patch("/product/{productId}/status", 1001)
                        .contentType(MediaType.APPLICATION_JSON).content(content))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }
}
