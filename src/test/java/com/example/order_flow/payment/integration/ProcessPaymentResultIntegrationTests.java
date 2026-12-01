//package com.example.order_flow.payment.integration;
//
//import com.example.order_flow.dto.payment.PaymentGatewayResultDto;
//import com.example.order_flow.dto.payment.ProcessPaymentResultDto;
//import com.example.order_flow.entity.Order;
//import com.example.order_flow.entity.Payment;
//import com.example.order_flow.entity.Refund;
//import com.example.order_flow.entity.enums.OrderStatus;
//import com.example.order_flow.entity.enums.PaymentStatus;
//import com.example.order_flow.entity.enums.RefundStatus;
//import com.example.order_flow.repository.orderflow.OrderRepository;
//import com.example.order_flow.repository.orderflow.PaymentRepository;
//import com.example.order_flow.repository.orderflow.RefundRepository;
//import com.example.order_flow.service.OnlinePaymentService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.math.BigDecimal;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@SpringBootTest
//public class ProcessPaymentResultIntegrationTests {
//    @Autowired
//    private OnlinePaymentService paymentService;
//    @Autowired
//    private OrderRepository orderRepository;
//    @Autowired
//    private PaymentRepository paymentRepository;
//    @Autowired
//    private MockPaymentGateway mockPaymentGateway;
//    @Autowired
//    private RefundRepository refundRepository;
//
//    //successful payment
//    //@Test
//    public void processPaymentHappyFlow(){
//        Integer paymentId = 6008;
//        String cardNumber = "726-901-115";
//        BigDecimal paymentAmount = BigDecimal.valueOf(120);
//        PaymentGatewayResultDto gatewayResult =
//                mockPaymentGateway.payment(cardNumber, paymentAmount);
//
//        ProcessPaymentResultDto result =
//                paymentService.processPaymentResult(paymentId, gatewayResult);
//
//        Payment payment = paymentRepository.findById(paymentId).orElseThrow();
//        Order order = orderRepository.findById(payment.getOrderId()).orElseThrow();
//
//        //assert payment
//        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
//        assertNotNull(payment.getPaidAt());
//        assertEquals(0, payment.getAmount().compareTo(paymentAmount));
//        assertEquals(gatewayResult.getTransactionReference(),
//                payment.getTransactionReference());
//
//        //assert order
//        assertEquals(OrderStatus.PAID, order.getStatus());
//        assertEquals(0, payment.getAmount().compareTo(order.getTotalAmount()));
//        assertEquals(0, order.getTotalAmount().compareTo(paymentAmount));
//
//        //assert result
//        assertEquals(paymentId, result.getPaymentId());
//        assertEquals(order.getOrderId(), result.getOrderId());
//        assertNull(result.getRefundId());
//        assertEquals(PaymentStatus.SUCCESS, result.getPaymentStatus());
//        assertEquals(RefundStatus.NOT_REQUIRED, result.getRefundStatus());
//        assertEquals(result.getTransactionReference(), payment.getTransactionReference());
//        assertEquals(0, result.getAmount().compareTo(payment.getAmount()));
//        assertEquals(gatewayResult.getCreatedAt(), result.getCreatedAt());
//
//        //no refund
//        assertEquals(Optional.empty()
//                ,refundRepository.findByPaymentId(payment.getPaymentId()));
//    }
//
//    //failed payment (disable card - no enough balance - invalid card)
//    //@Test
//    public void processPaymentFailedFlow(){
//        Integer paymentId = 6007;
//        //disable card - and this can be no enough balance or invalid card
//        String cardNumber = "906-903-785";
//        BigDecimal paymentAmount = BigDecimal.valueOf(165.32);
//
//        PaymentGatewayResultDto gatewayResult =
//                mockPaymentGateway.payment(cardNumber, paymentAmount);
//
//        ProcessPaymentResultDto result =
//                paymentService.processPaymentResult(paymentId, gatewayResult);
//
//        Payment payment = paymentRepository.findById(paymentId).orElseThrow();
//        Order order = orderRepository.findById(payment.getOrderId()).orElseThrow();
//
//        //assert payment
//        assertEquals(PaymentStatus.FAIL, payment.getStatus());
//        assertNull(payment.getPaidAt());
//        assertEquals(0, payment.getAmount().compareTo(paymentAmount));
//        assertEquals(gatewayResult.getTransactionReference(),
//                payment.getTransactionReference());
//
//        //assert order - without change
//        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
//        assertEquals(0, payment.getAmount().compareTo(order.getTotalAmount()));
//        assertEquals(0, order.getTotalAmount().compareTo(paymentAmount));
//
//        //assert result
//        assertEquals(paymentId, result.getPaymentId());
//        assertEquals(order.getOrderId(), result.getOrderId());
//        assertNull(result.getRefundId());
//        assertEquals(PaymentStatus.FAIL, result.getPaymentStatus());
//        assertEquals(RefundStatus.NOT_REQUIRED, result.getRefundStatus());
//        assertEquals(result.getTransactionReference(), payment.getTransactionReference());
//        assertEquals(0, result.getAmount().compareTo(payment.getAmount()));
//        assertEquals(gatewayResult.getCreatedAt(), result.getCreatedAt());
//
//        //no refund
//        assertEquals(Optional.empty()
//                ,refundRepository.findByPaymentId(payment.getPaymentId()));
//    }
//
//    //pending is success but order is expired -> refund
//    @Test
//    public void successfulPendingButExpiredOrder(){
//        Integer paymentId = 6012;
//        String cardNumber = "726-901-115";
//        BigDecimal paymentAmount = BigDecimal.valueOf(41.37);
//        PaymentGatewayResultDto gatewayResult =
//                mockPaymentGateway.payment(cardNumber, paymentAmount);
//
//        ProcessPaymentResultDto result =
//                paymentService.processPaymentResult(paymentId, gatewayResult);
//
//        Payment payment = paymentRepository.findById(paymentId).orElseThrow();
//        Order order = orderRepository.findById(payment.getOrderId()).orElseThrow();
//        Refund refund = refundRepository.findByPaymentId(payment.getPaymentId()).orElseThrow();
//
//        //assert payment
//        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
//        assertEquals(0, payment.getAmount().compareTo(paymentAmount));
//        assertEquals(gatewayResult.getTransactionReference(),
//                payment.getTransactionReference());
//        assertNotNull(payment.getPaidAt());
//
//        //assert order
//        assertEquals(OrderStatus.EXPIRED, order.getStatus());
//        assertEquals(0, payment.getAmount().compareTo(order.getTotalAmount()));
//        assertEquals(0, order.getTotalAmount().compareTo(paymentAmount));
//
//        //assert result
//        assertEquals(paymentId, result.getPaymentId());
//        assertEquals(order.getOrderId(), result.getOrderId());
//        assertEquals(result.getRefundId(), refund.getRefundId());
//        assertEquals(PaymentStatus.SUCCESS, result.getPaymentStatus());
//        assertEquals(RefundStatus.PENDING, result.getRefundStatus());
//        assertEquals(result.getTransactionReference(), payment.getTransactionReference());
//        assertEquals(0, result.getAmount().compareTo(payment.getAmount()));
//        assertEquals(gatewayResult.getCreatedAt(), result.getCreatedAt());
//
//        //refund
//        assertEquals(refund.getPaymentId(), payment.getPaymentId());
//        assertEquals(0, refund.getAmount().compareTo(payment.getAmount()));
//        assertEquals(0, refund.getAmount().compareTo(order.getTotalAmount()));
//        assertEquals(RefundStatus.PENDING, refund.getStatus());
//        assertNotNull(refund.getCreatedAt());
//        assertNull(refund.getRefundAt());
//        assertEquals(0, refund.getAttemptCount());
//        assertNull(refund.getRefundReference());
//    }
//}
