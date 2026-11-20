package com.example.order_flow.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mock-gateway")
public class MockGatewayProperties {
    private boolean paymentEnabled;
    private boolean refundEnabled;

    //getters
    public boolean isPaymentEnabled() {
        return paymentEnabled;
    }

    public boolean isRefundEnabled() {
        return refundEnabled;
    }

    //setters

    public void setPaymentEnabled(boolean paymentEnabled) {
        this.paymentEnabled = paymentEnabled;
    }

    public void setRefundEnabled(boolean refundEnabled) {
        this.refundEnabled = refundEnabled;
    }
}
