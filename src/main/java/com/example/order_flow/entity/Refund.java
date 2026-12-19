package com.example.order_flow.entity;

import com.example.order_flow.entity.enums.RefundStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("refund")
@Getter
@Setter
@NoArgsConstructor
public class Refund {

    @Id
    private Integer refundId;
    private Integer paymentId;
    private BigDecimal amount;
    private RefundStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime refundAt;
    private Integer attemptCount;
    private String refundReference;

    public Refund(Integer refundId){
        this.refundId = refundId;
    }

}
