package com.example.order_flow.controller;

import com.example.order_flow.dto.movement.InventoryMovementResponseDto;
import com.example.order_flow.service.InventoryMovementService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
public class InventoryMovementController {
    private final InventoryMovementService movementService;

    @Autowired
    public InventoryMovementController(InventoryMovementService movementService){
        this.movementService = movementService;
    }

    @GetMapping("/movement")
    public ResponseEntity<PagedModel<InventoryMovementResponseDto>> getAllMovements(
            @PageableDefault(size = 20) Pageable pageable){
        var result = movementService.getAllMovements(pageable);
        return ResponseEntity.status(HttpStatus.OK)
                .body(result);
    }

    @GetMapping("/movement/{productId}")
    public ResponseEntity<PagedModel<InventoryMovementResponseDto>> getMovementsByProductId(
            @PathVariable @NotNull
            @Min(value = 1000, message = "Invalid Product Id.") Integer productId,
            @PageableDefault(size = 20) Pageable pageable)
    {
        var result = movementService.getMovementListByProductId(productId, pageable);
        return ResponseEntity.status(HttpStatus.OK)
                .body(result);
    }
}
