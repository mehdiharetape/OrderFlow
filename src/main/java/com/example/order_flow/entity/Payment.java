package com.example.order_flow.entity;

import com.example.order_flow.entity.enums.PaymentStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("payment")
@Getter
@Setter
@NoArgsConstructor
public class Payment {

    @Id
    private Integer paymentId;
    private Integer orderId;
    private PaymentStatus status;
    private LocalDateTime createdAt;
    private BigDecimal amount;
    private LocalDateTime paidAt;
    private String transactionReference;

    public Payment(Integer paymentId){
        this.paymentId = paymentId;
    }

}
