package com.example.order_flow.entity;

import com.example.order_flow.entity.enums.OrderStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("order")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    private Integer orderId;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private LocalDateTime expireAt;

    public Order(Integer orderId){
        this.orderId = orderId;
    }

}
