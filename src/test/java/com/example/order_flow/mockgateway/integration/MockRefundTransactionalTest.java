package com.example.order_flow.mockgateway.integration;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.entity.gateway.MockRefundTransaction;
import com.example.order_flow.repository.gateway.BankAccountRepository;
import com.example.order_flow.repository.gateway.PaymentGatewayRepository;
import com.example.order_flow.repository.gateway.RefundGatewayRepository;
import com.example.order_flow.service.gateway.PaymentGatewayService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest
public class MockRefundTransactionalTest {
    @Autowired
    private BankAccountRepository accountRepository;
    @MockitoSpyBean
    private RefundGatewayRepository refundGatewayRepository;
    @Autowired
    private PaymentGatewayService paymentGatewayService;
    @Autowired
    private PaymentGatewayRepository paymentGatewayRepository;

    @Test
    public void balanceIncrementShouldRollBackWhenFailToSaveRefund(){
        String payReference =
                "PAYMENT-SUCCESS-df48f93f-8911-44fd-aaf9-e3bc2a86125a";

        doThrow(new RuntimeException("Simulated Exception!"))
                .when(refundGatewayRepository)
                .saveRefundTransaction(any(MockRefundTransaction.class));

        MockPaymentTransaction paymentTransaction =
                paymentGatewayRepository.findByReference(payReference).orElseThrow();

        MockBankAccount account = accountRepository
                .findByAccountId(paymentTransaction.getAccountId()).orElseThrow();
        BigDecimal beforeRefundBalance = account.getBalance();

        //act
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentGatewayService.refund(payReference));

        account = accountRepository
                .findByAccountId(paymentTransaction.getAccountId()).orElseThrow();
        paymentTransaction =
                paymentGatewayRepository.findByReference(payReference).orElseThrow();

        assertEquals("Simulated Exception!", ex.getMessage());
        assertEquals(0, account.getBalance().compareTo(beforeRefundBalance));
        assertEquals(TransactionStatus.SUCCESS, paymentTransaction.getTransactionStatus());

    }
}
