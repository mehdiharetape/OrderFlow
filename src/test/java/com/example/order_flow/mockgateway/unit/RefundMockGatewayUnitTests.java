package com.example.order_flow.mockgateway.unit;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import com.example.order_flow.dto.refund.RefundGatewayResultDto;
import com.example.order_flow.dto.refund.RefundGatewayStatus;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.exceptions.PayGatewayExceptions;
import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockRefundTransaction;
import com.example.order_flow.properties.MockGatewayProperties;
import com.example.order_flow.repository.gateway.BankAccountRepository;
import com.example.order_flow.repository.gateway.PaymentGatewayRepository;
import com.example.order_flow.repository.gateway.RefundGatewayRepository;
import com.example.order_flow.service.gateway.PaymentGatewayService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefundMockGatewayUnitTests
{
    @Mock
    private RefundGatewayRepository refundGatewayRepository;
    @Mock
    private PaymentGatewayRepository paymentGatewayRepository;
    @Mock
    private BankAccountRepository bankAccountRepository;

    private PaymentGatewayService paymentGatewayService;

    private final MockGatewayProperties gatewayProperties
            = new MockGatewayProperties();

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-11-22T12:30:00Z"),
            ZoneOffset.UTC
    );

    @BeforeEach
    void setUp(){
        paymentGatewayService = new PaymentGatewayService(bankAccountRepository,
                paymentGatewayRepository, refundGatewayRepository, gatewayProperties, clock);
    }

    //happy flow
    @Test
    public void refundHappyFlow(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(100));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.increaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(1);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(false);

        RefundGatewayResultDto result = paymentGatewayService
                .refund(payReference);

        assertTrue(result.getTransactionReference().contains("REFUND-SUCCESS-"));
        assertEquals(RefundGatewayStatus.SUCCESS, result.getRefundGatewayStatus());
        assertNotNull(result.getCreatedAt());
        assertEquals(paymentTransaction.getAmount(), result.getAmount());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    @Test
    public void refundHappyFlowButFailedToSaveTransaction(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(100));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.increaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(0);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(false);

        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.refund(payReference));

        assertEquals("Can't save refund transaction",
                ex.getMessage());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    @Test
    public void refundHappyFlowButFailedToIncreaseBalance(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(100));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.increaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(0);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(false);

        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.refund(payReference));

        assertEquals("(Refund)Increase to balance failed!",
                ex.getMessage());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository, never()).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    //refund exists for payment
    @Test
    public void refundExistsForThisPaymentTransaction(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(100));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(1);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(true);

        RefundGatewayResultDto result = paymentGatewayService
                .refund(payReference);

        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
        assertNotNull(result.getCreatedAt());
        assertEquals(paymentTransaction.getAmount(), result.getAmount());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository,never()).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    @Test
    public void refundExistsForThisPaymentTransactionButFailedToSave(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(100));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(0);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(true);

        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.refund(payReference));

        assertEquals("Can't save refund transaction", ex.getMessage());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository,never()).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    //status != success | type != payment
    @Test
    public void paymentToRefundIsFailed(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.FAILED);
        paymentTransaction.setAmount(BigDecimal.valueOf(100));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(1);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(false);

        RefundGatewayResultDto result = paymentGatewayService
                .refund(payReference);

        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
        assertNotNull(result.getCreatedAt());
        assertEquals(paymentTransaction.getAmount(), result.getAmount());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository, never()).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    @Test
    public void transactionTypeToRefundIsRefund(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.REFUND);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(100));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(1);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(false);

        RefundGatewayResultDto result = paymentGatewayService
                .refund(payReference);

        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
        assertNotNull(result.getCreatedAt());
        assertEquals(paymentTransaction.getAmount(), result.getAmount());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository, never()).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    @Test
    public void transactionTypeToRefundIsRefundButFailedToSave(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.REFUND);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(100));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(0);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(false);

        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.refund(payReference));

        assertEquals("Can't save refund transaction!",
                ex.getMessage());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository, never()).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    //zero or negative amount
    @Test
    public void zeroRefundAmount(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.ZERO);
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(1);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(false);

        RefundGatewayResultDto result = paymentGatewayService
                .refund(payReference);

        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
        assertNotNull(result.getCreatedAt());
        assertEquals(paymentTransaction.getAmount(), result.getAmount());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository, never()).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    @Test
    public void negativeRefundAmount(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(-1));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(1);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(false);

        RefundGatewayResultDto result = paymentGatewayService
                .refund(payReference);

        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
        assertNotNull(result.getCreatedAt());
        assertEquals(paymentTransaction.getAmount(), result.getAmount());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository, never()).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    @Test
    public void negativeOrZeroRefundAmountButFailedToSave(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-2345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(-1));
        paymentTransaction.setAccountId(accountId);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.of(account));
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(0);
        when(refundGatewayRepository.exitSuccessfulRefund(anyString()))
                .thenReturn(false);

        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.refund(payReference));

        assertEquals("Can't save refund transaction.",
                ex.getMessage());


        verify(paymentGatewayRepository).findByReference(payReference);
        verify(bankAccountRepository).findByAccountId(accountId);
        verify(bankAccountRepository, never()).increaseBalance(anyInt(), any(BigDecimal.class));
        verify(refundGatewayRepository).saveRefundTransaction(any(MockRefundTransaction.class));
        verify(refundGatewayRepository).exitSuccessfulRefund(anyString());
    }

    //disable gateway
    @Test
    public void disableRefundGateway(){
        gatewayProperties.setRefundEnabled(false);

        assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService
                        .refund("PAYMENT-SUCCESS-123"));
    }

    //null or blank reference
    @Test
    public void nullPaymentTransactionReference(){
        gatewayProperties.setRefundEnabled(true);
        assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.refund(null));
    }

    @Test
    public void blankPaymentTransactionReference(){
        gatewayProperties.setRefundEnabled(true);
        assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.refund("  "));
    }

    //transaction not found
    @Test
    public void paymentTransactionNotFound(){
        gatewayProperties.setRefundEnabled(true);
        String payReference = "PAYMENT-SUCCESS-1234";

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.empty());

        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.refund(payReference));

        assertEquals("No Transaction for this reference",
                ex.getMessage());
    }

    //account not found
    @Test
    public void accountNotFound(){
        gatewayProperties.setRefundEnabled(true);

        String payReference = "PAYMENT-SUCCESS-345";
        Integer accountId = 1003;

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(-1));
        paymentTransaction.setAccountId(accountId);

        given(paymentGatewayRepository.findByReference(payReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(accountId))
                .willReturn(Optional.empty());

        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.refund(payReference));

        assertEquals("No account for this account id",
                ex.getMessage());
    }
}
