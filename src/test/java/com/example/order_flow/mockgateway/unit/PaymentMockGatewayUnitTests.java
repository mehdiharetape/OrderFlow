package com.example.order_flow.mockgateway.unit;

import com.example.order_flow.dto.payment.PaymentGatewayResultDto;
import com.example.order_flow.dto.payment.PaymentGatewayStatus;
import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.exceptions.PayGatewayExceptions;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentMockGatewayUnitTests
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
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        //act
        PaymentGatewayResultDto result =
                paymentGatewayService.payment(cardNumber, amount);

        //assert
        assertTrue(result.getTransactionReference().contains("PAYMENT-SUCCESS-"));
        assertEquals(PaymentGatewayStatus.SUCCESS, result.getPaymentStatus());
        assertEquals(cardNumber, result.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertEquals(amount, result.getAmount());

        verify(bankAccountRepository).findByCardNumber(cardNumber);
        verify(bankAccountRepository).decreaseBalance(anyInt(), any(BigDecimal.class));
        verify(paymentGatewayRepository).savePaymentTransaction(any(MockPaymentTransaction.class));
    }

    @Test
    public void paymentGateWaySuccessfulButFailedDecreaseInDatabase(){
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
                .thenReturn(0);

        //act
        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.payment(cardNumber, amount));

        assertEquals("(Payment)Decrease from balance failed!",
                ex.getMessage());


        verify(bankAccountRepository).findByCardNumber(cardNumber);
        verify(bankAccountRepository).decreaseBalance(anyInt(), any(BigDecimal.class));
        verify(paymentGatewayRepository, never()).savePaymentTransaction(any(MockPaymentTransaction.class));
    }

    @Test
    public void paymentGateWaySuccessfulButFailedToSaveInDB(){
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
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(0);

        //act
        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.payment(cardNumber, amount));

        assertEquals("Can't save payment transaction for successful payment",
                ex.getMessage());

        verify(bankAccountRepository).findByCardNumber(cardNumber);
        verify(bankAccountRepository).decreaseBalance(anyInt(), any(BigDecimal.class));
        verify(paymentGatewayRepository).savePaymentTransaction(any(MockPaymentTransaction.class));
    }

    @Test
    public void notFoundAccount(){
        gatewayProperties.setPaymentEnabled(true);
        String cardNumber = "726-901-115";
        BigDecimal amount = BigDecimal.valueOf(200);

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.empty());

        //act
        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.payment(cardNumber, amount));

        assertEquals("Account not found for this card number!",
                ex.getMessage());

        verify(bankAccountRepository).findByCardNumber(cardNumber);
        verify(bankAccountRepository, never()).decreaseBalance(anyInt(), any(BigDecimal.class));
        verify(paymentGatewayRepository, never()).savePaymentTransaction(any(MockPaymentTransaction.class));
    }

    @Test
    public void disableAccount(){
        gatewayProperties.setPaymentEnabled(true);
        String cardNumber = "726-901-115";
        BigDecimal amount = BigDecimal.valueOf(200);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(false);
        account.setBalance(BigDecimal.valueOf(250));
        account.setCardNumber(cardNumber);

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        //act
        PaymentGatewayResultDto result =
                paymentGatewayService.payment(cardNumber, amount);

        //assert
        assertTrue(result.getTransactionReference().contains("PAYMENT-FAILED-"));
        assertEquals(PaymentGatewayStatus.FAILED, result.getPaymentStatus());
        assertEquals(cardNumber, result.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertEquals(amount, result.getAmount());

        verify(bankAccountRepository).findByCardNumber(cardNumber);
        verify(bankAccountRepository, never()).decreaseBalance(anyInt(), any(BigDecimal.class));
        verify(paymentGatewayRepository).savePaymentTransaction(any(MockPaymentTransaction.class));
    }

    @Test
    public void disableAccountButFailedToSaveTransaction(){
        gatewayProperties.setPaymentEnabled(true);
        String cardNumber = "726-901-115";
        BigDecimal amount = BigDecimal.valueOf(200);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(false);
        account.setBalance(BigDecimal.valueOf(250));
        account.setCardNumber(cardNumber);

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(0);

        //act
        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.payment(cardNumber, amount));

        //assert
        assertEquals("Can't save payment transaction", ex.getMessage());

        verify(bankAccountRepository).findByCardNumber(cardNumber);
        verify(bankAccountRepository, never()).decreaseBalance(anyInt(), any(BigDecimal.class));
        verify(paymentGatewayRepository).savePaymentTransaction(any(MockPaymentTransaction.class));
    }

    @Test
    public void accountBalanceNotEnoughToPay(){
        gatewayProperties.setPaymentEnabled(true);
        String cardNumber = "726-901-115";
        BigDecimal amount = BigDecimal.valueOf(300);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));
        account.setCardNumber(cardNumber);

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        //act
        PaymentGatewayResultDto result =
                paymentGatewayService.payment(cardNumber, amount);

        //assert
        assertTrue(result.getTransactionReference().contains("PAYMENT-FAILED-"));
        assertEquals(PaymentGatewayStatus.FAILED, result.getPaymentStatus());
        assertEquals(cardNumber, result.getCardNumber());
        assertNotNull(result.getCreatedAt());
        assertEquals(amount, result.getAmount());

        verify(bankAccountRepository).findByCardNumber(cardNumber);
        verify(bankAccountRepository, never()).decreaseBalance(anyInt(), any(BigDecimal.class));
        verify(paymentGatewayRepository).savePaymentTransaction(any(MockPaymentTransaction.class));
    }

    @Test
    public void accountBalanceNotEnoughToPayButFailSaveTransaction(){
        gatewayProperties.setPaymentEnabled(true);
        String cardNumber = "726-901-115";
        BigDecimal amount = BigDecimal.valueOf(300);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1003);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));
        account.setCardNumber(cardNumber);

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(0);

        //act
        PayGatewayExceptions ex = assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.payment(cardNumber, amount));

        //assert
        assertEquals("Can't save payment transaction for not enough balance",
                ex.getMessage());

        verify(bankAccountRepository).findByCardNumber(cardNumber);
        verify(bankAccountRepository, never()).decreaseBalance(anyInt(), any(BigDecimal.class));
        verify(paymentGatewayRepository).savePaymentTransaction(any(MockPaymentTransaction.class));
    }

    @Test
    public void disablePaymentGateway(){
        gatewayProperties.setPaymentEnabled(false);

        String cardNumber = "726-901-115";
        BigDecimal amount = BigDecimal.valueOf(120);

        assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.payment(cardNumber, amount));
    }

    @Test
    public void nullAmount(){
        gatewayProperties.setPaymentEnabled(true);

        String cardNumber = "726-901-115";

        assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.payment(cardNumber, null));
    }

    @Test
    public void zeroAmount(){
        gatewayProperties.setPaymentEnabled(true);

        String cardNumber = "726-901-115";
        BigDecimal amount = BigDecimal.ZERO;

        assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.payment(cardNumber, amount));
    }

    @Test
    public void negativeAmount(){
        gatewayProperties.setPaymentEnabled(true);

        String cardNumber = "726-901-115";
        BigDecimal amount = BigDecimal.valueOf(-1);

        assertThrows(PayGatewayExceptions.class,
                () -> paymentGatewayService.payment(cardNumber, amount));
    }
}
