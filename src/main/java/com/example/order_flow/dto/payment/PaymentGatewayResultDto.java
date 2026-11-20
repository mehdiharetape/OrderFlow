package com.example.order_flow.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentGatewayResultDto {
    private String transactionReference;
    private PaymentGatewayStatus paymentStatus;
    private String cardNumber;
    private LocalDateTime createdAt;
    private BigDecimal amount;

    public String getTransactionReference() {
        return transactionReference;
    }

    public PaymentGatewayStatus getPaymentStatus() {
        return paymentStatus;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public LocalDateTime getCreatedAt(){
        return createdAt;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public void setPaymentStatus(PaymentGatewayStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public void setCreatedAt(LocalDateTime createdAt){
        this.createdAt = createdAt;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
