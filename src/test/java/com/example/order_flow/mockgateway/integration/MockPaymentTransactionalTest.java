package com.example.order_flow.mockgateway.integration;

import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.repository.gateway.BankAccountRepository;
import com.example.order_flow.repository.gateway.PaymentGatewayRepository;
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
public class MockPaymentTransactionalTest {
    @Autowired
    private BankAccountRepository accountRepository;
    @MockitoSpyBean
    private PaymentGatewayRepository paymentGatewayRepository;
    @Autowired
    private PaymentGatewayService paymentGatewayService;

    @Test
    public void balanceDecrementShouldRollBackWhenFailToSaveTransaction(){
        String cardNumber = "6219861934234278";
        BigDecimal amount = BigDecimal.valueOf(130);

        doThrow(new RuntimeException("Can't save transaction!"))
                .when(paymentGatewayRepository)
                .savePaymentTransaction(any(MockPaymentTransaction.class));

        MockBankAccount account = accountRepository
                .findByCardNumber(cardNumber).orElseThrow();
        BigDecimal beforePayBalance = account.getBalance();

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentGatewayService.payment(cardNumber, amount));

        account = accountRepository
                .findByCardNumber(cardNumber).orElseThrow();

        assertEquals("Can't save transaction!", ex.getMessage());
        assertEquals(0, beforePayBalance.compareTo(account.getBalance()));
    }
}
