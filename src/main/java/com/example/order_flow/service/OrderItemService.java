package com.example.order_flow.service;

import com.example.order_flow.dto.order.OrderItemCreateDto;
import com.example.order_flow.dto.order.OrderItemRequestDto;
import com.example.order_flow.dto.order.OrderItemResponseDto;
import com.example.order_flow.entity.OrderItem;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.exceptions.EmptyItemsListForOrderException;
import com.example.order_flow.exceptions.OrderNotFoundException;
import com.example.order_flow.exceptions.OrderNotOpenException;
import com.example.order_flow.mapper.OrderItemMapper;
import com.example.order_flow.repository.orderflow.OrderItemRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.validation.OrderItemValidation;
import com.example.order_flow.validation.OrderValidation;
import com.example.order_flow.validation.ProductValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderItemService {
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductService productService;

    @Autowired
    public OrderItemService(OrderItemRepository orderItemRepository,
                            OrderRepository orderRepository,
                            ProductService productService)
    {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

    //create order item
    @Transactional
    public List<Integer> createOrderItems(Integer orderId ,List<OrderItemRequestDto> requestsDto)
    {
        OrderItemValidation.createOrderItemValidation(orderId, requestsDto);

        if(!orderRepository.existsByOrderIdAndStatus(orderId, OrderStatus.PENDING_PAYMENT)){
            if (!orderRepository.existsById(orderId))
                throw new OrderNotFoundException(orderId);
            throw new OrderNotOpenException(orderId);
        }

        List<Integer> itemIds = new ArrayList<>();
        for (OrderItemRequestDto request : requestsDto)
        {
            int productId = request.getProductId();
            BigDecimal unitPrice = productService.getUnitPriceForOrder(productId);

            OrderItemCreateDto createDto = new OrderItemCreateDto();
            createDto.setOrderId(orderId);
            createDto.setProductId(productId);
            createDto.setQuantity(request.getQuantity());
            createDto.setUnitPrice(unitPrice);

            Integer id = orderItemRepository
                    .save(OrderItemMapper.createInitialOrderItem(createDto))
                    .getOrderItemId();
            itemIds.add(id);
        }

        return itemIds;
    }

    //calculate price of orderItems in order
    public BigDecimal sumOfPriceOfOrderItemsInOrder(Integer orderId) {

        OrderValidation.orderIdValidation(orderId);

        List<BigDecimal> prices = orderItemRepository.findItemsPriceByOrderId(orderId);
        if (prices.isEmpty()) {
            if (!orderRepository.existsById(orderId))
                throw new OrderNotFoundException(orderId);
            throw new EmptyItemsListForOrderException(orderId);
        }

        return prices.stream().reduce(BigDecimal.ZERO ,BigDecimal::add);
    }

    //get order items by order id
    public List<OrderItemResponseDto> getAllOrderItemsByOrderId(Integer orderId){
        OrderValidation.orderIdValidation(orderId);

        List<OrderItemResponseDto> result = orderItemRepository.findAllByOrderId(orderId).stream()
                .map(OrderItemMapper::orderITemToResponse).toList();

        if(result.isEmpty()) {
            if (!orderRepository.existsById(orderId))
                throw new OrderNotFoundException(orderId);
        }

        return result;
    }
}
