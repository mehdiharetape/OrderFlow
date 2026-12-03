package com.example.order_flow.mockgateway.integration;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import com.example.order_flow.dto.refund.RefundGatewayResultDto;
import com.example.order_flow.dto.refund.RefundGatewayStatus;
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

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class MockRefundIntegrationTest {
    @Autowired
    private BankAccountRepository accountRepository;
    @Autowired
    private RefundGatewayRepository refundGatewayRepository;
    @Autowired
    private PaymentGatewayService paymentGatewayService;
    @Autowired
    private PaymentGatewayRepository paymentGatewayRepository;

    //-------
    //@Test
    public void successfulRefund(){
        String paymentReference =
                "PAYMENT-SUCCESS-fd429dbc-668b-430a-94d2-09898f662a18";

        MockPaymentTransaction paymentTransaction =
                paymentGatewayRepository.findByReference(paymentReference)
                .orElseThrow();

        MockBankAccount mockBankAccount =
                accountRepository.findByAccountId(paymentTransaction.getAccountId())
                        .orElseThrow();

        BigDecimal beforeRefundBalance = mockBankAccount.getBalance();

        //act
        RefundGatewayResultDto result =
                paymentGatewayService.refund(paymentReference);

        //asserts
        mockBankAccount = accountRepository.findByAccountId(paymentTransaction.getAccountId())
                        .orElseThrow();
        MockRefundTransaction refundTransaction =
                refundGatewayRepository.findByRefundReference(result.getTransactionReference())
                        .orElseThrow();
        paymentTransaction = paymentGatewayRepository.findByReference(paymentReference)
                        .orElseThrow();

        assertEquals(0, mockBankAccount.getBalance()
                .compareTo(beforeRefundBalance.add(paymentTransaction.getAmount())));

        assertEquals(TransactionStatus.SUCCESS,
                paymentTransaction.getTransactionStatus());

        assertEquals(refundTransaction.getPaymentTransactionReference(),
                paymentTransaction.getTransactionReference());
        assertEquals(refundTransaction.getAccountId(),
                mockBankAccount.getAccountId());
        assertEquals(0, paymentTransaction.getAmount().compareTo(
                refundTransaction.getAmount()));
        assertEquals(TransactionStatus.SUCCESS, refundTransaction.getTransactionStatus());
        assertEquals(TransactionType.REFUND, refundTransaction.getTransactionType());
        assertNotNull(refundTransaction.getCreatedAt());
        assertEquals(result.getTransactionReference(),
                refundTransaction.getRefundTransactionReference());

        assertEquals(RefundGatewayStatus.SUCCESS, result.getRefundGatewayStatus());
        assertEquals(result.getCardNumber(), mockBankAccount.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertEquals(0, result.getAmount().compareTo(refundTransaction.getAmount()));
    }

    //-------
    //@Test
    public void refundAlreadyExistsForPayment(){
        String paymentReference =
                "PAYMENT-SUCCESS-fd429dbc-668b-430a-94d2-09898f662a18";

        MockPaymentTransaction paymentTransaction =
                paymentGatewayRepository.findByReference(paymentReference)
                        .orElseThrow();

        MockBankAccount mockBankAccount =
                accountRepository.findByAccountId(paymentTransaction.getAccountId())
                        .orElseThrow();

        BigDecimal beforeRefundBalance = mockBankAccount.getBalance();

        //act
        RefundGatewayResultDto result =
                paymentGatewayService.refund(paymentReference);

        //asserts
        mockBankAccount = accountRepository.findByAccountId(paymentTransaction.getAccountId())
                .orElseThrow();
        MockRefundTransaction refundTransaction =
                refundGatewayRepository.findByRefundReference(result.getTransactionReference())
                        .orElseThrow();
        paymentTransaction = paymentGatewayRepository.findByReference(paymentReference)
                .orElseThrow();

        assertEquals(0, mockBankAccount.getBalance()
                .compareTo(beforeRefundBalance));

        assertEquals(TransactionStatus.SUCCESS,
                paymentTransaction.getTransactionStatus());

        assertEquals(refundTransaction.getPaymentTransactionReference(),
                paymentTransaction.getTransactionReference());
        assertEquals(refundTransaction.getAccountId(),
                mockBankAccount.getAccountId());
        assertEquals(0, paymentTransaction.getAmount().compareTo(
                refundTransaction.getAmount()));
        assertEquals(TransactionStatus.FAILED, refundTransaction.getTransactionStatus());
        assertEquals(TransactionType.REFUND, refundTransaction.getTransactionType());
        assertNotNull(refundTransaction.getCreatedAt());
        assertEquals(result.getTransactionReference(),
                refundTransaction.getRefundTransactionReference());

        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
        assertEquals(result.getCardNumber(), mockBankAccount.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertEquals(0, result.getAmount().compareTo(refundTransaction.getAmount()));
    }

    //-------
    @Test
    public void refundForFailedPayment(){
        String paymentReference =
                "PAYMENT-FAILED-322b303e-862e-48b7-a34d-8e15f5865c28";

        MockPaymentTransaction paymentTransaction =
                paymentGatewayRepository.findByReference(paymentReference)
                        .orElseThrow();

        MockBankAccount mockBankAccount =
                accountRepository.findByAccountId(paymentTransaction.getAccountId())
                        .orElseThrow();

        BigDecimal beforeRefundBalance = mockBankAccount.getBalance();

        //act
        RefundGatewayResultDto result =
                paymentGatewayService.refund(paymentReference);

        //asserts
        mockBankAccount = accountRepository.findByAccountId(paymentTransaction.getAccountId())
                .orElseThrow();
        MockRefundTransaction refundTransaction =
                refundGatewayRepository.findByRefundReference(result.getTransactionReference())
                        .orElseThrow();
        paymentTransaction = paymentGatewayRepository.findByReference(paymentReference)
                .orElseThrow();

        assertEquals(0, mockBankAccount.getBalance()
                .compareTo(beforeRefundBalance));

        assertEquals(TransactionStatus.FAILED,
                paymentTransaction.getTransactionStatus());

        assertEquals(refundTransaction.getPaymentTransactionReference(),
                paymentTransaction.getTransactionReference());
        assertEquals(refundTransaction.getAccountId(),
                mockBankAccount.getAccountId());
        assertEquals(0, paymentTransaction.getAmount().compareTo(
                refundTransaction.getAmount()));
        assertEquals(TransactionStatus.FAILED, refundTransaction.getTransactionStatus());
        assertEquals(TransactionType.REFUND, refundTransaction.getTransactionType());
        assertNotNull(refundTransaction.getCreatedAt());
        assertEquals(result.getTransactionReference(),
                refundTransaction.getRefundTransactionReference());

        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
        assertEquals(result.getCardNumber(), mockBankAccount.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertEquals(0, result.getAmount().compareTo(refundTransaction.getAmount()));
    }
}
