package com.example.order_flow.service;

import com.example.order_flow.dto.inventory.ChangeTotalQuantityDto;
import com.example.order_flow.dto.inventory.CreateInventoryDto;
import com.example.order_flow.dto.inventory.InventoryDetailResponseDto;
import com.example.order_flow.dto.inventory.ReservationChangeDto;
import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.entity.Inventory;
import com.example.order_flow.exceptions.*;
import com.example.order_flow.mapper.InventoryMapper;
import com.example.order_flow.repository.orderflow.InventoryRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.utils.records.InventoryResult;
import com.example.order_flow.validation.OrderValidation;
import com.example.order_flow.validation.ProductValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final InventoryMovementService movementService;
    private final Clock clock;

    private static final Sort NEWEST_FIRST =
            Sort.by(Sort.Direction.DESC, "inventoryId");

    @Autowired
    public InventoryService(InventoryRepository inventoryRepository,
                            ProductRepository productRepository,
                            InventoryMovementService movementService,
                            Clock clock)
    {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.movementService = movementService;
        this.clock = clock;
    }

    //create inventory
    @Transactional
    public InventoryResult createInventory(CreateInventoryDto inventoryDto)
    {

        int productId = inventoryDto.getProductId();
        int totalQuantity = inventoryDto.getTotalQuantity();

        if(!productRepository.existsById(productId))
            throw new ProductNotFoundException();

        if(inventoryRepository.existsByProductId(productId))
            throw new InventoryProductExistException();

        Inventory inventory = InventoryMapper.createDtoToInventory(inventoryDto);

        Integer inventoryId = inventoryRepository.save(inventory).getInventoryId();

        Integer movementId = null;
        if(totalQuantity != 0){
            LocalDateTime createdAt = LocalDateTime.now(clock);
            movementId = movementService.createInventoryMovement(
                    CreateMovementDto.initialStock(productId, totalQuantity, createdAt));
        }

        return new InventoryResult(inventoryId, movementId);
    }

    //get inventory by id
    public InventoryDetailResponseDto getInventoryById(Integer inventoryId)
    {

        Inventory inventory = inventoryRepository.findById(inventoryId)
                        .orElseThrow(InventoryNotFoundException::new);

        return InventoryMapper.inventoryToResponse(inventory);
    }

    //get inventory by product id
    public InventoryDetailResponseDto getInventoryByProductId(Integer productId){

        if(!productRepository.existsById(productId))
            throw new ProductNotFoundException();

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(InventoryNotFoundForProductException::new);

        return InventoryMapper.inventoryToResponse(inventory);
    }

    //get all inventories
    public PagedModel<InventoryDetailResponseDto> getAllInventories(Pageable pageable){

        Pageable fixed = PageRequest.of(pageable.getPageNumber(),
                pageable.getPageSize(), NEWEST_FIRST);

        return new PagedModel<>(inventoryRepository.findAll(fixed)
                .map(InventoryMapper::inventoryToResponse));

    }

    //change total quantity
    @Transactional
    public InventoryResult changeTotalQuantity(ChangeTotalQuantityDto changeDto) {

        int changeAmount = changeDto.getAmount();

        Inventory inventory = inventoryRepository.findByProductId(changeDto.getProductId())
                .orElseThrow(InventoryNotFoundForProductException::new);

        int changeResult = inventoryRepository
                .changeTotalQuantity(inventory.getInventoryId(), changeAmount);
        if (changeResult == 0)
            throw new InvalidQuantityChangeException();

        LocalDateTime createdAt = LocalDateTime.now(clock);
        Integer movementId = movementService.createInventoryMovement(
                CreateMovementDto.changeTotalQuantity(changeDto.getProductId(), changeAmount, createdAt));

        return new InventoryResult(inventory.getInventoryId(), movementId);
    }

    //reservation
    @Transactional
    public InventoryResult reservation(Integer productId,
                                       ReservationChangeDto reserveDto)
    {
        if (reserveDto == null)
            throw new IllegalOrNullArgumentException();

        ProductValidation.productIdValidation(productId);
        OrderValidation.orderIdValidation(reserveDto.getOrderId());

        Integer reserveAmount = reserveDto.getReserveAmount();
        if(reserveAmount == null || reserveAmount <= 0)
            throw new IllegalOrNullArgumentException();

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(InventoryNotFoundForProductException::new);

        int changeResult = inventoryRepository.reserveQuantity(
                inventory.getInventoryId(), reserveAmount);
        if(changeResult == 0)
            throw new InvalidReservationAmountException();

        LocalDateTime createdAt = LocalDateTime.now(clock);
        Integer movementId = movementService.createInventoryMovement(
                CreateMovementDto.reservation(reserveDto.getOrderId(), productId, reserveAmount,
                        createdAt));

        return new InventoryResult(inventory.getInventoryId(), movementId);
    }

    //cancel reservation
    @Transactional
    public InventoryResult cancelReservation(Integer productId,
                                             ReservationChangeDto reserveDto)
    {
        if (reserveDto == null)
            throw new IllegalOrNullArgumentException();

        ProductValidation.productIdValidation(productId);
        OrderValidation.orderIdValidation(reserveDto.getOrderId());

        Integer cancelAmount = reserveDto.getReserveAmount();
        if(cancelAmount == null || cancelAmount <= 0)
            throw new IllegalOrNullArgumentException();

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(InventoryNotFoundForProductException::new);

        int changeResult = inventoryRepository
                .cancelReserveQuantity(inventory.getInventoryId(), cancelAmount);
        if(changeResult == 0)
            throw new InvalidReservationAmountException();

        LocalDateTime createdAt = LocalDateTime.now(clock);
        Integer movementId = movementService.createInventoryMovement(
                CreateMovementDto.cancelReservation(reserveDto.getOrderId(), productId, cancelAmount,
                        createdAt));

        return new InventoryResult(inventory.getInventoryId(), movementId);
    }
}
