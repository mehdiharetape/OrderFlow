package com.example.order_flow.mockgateway.integration;

import com.example.order_flow.dto.payment.PaymentGatewayResultDto;
import com.example.order_flow.dto.payment.PaymentGatewayStatus;
import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.repository.gateway.BankAccountRepository;
import com.example.order_flow.repository.gateway.PaymentGatewayRepository;
import com.example.order_flow.service.gateway.PaymentGatewayService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class MockPaymentIntegrationTest {
    @Autowired
    private BankAccountRepository accountRepository;
    @Autowired
    private PaymentGatewayRepository paymentGatewayRepository;
    @Autowired
    private PaymentGatewayService paymentGatewayService;

    //successful
    @Test
    public void successfulPaymentTest(){
        String cardNumber = "6037541699871002";
        BigDecimal amount = BigDecimal.valueOf(125);

        MockBankAccount account = accountRepository
                .findByCardNumber(cardNumber).orElseThrow();

        BigDecimal beforePayBalance = account.getBalance();
        assertTrue(account.getBalance().compareTo(amount) >= 0);

        //act
        PaymentGatewayResultDto result = paymentGatewayService
                .payment(cardNumber, amount);

        account = accountRepository.findByCardNumber(cardNumber).orElseThrow();
        MockPaymentTransaction transaction =
                paymentGatewayRepository.findByReference(result.getTransactionReference())
                                .orElseThrow();

        assertEquals(transaction.getAccountId(), account.getAccountId());
        assertEquals(TransactionStatus.SUCCESS, transaction.getTransactionStatus());
        assertEquals(TransactionType.PAYMENT, transaction.getTransactionType());
        assertEquals(0, transaction.getAmount().compareTo(amount));

        assertEquals(0, account.getBalance()
                .compareTo(beforePayBalance.subtract(amount)));
        assertEquals(PaymentGatewayStatus.SUCCESS, result.getPaymentStatus());
        assertEquals(cardNumber, result.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertTrue(result.getTransactionReference().contains("PAYMENT-SUCCESS"));
    }

    //not enough balance
    //@Test
    public void notEnoughBalanceForPay(){
        String cardNumber = "6063961255440011";
        BigDecimal amount = BigDecimal.valueOf(500);

        MockBankAccount account = accountRepository
                .findByCardNumber(cardNumber).orElseThrow();

        BigDecimal beforePayBalance = account.getBalance();
        assertTrue(account.getBalance().compareTo(amount) <= 0);

        //act
        PaymentGatewayResultDto result = paymentGatewayService
                .payment(cardNumber, amount);

        account = accountRepository.findByCardNumber(cardNumber).orElseThrow();
        MockPaymentTransaction transaction =
                paymentGatewayRepository.findByReference(result.getTransactionReference())
                        .orElseThrow();

        assertEquals(transaction.getAccountId(), account.getAccountId());
        assertEquals(TransactionStatus.FAILED, transaction.getTransactionStatus());
        assertEquals(TransactionType.PAYMENT, transaction.getTransactionType());
        assertEquals(0, transaction.getAmount().compareTo(amount));

        assertEquals(0, account.getBalance()
                .compareTo(beforePayBalance));
        assertEquals(PaymentGatewayStatus.FAILED, result.getPaymentStatus());
        assertEquals(cardNumber, result.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertTrue(result.getTransactionReference().contains("PAYMENT-FAILED"));
    }

    //disabled account
    //@Test
    public void disableAccount(){
        String cardNumber = "5047012387547003";
        BigDecimal amount = BigDecimal.valueOf(60);

        MockBankAccount account = accountRepository
                .findByCardNumber(cardNumber).orElseThrow();

        BigDecimal beforePayBalance = account.getBalance();
        assertTrue(account.getBalance().compareTo(amount) >= 0);

        //act
        PaymentGatewayResultDto result = paymentGatewayService
                .payment(cardNumber, amount);

        account = accountRepository.findByCardNumber(cardNumber).orElseThrow();
        MockPaymentTransaction transaction =
                paymentGatewayRepository.findByReference(result.getTransactionReference())
                        .orElseThrow();

        assertEquals(transaction.getAccountId(), account.getAccountId());
        assertEquals(TransactionStatus.FAILED, transaction.getTransactionStatus());
        assertEquals(TransactionType.PAYMENT, transaction.getTransactionType());
        assertEquals(0, transaction.getAmount().compareTo(amount));

        assertEquals(0, account.getBalance()
                .compareTo(beforePayBalance));
        assertEquals(PaymentGatewayStatus.FAILED, result.getPaymentStatus());
        assertEquals(cardNumber, result.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertTrue(result.getTransactionReference().contains("PAYMENT-FAILED"));
    }
}
