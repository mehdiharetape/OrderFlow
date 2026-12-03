package com.example.order_flow.refund.unit;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import com.example.order_flow.dto.refund.RefundGatewayResultDto;
import com.example.order_flow.entity.Payment;
import com.example.order_flow.entity.Refund;
import com.example.order_flow.entity.enums.PaymentStatus;
import com.example.order_flow.entity.enums.RefundStatus;
import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.entity.gateway.MockRefundTransaction;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.PaymentNotFoundException;
import com.example.order_flow.exceptions.RefundException;
import com.example.order_flow.properties.MockGatewayProperties;
import com.example.order_flow.repository.gateway.BankAccountRepository;
import com.example.order_flow.repository.gateway.PaymentGatewayRepository;
import com.example.order_flow.repository.gateway.RefundGatewayRepository;
import com.example.order_flow.repository.orderflow.PaymentRepository;
import com.example.order_flow.repository.orderflow.RefundRepository;
import com.example.order_flow.service.RefundPayService;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RetryRefundUnitTests {
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private RefundRepository refundRepository;
    @Mock
    private BankAccountRepository bankAccountRepository;
    @Mock
    private PaymentGatewayRepository paymentGatewayRepository;
    @Mock
    private RefundGatewayRepository refundGatewayRepository;

    private RefundPayService refundPayService;
    private PaymentGatewayService paymentGateway;
    private MockGatewayProperties properties;
    private Clock clock = Clock.fixed(
            Instant.parse("2026-11-09T16:00:00Z"),
            ZoneOffset.UTC
    );

    @BeforeEach
    void setUp(){
        properties = new MockGatewayProperties();
        paymentGateway = new PaymentGatewayService(bankAccountRepository,
                paymentGatewayRepository, refundGatewayRepository
                ,properties, clock);

        refundPayService = spy(new RefundPayService(refundRepository,paymentRepository,
                paymentGateway, clock));
    }

    @Test
    public void retryRefundHappyFlow(){
        properties.setRefundEnabled(true);

        Integer refundId = 8001;
        Integer paymentId = 7001;

        Refund refund = new Refund(refundId);
        refund.setPaymentId(paymentId);
        refund.setStatus(RefundStatus.FAILED);
        refund.setAttemptCount(1);

        Payment payment = new Payment(paymentId);
        payment.setOrderId(3001);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionReference("PAYMENT-SUCCESS-4050");

        MockPaymentTransaction paymentTransaction = new MockPaymentTransaction();
        paymentTransaction.setTransactionType(TransactionType.PAYMENT);
        paymentTransaction.setTransactionStatus(TransactionStatus.SUCCESS);
        paymentTransaction.setAmount(BigDecimal.valueOf(100));
        paymentTransaction.setAccountId(1001);

        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));
        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        when(refundRepository.updateFailedRefundToPending(anyInt()))
                .thenReturn(1);
        given(paymentGatewayRepository.findByReference("PAYMENT-SUCCESS-4050"))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(1001))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.increaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(1);
        doNothing().when(refundPayService)
                .refundPaymentResult(anyInt(), any(RefundGatewayResultDto.class));

        refundPayService.retryRefund(refundId);

        verify(refundRepository).findById(anyInt());
        verify(paymentRepository).findById(anyInt());
        verify(refundRepository).updateFailedRefundToPending(anyInt());
    }

    //result != 1
    @Test
    public void retryRefundIsSuccessfulButNotChangedInDatabase(){
        properties.setRefundEnabled(true);

        Integer refundId = 8001;
        Integer paymentId = 7001;

        Refund refund = new Refund(refundId);
        refund.setPaymentId(paymentId);
        refund.setStatus(RefundStatus.FAILED);
        refund.setAttemptCount(1);

        Payment payment = new Payment(paymentId);
        payment.setOrderId(3001);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionReference("PAYMENT-SUCCESS-4050");

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));
        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        when(refundRepository.updateFailedRefundToPending(anyInt()))
                .thenReturn(0);

        RefundException ex = assertThrows(RefundException.class,
                () -> refundPayService.retryRefund(refundId));

        assertEquals("Refund could not be prepared for retry!",
                ex.getMessage());

        verify(refundRepository).findById(anyInt());
        verify(paymentRepository).findById(anyInt());
        verify(refundRepository).updateFailedRefundToPending(anyInt());
    }

    //payment status != success
    @Test
    public void paymentStatusIsNotSuccess(){
        Integer refundId = 8001;
        Integer paymentId = 7001;

        Refund refund = new Refund(refundId);
        refund.setPaymentId(paymentId);
        refund.setStatus(RefundStatus.FAILED);
        refund.setRefundReference("REFUND-FAILED-123");

        Payment payment = new Payment(paymentId);
        payment.setOrderId(3001);
        payment.setStatus(PaymentStatus.FAIL); //or PENDING
        payment.setTransactionReference("PAYMENT-SUCCESS-4050");

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));
        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));

        RefundException ex = assertThrows(RefundException.class,
                () -> refundPayService.retryRefund(refundId));

        assertEquals("Only successful payments can be refund!",
                ex.getMessage());

        verify(refundRepository).findById(anyInt());
        verify(paymentRepository).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }

    //null or blank payment transactional reference
    @Test
    public void nullPaymentTransactionReference(){
        Integer refundId = 8001;
        Integer paymentId = 7001;

        Refund refund = new Refund(refundId);
        refund.setPaymentId(paymentId);
        refund.setStatus(RefundStatus.SUCCESS); //or PENDING
        refund.setRefundReference("REFUND-SUCCESS-123");

        Payment payment = new Payment(paymentId);
        payment.setOrderId(3001);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionReference(null);

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));
        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));

        RefundException ex = assertThrows(RefundException.class,
                () -> refundPayService.retryRefund(refundId));

        assertEquals("Payment transactional reference can't be empty",
                ex.getMessage());

        verify(refundRepository).findById(anyInt());
        verify(paymentRepository).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }

    @Test
    public void blankPaymentTransactionReference(){
        Integer refundId = 8001;
        Integer paymentId = 7001;

        Refund refund = new Refund(refundId);
        refund.setPaymentId(paymentId);
        refund.setStatus(RefundStatus.SUCCESS); //or PENDING
        refund.setRefundReference("REFUND-SUCCESS-123");

        Payment payment = new Payment(paymentId);
        payment.setOrderId(3001);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionReference(" ");

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));
        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));

        RefundException ex = assertThrows(RefundException.class,
                () -> refundPayService.retryRefund(refundId));

        assertEquals("Payment transactional reference can't be empty",
                ex.getMessage());

        verify(refundRepository).findById(anyInt());
        verify(paymentRepository).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }

    //refund status != FAILED
    @Test
    public void refundStatusIsNotFailed(){
        Integer refundId = 8001;
        Integer paymentId = 7001;

        Refund refund = new Refund(refundId);
        refund.setPaymentId(paymentId);
        refund.setStatus(RefundStatus.SUCCESS); //or PENDING
        refund.setRefundReference("REFUND-SUCCESS-123");

        Payment payment = new Payment(paymentId);
        payment.setOrderId(3001);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionReference("PAYMENT-SUCCESS-4050");

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));
        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));

        RefundException ex = assertThrows(RefundException.class,
                () -> refundPayService.retryRefund(refundId));

        assertEquals("Only failed refunds can be retried!",
                ex.getMessage());

        verify(refundRepository).findById(anyInt());
        verify(paymentRepository).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }

    //refund attempts >= 3
    @Test
    public void refundAttemptsIsThree(){
        Integer refundId = 8001;
        Integer paymentId = 7001;

        Refund refund = new Refund(refundId);
        refund.setPaymentId(paymentId);
        refund.setStatus(RefundStatus.FAILED);
        refund.setRefundReference("REFUND-FAILED-123");
        refund.setAttemptCount(3);

        Payment payment = new Payment(paymentId);
        payment.setOrderId(3001);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionReference("PAYMENT-SUCCESS-4050");

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));
        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));

        RefundException ex = assertThrows(RefundException.class,
                () -> refundPayService.retryRefund(refundId));

        assertEquals("Attempting to refund is beyond capacity!",
                ex.getMessage());

        verify(refundRepository).findById(anyInt());
        verify(paymentRepository).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }

    @Test
    public void refundAttemptsIsMoreThanThree(){
        Integer refundId = 8001;
        Integer paymentId = 7001;

        Refund refund = new Refund(refundId);
        refund.setPaymentId(paymentId);
        refund.setStatus(RefundStatus.FAILED);
        refund.setRefundReference("REFUND-FAILED-123");
        refund.setAttemptCount(4);

        Payment payment = new Payment(paymentId);
        payment.setOrderId(3001);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionReference("PAYMENT-SUCCESS-4050");

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));
        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));

        RefundException ex = assertThrows(RefundException.class,
                () -> refundPayService.retryRefund(refundId));

        assertEquals("Attempting to refund is beyond capacity!",
                ex.getMessage());

        verify(refundRepository).findById(anyInt());
        verify(paymentRepository).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }

    //refund not found
    @Test
    public void refundNotFound(){
        Integer refundId = 80000;

        given(refundRepository.findById(refundId))
                .willReturn(Optional.empty());

        assertThrows(RefundException.class,
                () -> refundPayService.retryRefund(refundId));


        verify(refundRepository).findById(anyInt());
        verify(paymentRepository, never()).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }

    //payment not found\
    @Test
    public void paymentNotFound(){
        Integer refundId = 8001;
        Integer paymentId = 70000;

        Refund refund = new Refund(refundId);
        refund.setPaymentId(paymentId);
        refund.setStatus(RefundStatus.FAILED);
        refund.setRefundReference("REFUND-FAILED-123");

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));
        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.empty());

        assertThrows(PaymentNotFoundException.class,
                () -> refundPayService.retryRefund(refundId));


        verify(refundRepository).findById(anyInt());
        verify(paymentRepository).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }

    //null or invalid refund id
    @Test
    public void nullRefundId(){
        assertThrows(IllegalOrNullArgumentException.class,
                () -> refundPayService.retryRefund(null));

        verify(refundRepository, never()).findById(anyInt());
        verify(paymentRepository, never()).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }

    @Test
    public void invalidRefundId(){
        assertThrows(IllegalOrNullArgumentException.class,
                () -> refundPayService.retryRefund(7999));

        verify(refundRepository, never()).findById(anyInt());
        verify(paymentRepository, never()).findById(anyInt());
        verify(refundRepository, never()).updateFailedRefundToPending(anyInt());
    }
}
