package com.example.order_flow.repository.orderflow;

import com.example.order_flow.entity.OrderItem;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.math.BigDecimal;
import java.util.List;

public interface OrderItemRepository
        extends CrudRepository<OrderItem, Integer>
{
    @Query("SELECT * FROM order_item WHERE order_id = :orderId " +
            "ORDER BY order_item_id ASC ")
    List<OrderItem> findAllByOrderId(Integer orderId);

    @Query("SELECT unit_price * quantity  FROM order_item WHERE order_id = :orderId")
    List<BigDecimal> findItemsPriceByOrderId(Integer orderId);
}
