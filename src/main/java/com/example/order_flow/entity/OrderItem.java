package com.example.order_flow.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Table("order_item")
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {

    @Id
    private Integer orderItemId;
    private Integer orderId;
    private Integer productId;
    private Integer quantity;
    private BigDecimal unitPrice;

    public OrderItem(Integer orderItemId){
        this.orderItemId = orderItemId;
    }

}
