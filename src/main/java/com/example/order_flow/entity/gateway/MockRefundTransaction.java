package com.example.order_flow.entity.gateway;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MockRefundTransaction {
    private Integer accountId;
    private BigDecimal amount;
    private String paymentTransactionReference;
    private String refundTransactionReference;
    private LocalDateTime createdAt;
    private TransactionType transactionType;
    private TransactionStatus transactionStatus;

    public MockRefundTransaction(){}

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

    //getters
    public Integer getAccountId() {
        return accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPaymentTransactionReference() {
        return paymentTransactionReference;
    }
    public String getRefundTransactionReference() {
        return refundTransactionReference;
    }

    //setters
    public void setAccountId(Integer accountId) {
        this.accountId = accountId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setPaymentTransactionReference(String paymentTransactionReference) {
        this.paymentTransactionReference = paymentTransactionReference;
    }

    public void setRefundTransactionReference(String refundTransactionReference) {
        this.refundTransactionReference = refundTransactionReference;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public TransactionStatus getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(TransactionStatus transactionStatus) {
        this.transactionStatus = transactionStatus;
    }
}
