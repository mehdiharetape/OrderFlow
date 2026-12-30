package com.example.order_flow.repository.orderflow;

import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.enums.OrderStatus;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OrderRepository
        extends CrudRepository<Order, Integer>
{
    Iterable<Order> findAllByStatus(OrderStatus status);

    @Query("SELECT order_id FROM `order` WHERE status = 'PENDING_PAYMENT' " +
            " AND expire_at <= CURRENT_TIMESTAMP;")
    List<Integer> findAllExpiredOrder();

    @Modifying
    @Query("UPDATE `order` SET status = 'CANCELED' WHERE order_id = :orderId AND" +
            " status = 'PENDING_PAYMENT';")
    int cancelOrder(Integer orderId);

    @Modifying
    @Query("UPDATE `order` SET status = 'EXPIRED' WHERE order_id = :orderId AND" +
            " status = 'PENDING_PAYMENT';")
    int expireOrder(Integer orderId);

    boolean existsByOrderIdAndStatus(Integer orderId, OrderStatus status);
}
