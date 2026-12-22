package com.example.order_flow.controller;

import com.example.order_flow.dto.inventory.ChangeTotalQuantityDto;
import com.example.order_flow.dto.inventory.CreateInventoryDto;
import com.example.order_flow.dto.inventory.InventoryDetailResponseDto;
import com.example.order_flow.service.InventoryService;
import com.example.order_flow.utils.records.InventoryResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
public class InventoryController {
    private final InventoryService inventoryService;

    @Autowired
    public InventoryController(InventoryService inventoryService){
        this.inventoryService = inventoryService;
    }

    @PostMapping("/inventory")
    public ResponseEntity<String> createInventory(
            @Valid @RequestBody CreateInventoryDto createDto)
    {
        InventoryResult result = inventoryService.createInventory(createDto);

        String message = (result.inventoryMovement() == null)
                ? "inventory created with id '"+ result.inventory()
                + "' and with no inventory movement!"
                : "inventory with id '" + result.inventory() +"' and " +
                "inventory movement with id '" + result.inventoryMovement() + "' created!";

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(message);
    }

    @GetMapping("/inventory/{inventoryId}")
    public ResponseEntity<InventoryDetailResponseDto> getInventoryById(
            @PathVariable
            @Min(value = 2000, message = "Invalid Inventory Id.")
            Integer inventoryId)
    {
        var result = inventoryService.getInventoryById(inventoryId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(result);
    }

    @GetMapping("/inventory")
    public ResponseEntity<PagedModel<InventoryDetailResponseDto>> getAllInventories(
            @PageableDefault(size = 20) Pageable pageable){
        var result = inventoryService.getAllInventories(pageable);
        return ResponseEntity.status(HttpStatus.OK)
                .body(result);
    }

    @GetMapping("/inventory/{productId}/product")
    public ResponseEntity<InventoryDetailResponseDto> getInventoryByProductId(
            @PathVariable
            @Min(value = 1000, message = "Invalid Product Id.")
            Integer productId)
    {
        var result = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(result);
    }

    @PatchMapping("/inventory/product")
    public ResponseEntity<String> changeTotalQuantity(
            @RequestBody @Valid ChangeTotalQuantityDto dto)
    {
        var result = inventoryService.changeTotalQuantity(dto);
        return ResponseEntity.status(HttpStatus.OK).
                body("Inventory with product id '" + dto.getProductId() + "' changed by amount '"
                + dto.getAmount() + "' and movement '" +
                        result.inventoryMovement() + "' created.");
    }
}
