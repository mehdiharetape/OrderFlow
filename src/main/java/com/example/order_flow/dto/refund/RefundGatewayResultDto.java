package com.example.order_flow.dto.refund;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RefundGatewayResultDto {
    private String transactionReference;
    private RefundGatewayStatus refundGatewayStatus;
    private String cardNumber;
    private LocalDateTime createdAt;
    private BigDecimal amount;

    public String getTransactionReference() {
        return transactionReference;
    }

    public RefundGatewayStatus getRefundGatewayStatus() {
        return refundGatewayStatus;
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

    public void setPaymentStatus(RefundGatewayStatus refundGatewayStatus) {
        this.refundGatewayStatus = refundGatewayStatus;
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
