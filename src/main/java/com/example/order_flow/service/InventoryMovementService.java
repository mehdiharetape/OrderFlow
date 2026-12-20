package com.example.order_flow.service;

import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.dto.movement.InventoryMovementResponseDto;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.exceptions.DuplicateMovementException;
import com.example.order_flow.exceptions.OrderNotFoundException;
import com.example.order_flow.exceptions.ProductNotFoundException;
import com.example.order_flow.mapper.InventoryMovementMapper;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.validation.InventoryMovementValidation;
import com.example.order_flow.validation.OrderValidation;
import com.example.order_flow.validation.ProductValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.StreamSupport;

@Service
public class InventoryMovementService {
    private final InventoryMovementRepository movementRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private static final Sort NEWEST_FIRST =
            Sort.by(Sort.Direction.DESC, "createdAt", "inventoryMovementId");

    @Autowired
    public InventoryMovementService(InventoryMovementRepository movementRepository,
                                    OrderRepository orderRepository,
                                    ProductRepository productRepository,
                                    Clock clock)
    {
        this.movementRepository = movementRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    //create inventory movement
    public Integer createInventoryMovement(CreateMovementDto dto)
    {
        InventoryMovementValidation.createInventoryMovementValidation(dto);

        Integer orderId = dto.getOrderId();
        Integer productId = dto.getProductId();

        ProductValidation.productIdValidation(productId);

        if (!productRepository.existsById(productId))
            throw new ProductNotFoundException();
        if(orderId != null && !orderRepository.existsById(orderId))
            throw new OrderNotFoundException(orderId);

        try{
            return movementRepository.save(InventoryMovementMapper
                    .createInventoryMovement(dto)).getInventoryMovementId();
        }
        catch (DuplicateKeyException e){
            throw new DuplicateMovementException(orderId, dto.getProductId(),
                    dto.getReason(), e);
        }
    }

    //get all movement
    public PagedModel<InventoryMovementResponseDto> getAllMovements(Pageable pageable){

        Pageable fixed = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                NEWEST_FIRST);
        Page<InventoryMovement> page = movementRepository.findAll(fixed);
        return new PagedModel<>(page.map(InventoryMovementMapper::inventoryToResponse));
    }

    //get movements for a product id
    public PagedModel<InventoryMovementResponseDto> getMovementListByProductId(Integer productId,
                                                                         Pageable pageable)
    {
        Pageable fixed = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                NEWEST_FIRST);
        return new PagedModel<>(movementRepository.findByProductId(productId, fixed)
                .map(InventoryMovementMapper::inventoryToResponse));
    }

    //get movements for order id
    public List<InventoryMovementResponseDto> getMovementListByOrderId(
            Integer orderId)
    {
        OrderValidation.orderIdValidation(orderId);

        return StreamSupport.stream(movementRepository
                        .findMovementsByOrderId(orderId).spliterator(),false)
                .map(InventoryMovementMapper::inventoryToResponse).toList();
    }
}
