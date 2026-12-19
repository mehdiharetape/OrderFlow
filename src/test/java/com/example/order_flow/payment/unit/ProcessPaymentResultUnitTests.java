package com.example.order_flow.payment.unit;

import com.example.order_flow.dto.payment.PaymentGatewayResultDto;
import com.example.order_flow.dto.payment.PaymentGatewayStatus;
import com.example.order_flow.dto.payment.ProcessPaymentResultDto;
import com.example.order_flow.dto.refund.CreateRefundDto;
import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.Payment;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.PaymentStatus;
import com.example.order_flow.entity.enums.RefundStatus;
import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.OrderNotFoundException;
import com.example.order_flow.exceptions.PayOrderFailException;
import com.example.order_flow.exceptions.PaymentNotFoundException;
import com.example.order_flow.properties.MockGatewayProperties;
import com.example.order_flow.repository.gateway.BankAccountRepository;
import com.example.order_flow.repository.gateway.PaymentGatewayRepository;
import com.example.order_flow.repository.gateway.RefundGatewayRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.PaymentRepository;
import com.example.order_flow.service.OnlinePaymentService;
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
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProcessPaymentResultUnitTests {
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private RefundPayService refundPayService;
    @Mock
    private BankAccountRepository bankAccountRepository;
    @Mock
    private PaymentGatewayRepository paymentGatewayRepository;
    @Mock
    private RefundGatewayRepository refundGatewayRepository;

    private OnlinePaymentService paymentService;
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
                paymentGatewayRepository, refundGatewayRepository,
                properties, clock);
        paymentService = new OnlinePaymentService(paymentRepository,
                orderRepository,refundPayService,paymentGateway,clock);
    }


    @Test
    public void processPaymentResultHappyFlow(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 6001;
        Integer orderId = 3002;
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        //payment
        Payment payment = new Payment(paymentId);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(BigDecimal.valueOf(90));
        payment.setOrderId(orderId);
        //order
        Order order = new Order(orderId);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setTotalAmount(BigDecimal.valueOf(90));

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        given(orderRepository.findById(orderId))
                .willReturn(Optional.of(order));

        when(paymentRepository.updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString())).thenReturn(1);
//        when(orderRepository.changeOrderStatus(anyInt(), any(OrderStatus.class)))
//                .thenReturn(1);

        //act
        ProcessPaymentResultDto result =
                paymentService.processPaymentResult(paymentId, paymentGatewayResult);

        //assertion
        assertEquals(paymentId, result.getPaymentId());
        assertEquals(orderId, result.getOrderId());
        assertNull(result.getRefundId());
        assertEquals(PaymentStatus.SUCCESS, result.getPaymentStatus());
        assertEquals(RefundStatus.NOT_REQUIRED, result.getRefundStatus());
        assertTrue(result.getTransactionReference().contains("PAYMENT-SUCCESS-"));
        assertNotNull(result.getCreatedAt());
        assertEquals(BigDecimal.valueOf(90), result.getAmount());

        verify(paymentRepository).findById(paymentId);
        verify(orderRepository).findById(orderId);
        verify(paymentRepository).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        //verify(orderRepository).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //happy flow but database can't update
    @Test
    public void updatePendingPaymentFailed(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 6001;
        Integer orderId = 3002;
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        //payment
        Payment payment = new Payment(paymentId);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(BigDecimal.valueOf(90));
        payment.setOrderId(orderId);
        //order
        Order order = new Order(orderId);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setTotalAmount(BigDecimal.valueOf(90));

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        given(orderRepository.findById(orderId))
                .willReturn(Optional.of(order));

        when(paymentRepository.updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString())).thenReturn(0); //failed
//        when(orderRepository.changeOrderStatus(anyInt(), any(OrderStatus.class)))
//                .thenReturn(1);

        //act
        PayOrderFailException ex = assertThrows(PayOrderFailException.class,
                () -> paymentService.processPaymentResult(paymentId, paymentGatewayResult));

        assertEquals("Payment could not be updated", ex.getMessage());

        verify(paymentRepository).findById(paymentId);
        verify(orderRepository).findById(orderId);
        verify(paymentRepository).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        //verify(orderRepository).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //happy flow but change order status failed
    @Test
    public void changeOrderStatusFailed(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 6001;
        Integer orderId = 3002;
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        //payment
        Payment payment = new Payment(paymentId);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(BigDecimal.valueOf(90));
        payment.setOrderId(orderId);
        //order
        Order order = new Order(orderId);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setTotalAmount(BigDecimal.valueOf(90));

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        given(orderRepository.findById(orderId))
                .willReturn(Optional.of(order));

        when(paymentRepository.updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString())).thenReturn(1);
//        when(orderRepository.changeOrderStatus(anyInt(), any(OrderStatus.class)))
//                .thenReturn(0); //failed

        //act
        PayOrderFailException ex = assertThrows(PayOrderFailException.class,
                () -> paymentService.processPaymentResult(paymentId, paymentGatewayResult));

        assertEquals("Order could not be updated", ex.getMessage());

        verify(paymentRepository).findById(paymentId);
        verify(orderRepository).findById(orderId);
        verify(paymentRepository).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        //verify(orderRepository).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //payment status != pending
    @Test
    public void paymentStatusNotPending(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 66666;
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        //payment
        Payment payment = new Payment(paymentId);
        payment.setStatus(PaymentStatus.SUCCESS); //or FAILED
        payment.setAmount(BigDecimal.valueOf(90));
        payment.setOrderId(3001);

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));

        //act
        assertThrows(PayOrderFailException.class,
                () -> paymentService.processPaymentResult(paymentId, paymentGatewayResult));

        //assertion
        verify(paymentRepository).findById(paymentId);
        verify(orderRepository, never()).findById(anyInt());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        verify(paymentRepository, never()).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //failed payment
    @Test
    public void paymentGatewayStatusIsFailed(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 6001;
        Integer orderId = 3002;

        PaymentGatewayResultDto paymentGatewayResult = new PaymentGatewayResultDto();
        paymentGatewayResult.setPaymentStatus(PaymentGatewayStatus.FAILED);
        paymentGatewayResult.setCreatedAt(LocalDateTime.now(clock));
        paymentGatewayResult.setAmount(BigDecimal.valueOf(90));
        paymentGatewayResult.setCardNumber("816-920-215");
        paymentGatewayResult.setTransactionReference("PAYMENT-FAILED-" + UUID.randomUUID());

        //payment
        Payment payment = new Payment();
        payment.setPaymentId(paymentId);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(BigDecimal.valueOf(90));
        payment.setOrderId(orderId);
        //order
        Order order = new Order(orderId);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setTotalAmount(BigDecimal.valueOf(90));

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        given(orderRepository.findById(orderId))
                .willReturn(Optional.of(order));

        when(paymentRepository.updatePendingFailPayment(anyInt(), anyString())).thenReturn(1);

        //act
        ProcessPaymentResultDto result =
                paymentService.processPaymentResult(paymentId, paymentGatewayResult);

        //assertion
        assertEquals(paymentId, result.getPaymentId());
        assertEquals(orderId, result.getOrderId());
        assertNull(result.getRefundId());
        assertEquals(PaymentStatus.FAIL, result.getPaymentStatus());
        assertEquals(RefundStatus.NOT_REQUIRED, result.getRefundStatus());
        assertTrue(result.getTransactionReference().contains("PAYMENT-FAILED-"));
        assertNotNull(result.getCreatedAt());
        assertEquals(BigDecimal.valueOf(90), result.getAmount());

        verify(paymentRepository).findById(paymentId);
        verify(orderRepository).findById(orderId);
        verify(paymentRepository).updatePendingFailPayment(anyInt(), anyString());
        verify(paymentRepository, never()).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //failed payment but also update pending payment failed
    @Test
    public void failedPaymentButAlsoUpdatePendingPaymentFailed(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 6001;
        Integer orderId = 3002;

        PaymentGatewayResultDto paymentGatewayResult = new PaymentGatewayResultDto();
        paymentGatewayResult.setPaymentStatus(PaymentGatewayStatus.FAILED);
        paymentGatewayResult.setCreatedAt(LocalDateTime.now(clock));
        paymentGatewayResult.setAmount(BigDecimal.valueOf(90));
        paymentGatewayResult.setCardNumber("816-920-215");
        paymentGatewayResult.setTransactionReference("PAYMENT-FAILED-" + UUID.randomUUID());

        //payment
        Payment payment = new Payment(paymentId);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(BigDecimal.valueOf(90));
        payment.setOrderId(orderId);
        //order
        Order order = new Order(orderId);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setTotalAmount(BigDecimal.valueOf(90));

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        given(orderRepository.findById(orderId))
                .willReturn(Optional.of(order));

        when(paymentRepository.updatePendingFailPayment(anyInt(),anyString()))
                .thenReturn(0);

        //act
        PayOrderFailException ex = assertThrows(PayOrderFailException.class,
                () -> paymentService.processPaymentResult(paymentId, paymentGatewayResult));

        assertEquals("Payment could not be updated", ex.getMessage());

        verify(paymentRepository).findById(paymentId);
        verify(orderRepository).findById(orderId);
        verify(paymentRepository).updatePendingFailPayment(anyInt(), anyString());
        verify(paymentRepository, never()).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //order status is not PENDING_PAYMENT
    @Test
    public void orderStatusIsNotPendingPayment(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 6001;
        Integer orderId = 3002;
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        //payment
        Payment payment = new Payment(paymentId);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(BigDecimal.valueOf(90));
        payment.setOrderId(orderId);
        //order
        Order order = new Order(orderId);
        order.setStatus(OrderStatus.EXPIRED);
        order.setTotalAmount(BigDecimal.valueOf(90));

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        given(orderRepository.findById(orderId))
                .willReturn(Optional.of(order));

        when(paymentRepository.updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString())).thenReturn(1);
        when(refundPayService.createRefund(any(CreateRefundDto.class)))
                .thenReturn(8001);

        //act
        ProcessPaymentResultDto result =
                paymentService.processPaymentResult(paymentId, paymentGatewayResult);

        //assertion
        assertEquals(paymentId, result.getPaymentId());
        assertEquals(orderId, result.getOrderId());
        assertEquals(8001 ,result.getRefundId());
        assertEquals(PaymentStatus.SUCCESS, result.getPaymentStatus());
        assertEquals(RefundStatus.PENDING, result.getRefundStatus());
        assertTrue(result.getTransactionReference().contains("PAYMENT-SUCCESS-"));
        assertNotNull(result.getCreatedAt());
        assertEquals(BigDecimal.valueOf(90), result.getAmount());

        verify(paymentRepository).findById(paymentId);
        verify(orderRepository).findById(orderId);
        verify(paymentRepository).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
        verify(refundPayService).createRefund(any(CreateRefundDto.class));
    }

    //order status is not PENDING_PAYMENT but also update pending payment failed
    @Test
    public void orderStatusIsNotPendingPaymentButAlsoUpdatePendingPaymentFailed(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 6001;
        Integer orderId = 3002;
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        //payment
        Payment payment = new Payment(paymentId);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(BigDecimal.valueOf(90));
        payment.setOrderId(orderId);
        //order
        Order order = new Order(orderId);
        order.setStatus(OrderStatus.EXPIRED);
        order.setTotalAmount(BigDecimal.valueOf(90));

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        given(orderRepository.findById(orderId))
                .willReturn(Optional.of(order));

        when(paymentRepository.updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString())).thenReturn(0);

        //act
        PayOrderFailException ex = assertThrows(PayOrderFailException.class,
                () -> paymentService.processPaymentResult(paymentId, paymentGatewayResult));

        assertEquals("Payment could not be updated", ex.getMessage());

        verify(paymentRepository).findById(paymentId);
        verify(orderRepository).findById(orderId);
        verify(paymentRepository).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
        verify(refundPayService, never()).createRefund(any(CreateRefundDto.class));
    }

    //payment not found
    @Test
    public void paymentNotFound(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 66666;
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.empty());

        //act
        assertThrows(PaymentNotFoundException.class,
                () -> paymentService.processPaymentResult(paymentId, paymentGatewayResult));

        //assertion
        verify(paymentRepository).findById(paymentId);
        verify(orderRepository, never()).findById(anyInt());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        verify(paymentRepository, never()).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //order not found
    @Test
    public void orderNotFound(){
        properties.setPaymentEnabled(true);
        //get result from gateway
        Integer paymentId = 6001;
        Integer orderId = 3002;
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        //payment
        Payment payment = new Payment(paymentId);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setAmount(BigDecimal.valueOf(90));
        payment.setOrderId(orderId);

        given(paymentRepository.findById(paymentId))
                .willReturn(Optional.of(payment));
        given(orderRepository.findById(orderId))
                .willReturn(Optional.empty());

        //act
        assertThrows(OrderNotFoundException.class,
                () -> paymentService.processPaymentResult(paymentId, paymentGatewayResult));


        verify(paymentRepository).findById(paymentId);
        verify(orderRepository).findById(orderId);
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        verify(paymentRepository, never()).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //null pay status
    @Test
    public void nullPaymentGatewayStatus(){
        properties.setPaymentEnabled(true);
        Integer paymentID = 6001;

        PaymentGatewayResultDto pay = new PaymentGatewayResultDto();
        pay.setPaymentStatus(null);


        assertThrows(PayOrderFailException.class,
                () -> paymentService.processPaymentResult(paymentID, pay));

        verify(paymentRepository, never()).findById(anyInt());
        verify(orderRepository, never()).findById(anyInt());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        verify(paymentRepository, never()).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //null gateway dto
    @Test
    public void nullPaymentGatewayResultDto(){
        properties.setPaymentEnabled(true);
        Integer paymentID = 6001;

        assertThrows(PayOrderFailException.class,
                () -> paymentService.processPaymentResult(paymentID, null));

        verify(paymentRepository, never()).findById(anyInt());
        verify(orderRepository, never()).findById(anyInt());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        verify(paymentRepository, never()).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    //null or invalid payment id
    @Test
    public void nullPaymentId(){
        properties.setPaymentEnabled(true);
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> paymentService.processPaymentResult(null, paymentGatewayResult));

        verify(paymentRepository, never()).findById(anyInt());
        verify(orderRepository, never()).findById(anyInt());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        verify(paymentRepository, never()).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }

    @Test
    public void invalidPaymentId(){
        properties.setPaymentEnabled(true);
        Integer paymentID = 5999;
        String cardNumber = "816-920-215";
        BigDecimal payAmount = BigDecimal.valueOf(90);

        //account
        MockBankAccount account = new MockBankAccount();
        account.setAccountId(1001);
        account.setCustomerId(2003);
        account.setEnabled(true);
        account.setBalance(BigDecimal.valueOf(250));

        given(bankAccountRepository.findByCardNumber(cardNumber))
                .willReturn(Optional.of(account));
        when(bankAccountRepository.decreaseBalance(anyInt(), any(BigDecimal.class)))
                .thenReturn(1);
        when(paymentGatewayRepository.savePaymentTransaction(any(MockPaymentTransaction.class)))
                .thenReturn(1);

        PaymentGatewayResultDto paymentGatewayResult =
                paymentGateway.payment(cardNumber, payAmount);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> paymentService.processPaymentResult(paymentID, paymentGatewayResult));

        verify(paymentRepository, never()).findById(anyInt());
        verify(orderRepository, never()).findById(anyInt());
        verify(paymentRepository, never()).updatePendingFailPayment(anyInt(), anyString());
        verify(paymentRepository, never()).updatePendingSuccessPayment(anyInt(),
                any(LocalDateTime.class), anyString());
        //verify(orderRepository, never()).changeOrderStatus(anyInt(), any(OrderStatus.class));
    }
}
