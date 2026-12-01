package com.example.order_flow.service.interfaces;

import com.example.order_flow.dto.payment.PaymentGatewayResultDto;
import com.example.order_flow.dto.refund.RefundGatewayResultDto;

import java.math.BigDecimal;

public interface GatewayService {
    PaymentGatewayResultDto payment(String cardNumber, BigDecimal amount);
    RefundGatewayResultDto refund(String paymentTransactionReference);
}
