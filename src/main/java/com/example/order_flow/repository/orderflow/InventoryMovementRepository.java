package com.example.order_flow.repository.orderflow;

import com.example.order_flow.entity.InventoryMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;


public interface InventoryMovementRepository
        extends CrudRepository<InventoryMovement, Integer>,
        PagingAndSortingRepository<InventoryMovement, Integer>
{
    Page<InventoryMovement> findByProductId(Integer productId, Pageable pageable);

    @Query("SELECT * FROM inventory_movement WHERE order_id = :orderId " +
            "ORDER BY created_at DESC, inventory_movement_id DESC")
    Iterable<InventoryMovement> findMovementsByOrderId(Integer orderId);


    @Query("SELECT * FROM inventory_movement WHERE product_id = :productId ")
    Iterable<InventoryMovement> findMovementsByProductId(Integer productId);

    Integer countByProductId(Integer productId);
}
