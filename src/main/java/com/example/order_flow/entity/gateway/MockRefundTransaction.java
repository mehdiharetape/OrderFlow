package com.example.order_flow.entity.gateway;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("mock_refund_transaction")
@Getter
@Setter
@NoArgsConstructor
public class MockRefundTransaction {

    private Integer accountId;
    private BigDecimal amount;
    private String paymentTransactionReference;
    @Id
    private String refundTransactionReference;
    private LocalDateTime createdAt;
    private TransactionType transactionType;
    private TransactionStatus transactionStatus;

    public MockRefundTransaction(Integer accountId,
                                 BigDecimal amount, String paymentTransactionReference,
                                 String refundTransactionReference,
                                 LocalDateTime createdAt, TransactionType transactionType,
                                 TransactionStatus transactionStatus)
    {
        this.accountId = accountId;
        this.amount = amount;
        this.paymentTransactionReference = paymentTransactionReference;
        this.refundTransactionReference = refundTransactionReference;
        this.createdAt = createdAt;
        this.transactionType = transactionType;
        this.transactionStatus = transactionStatus;
    }

}
