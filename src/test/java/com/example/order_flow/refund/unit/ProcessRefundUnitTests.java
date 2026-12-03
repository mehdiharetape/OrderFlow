package com.example.order_flow.refund.unit;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import com.example.order_flow.dto.refund.RefundGatewayResultDto;
import com.example.order_flow.entity.Refund;
import com.example.order_flow.entity.enums.RefundStatus;
import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.entity.gateway.MockRefundTransaction;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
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

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProcessRefundUnitTests {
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
                paymentGatewayRepository,refundGatewayRepository
                ,properties, clock);

        refundPayService = spy(new RefundPayService(refundRepository,paymentRepository,
                paymentGateway, clock));
    }

    @Test
    public void processRefundHappyFlow(){
        properties.setRefundEnabled(true);
        Integer refundId = 8600;
        String transactionalReference = "PAYMENT-SUCCESS-4050";

        Refund refund = new Refund(refundId);
        refund.setStatus(RefundStatus.PENDING);
        refund.setPaymentId(6001);
        refund.setAttemptCount(0);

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
        given(paymentGatewayRepository.findByReference(transactionalReference))
                .willReturn(Optional.of(paymentTransaction));
        given(bankAccountRepository.findByAccountId(1001))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.increaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(refundGatewayRepository.saveRefundTransaction(any(MockRefundTransaction.class)))
                .thenReturn(1);
        doNothing().when(refundPayService)
                .refundPaymentResult(anyInt() ,any(RefundGatewayResultDto.class));

        //act
        refundPayService.processRefund(refundId, transactionalReference);

        verify(refundRepository).findById(refundId);
    }


    // refund status != PENDING
    @Test
    public void refundStatusIsNotPendingTest(){
        properties.setRefundEnabled(true);
        Integer refundId = 8600;
        String transactionalReference = "PAYMENT-SUCCESS-123";

        Refund refund = new Refund(refundId);
        refund.setStatus(RefundStatus.SUCCESS); //or FAILED
        refund.setPaymentId(6001);
        refund.setAttemptCount(0);

        given(refundRepository.findById(refundId))
                .willReturn(Optional.of(refund));

        //act
        assertThrows(RefundException.class,
                () -> refundPayService.processRefund(refundId, transactionalReference));

        verify(refundRepository).findById(refundId);
    }

    //refund not found
    @Test
    public void refundNotFoundTest(){
        properties.setRefundEnabled(true);
        Integer refundId = 8600;
        String transactionalReference = "PAYMENT-SUCCESS-123";

        given(refundRepository.findById(refundId))
                .willReturn(Optional.empty());

        //act
        assertThrows(RuntimeException.class,
                () -> refundPayService.processRefund(refundId, transactionalReference));

        verify(refundRepository).findById(refundId);
    }

    //null or blank transactional reference
    @Test
    public void nullTransactionalReference(){
        properties.setRefundEnabled(true);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> refundPayService.processRefund(8001, null));

        verify(refundRepository, never()).findById(anyInt());
    }

    @Test
    public void blankTransactionalReference(){
        properties.setRefundEnabled(true);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> refundPayService.processRefund(8001, "  "));

        verify(refundRepository, never()).findById(anyInt());
    }

    //null or invalid refund id
    @Test
    public void nullRefundId(){
        properties.setRefundEnabled(true);
        String transactionalReference = "PAYMENT-SUCCESS-123";

        assertThrows(IllegalOrNullArgumentException.class,
                () -> refundPayService.processRefund(null, transactionalReference));

        verify(refundRepository, never()).findById(anyInt());
    }

    @Test
    public void invalidRefundId(){
        properties.setRefundEnabled(true);
        String transactionalReference = "PAYMENT-SUCCESS-123";

        assertThrows(IllegalOrNullArgumentException.class,
                () -> refundPayService.processRefund(7999, transactionalReference));

        verify(refundRepository, never()).findById(anyInt());
    }
}
