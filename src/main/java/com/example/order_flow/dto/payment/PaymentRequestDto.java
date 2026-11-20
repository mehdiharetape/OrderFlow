package com.example.order_flow.dto.payment;

public class PaymentRequestDto {
    private Integer orderId;
    private String cardNumber;

    public Integer getOrderId() {
        return orderId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    //

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }
}
