package com.example.order_flow.repository.orderflow;

import com.example.order_flow.entity.Inventory;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.Optional;

public interface InventoryRepository
        extends CrudRepository<Inventory, Integer>,
        PagingAndSortingRepository<Inventory, Integer>
{

    boolean existsByProductId(Integer productId);

    Optional<Inventory> findByProductId(Integer productId);

    @Modifying
    @Query("UPDATE inventory SET total_quantity = total_quantity + :amount " +
            "WHERE inventory_id = :inventoryId " +
            "AND total_quantity + :amount >= reserved_quantity")
    int changeTotalQuantity(Integer inventoryId, Integer amount);

    @Modifying
    @Query("UPDATE inventory SET reserved_quantity = reserved_quantity + :reserveAmount " +
            "WHERE inventory_id = :inventoryId " +
            "AND total_quantity >= reserved_quantity + :reserveAmount")
    int reserveQuantity(Integer inventoryId, Integer reserveAmount);

    @Modifying
    @Query("UPDATE inventory SET reserved_quantity = reserved_quantity - :cancelReserveAmount " +
            "WHERE inventory_id = :inventoryId " +
            "AND reserved_quantity >= :cancelReserveAmount ")
    int cancelReserveQuantity(Integer inventoryId, Integer cancelReserveAmount);
}
