package com.example.order_flow.mockgateway;

import com.example.order_flow.dto.payment.PaymentGatewayResultDto;
import com.example.order_flow.dto.payment.PaymentGatewayStatus;
import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.exceptions.PayGatewayExceptions;
import com.example.order_flow.properties.MockGatewayProperties;
import com.example.order_flow.repository.gateway.BankAccountRepository;
import com.example.order_flow.repository.gateway.PaymentRepository;
import com.example.order_flow.repository.gateway.RefundRepository;
import com.example.order_flow.service.gateway.PaymentGatewayService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PaymentMockGatewayUnitTests
{
    @Mock
    private RefundRepository refundRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private BankAccountRepository bankAccountRepository;

    private final MockGatewayProperties gatewayProperties
            = new MockGatewayProperties();

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-11-22T12:30:00Z"),
            ZoneOffset.UTC
    );

    private final PaymentGatewayService paymentGateway
            = new PaymentGatewayService(bankAccountRepository
            ,paymentRepository,refundRepository ,gatewayProperties, clock);

    //happy flow
    @Test
    public void paymentGateWaySuccessful(){
        gatewayProperties.setPaymentEnabled(true);
        String cardNumber = "726-901-115";
        BigDecimal amount = BigDecimal.valueOf(200);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));
        account.setCardNumber(cardNumber);

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        //act
        PaymentGatewayResultDto result =
                paymentGateway.payment(cardNumber, amount);

        //assert
        assertTrue(result.getTransactionReference().contains("PAYMENT-SUCCESS-"));
        assertEquals(PaymentGatewayStatus.SUCCESS, result.getPaymentStatus());
        assertEquals(cardNumber, result.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertEquals(amount, result.getAmount());

        verify(bankAccountRepository).findByCardNumber(cardNumber);
        verify(bankAccountRepository).decreaseBalance(anyInt(), any(BigDecimal.class));
        verify(paymentRepository).savePaymentTransaction(any(MockPaymentTransaction.class));
    }

//    @Test
//    public void nullOrNotFoundAccount(){
//        gatewayConfiguration.setPaymentEnabled(true);
//
//        String cardNumber = "726-115"; //account not exists in repository
//        BigDecimal amount = BigDecimal.valueOf(120);
//
//        PaymentGatewayResultDto result =
//                mockPaymentGateway.payment(cardNumber, amount);
//
//        var transaction = mockPaymentGateway.getPaymentTransactions()
//                .get(result.getTransactionReference());
//        //asserts result
//        assertNull(result.getCardNumber());
//        assertEquals(amount, result.getAmount());
//        assertEquals(PaymentGatewayStatus.FAILED, result.getPaymentStatus());
//        assertNotNull(result.getCreatedAt());
//        assertTrue(result.getTransactionReference().contains("PAYMENT-FAILED-"));
//
//        //assert transaction
//        assertNull(transaction.getAccountId());
//        assertNull(transaction.getCostumerId());
//        assertEquals(amount, transaction.getAmount());
//        assertTrue(transaction.getTransactionReference().contains("PAYMENT-FAILED-"));
//        assertNotNull(transaction.getCreatedAt());
//        assertEquals(TransactionType.PAYMENT, transaction.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transaction.getTransactionStatus());
//    }
//
//    @Test
//    public void disableAccount(){
//        gatewayConfiguration.setPaymentEnabled(true);
//
//        String cardNumber = "906-903-785"; //account is disable
//        BigDecimal amount = BigDecimal.valueOf(120);
//
//        BigDecimal previousBalance = mockPaymentGateway.getAccounts()
//                .get(cardNumber).getBalance();
//
//        PaymentGatewayResultDto result =
//                mockPaymentGateway.payment(cardNumber, amount);
//
//        var account = mockPaymentGateway.getAccounts().get(cardNumber);
//
//        var transaction = mockPaymentGateway.getPaymentTransactions()
//                .get(result.getTransactionReference());
//        //asserts result
//        assertEquals(cardNumber, result.getCardNumber());
//        assertEquals(previousBalance, account.getBalance());
//        assertEquals(amount, result.getAmount());
//        assertEquals(PaymentGatewayStatus.FAILED, result.getPaymentStatus());
//        assertNotNull(result.getCreatedAt());
//        assertTrue(result.getTransactionReference().contains("PAYMENT-FAILED-"));
//
//        //assert transaction
//        assertEquals(account.getAccountId(), transaction.getAccountId());
//        assertEquals(account.getCostumerId() ,transaction.getCostumerId());
//        assertEquals(amount, transaction.getAmount());
//        assertTrue(transaction.getTransactionReference().contains("PAYMENT-FAILED-"));
//        assertNotNull(transaction.getCreatedAt());
//        assertEquals(TransactionType.PAYMENT, transaction.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transaction.getTransactionStatus());
//    }
//
//    @Test
//    public void accountBalanceNotEnoughToPay(){
//        gatewayConfiguration.setPaymentEnabled(true);
//
//        String cardNumber = "816-920-215"; //account balance is 260
//        BigDecimal amount = BigDecimal.valueOf(261);
//
//        BigDecimal previousBalance = mockPaymentGateway.getAccounts()
//                .get(cardNumber).getBalance();
//
//        PaymentGatewayResultDto result =
//                mockPaymentGateway.payment(cardNumber, amount);
//
//        var account = mockPaymentGateway.getAccounts().get(cardNumber);
//
//        var transaction = mockPaymentGateway.getPaymentTransactions()
//                .get(result.getTransactionReference());
//        //asserts result
//        assertEquals(cardNumber, result.getCardNumber());
//        assertEquals(previousBalance, account.getBalance());
//        assertEquals(amount, result.getAmount());
//        assertEquals(PaymentGatewayStatus.FAILED, result.getPaymentStatus());
//        assertNotNull(result.getCreatedAt());
//        assertTrue(result.getTransactionReference().contains("PAYMENT-FAILED-"));
//
//        //assert transaction
//        assertEquals(account.getAccountId(), transaction.getAccountId());
//        assertEquals(account.getCostumerId() ,transaction.getCostumerId());
//        assertEquals(amount, transaction.getAmount());
//        assertTrue(transaction.getTransactionReference().contains("PAYMENT-FAILED-"));
//        assertNotNull(transaction.getCreatedAt());
//        assertEquals(TransactionType.PAYMENT, transaction.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transaction.getTransactionStatus());
//    }
//
//    @Test
//    public void disablePaymentGateway(){
//        gatewayConfiguration.setPaymentEnabled(false);
//
//        String cardNumber = "726-901-115";
//        BigDecimal amount = BigDecimal.valueOf(120);
//
//        assertThrows(PayGatewayExceptions.class,
//                () -> mockPaymentGateway.payment(cardNumber, amount));
//    }
//
//    @Test
//    public void nullAmount(){
//        gatewayConfiguration.setPaymentEnabled(true);
//
//        String cardNumber = "726-901-115";
//
//        assertThrows(PayGatewayExceptions.class,
//                () -> mockPaymentGateway.payment(cardNumber, null));
//    }
//
//    @Test
//    public void zeroAmount(){
//        gatewayConfiguration.setPaymentEnabled(true);
//
//        String cardNumber = "726-901-115";
//        BigDecimal amount = BigDecimal.ZERO;
//
//        assertThrows(PayGatewayExceptions.class,
//                () -> mockPaymentGateway.payment(cardNumber, amount));
//    }
//
//    @Test
//    public void negativeAmount(){
//        gatewayConfiguration.setPaymentEnabled(true);
//
//        String cardNumber = "726-901-115";
//        BigDecimal amount = BigDecimal.valueOf(-1);
//
//        assertThrows(PayGatewayExceptions.class,
//                () -> mockPaymentGateway.payment(cardNumber, amount));
//    }
}
