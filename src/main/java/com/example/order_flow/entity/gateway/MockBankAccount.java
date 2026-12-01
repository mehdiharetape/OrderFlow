package com.example.order_flow.entity.gateway;

import java.math.BigDecimal;

public class MockBankAccount {
    private Integer accountId;
    private Integer customerId;
    private String cardNumber;
    private BigDecimal balance;
    private boolean enabled;

    public MockBankAccount(){}

    public MockBankAccount(Integer accountId, Integer customerId,
                           String cardNumber, BigDecimal balance, boolean enabled)
    {
        this.accountId = accountId;
        this.customerId = customerId;
        this.cardNumber = cardNumber;
        this.balance = balance;
        this.enabled = enabled;
    }

    //getters
    public Integer getAccountId() {
        return accountId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public boolean isEnabled() {
        return enabled;
    }

    //setters

    public void setAccountId(Integer accountId) {
        this.accountId = accountId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
