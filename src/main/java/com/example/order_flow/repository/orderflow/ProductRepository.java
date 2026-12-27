package com.example.order_flow.repository.orderflow;

import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.math.BigDecimal;

public interface ProductRepository extends
        CrudRepository<Product, Integer>,
        PagingAndSortingRepository<Product, Integer>
{

    Page<Product> findByStatus(ProductStatus status, Pageable pageable);

    @Modifying
    @Query("UPDATE product SET name = COALESCE(:name, name), " +
            "current_price = COALESCE(:price, current_price) " +
            "WHERE product_id = :productId")
    int updateProductNamePrice(Integer productId, String name, BigDecimal price);

    //mains
    @Modifying
    @Query("UPDATE product SET status = 'ACTIVE' WHERE product_id = :productId "+
            "AND EXISTS (SELECT 1 FROM inventory WHERE product_id = :productId)")
    int activate(Integer productId);

    @Modifying
    @Query("UPDATE product SET status = 'INACTIVE' WHERE product_id = :productId ")
    int deactivate(Integer productId);
}
