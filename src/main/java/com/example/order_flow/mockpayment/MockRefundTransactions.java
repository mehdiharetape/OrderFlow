package com.example.order_flow.mockpayment;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MockRefundTransactions {
    private String accountId;
    private String costumerId;
    private BigDecimal amount;
    private String paymentTransactionReference;
    private String refundTransactionReference;
    private LocalDateTime createdAt;
    private TransactionType transactionType;
    private TransactionStatus transactionStatus;

    public MockRefundTransactions(){}

    public MockRefundTransactions(String accountId, String costumerId,
                                   BigDecimal amount, String paymentTransactionReference,
                                   String refundTransactionReference,
                                   LocalDateTime createdAt, TransactionType transactionType,
                                   TransactionStatus transactionStatus)
    {
        this.accountId = accountId;
        this.costumerId = costumerId;
        this.amount = amount;
        this.paymentTransactionReference = paymentTransactionReference;
        this.refundTransactionReference = refundTransactionReference;
        this.createdAt = createdAt;
        this.transactionType = transactionType;
        this.transactionStatus = transactionStatus;
    }

    //getters
    public String getAccountId() {
        return accountId;
    }

    public String getCostumerId() {
        return costumerId;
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
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public void setCostumerId(String costumerId) {
        this.costumerId = costumerId;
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
