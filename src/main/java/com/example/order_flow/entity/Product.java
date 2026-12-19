package com.example.order_flow.entity;

import com.example.order_flow.entity.enums.ProductStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.data.relational.core.sql.In;

import java.math.BigDecimal;

@Table("product")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    private Integer productId;
    private String name;
    private ProductStatus status;
    private BigDecimal currentPrice;

    public Product(Integer productId){
        this.productId = productId;
    }

}
