package com.example.order_flow.mockpayment;

import java.math.BigDecimal;

public class MockBankAccount {
    private String accountId;
    private String costumerId;
    private String cardNumber;
    private BigDecimal balance;
    private boolean enabled;

    public MockBankAccount(){}

    public MockBankAccount(String accountId, String costumerId,
                           String cardNumber, BigDecimal balance, boolean enabled)
    {
        this.accountId = accountId;
        this.costumerId = costumerId;
        this.cardNumber = cardNumber;
        this.balance = balance;
        this.enabled = enabled;
    }

    //getters
    public String getAccountId() {
        return accountId;
    }

    public String getCostumerId() {
        return costumerId;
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

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public void setCostumerId(String costumerId) {
        this.costumerId = costumerId;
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
