//package com.example.order_flow.payment.integration;
//
//import com.example.order_flow.dto.payment.PaymentGatewayResultDto;
//import com.example.order_flow.entity.Order;
//import com.example.order_flow.entity.Payment;
//import com.example.order_flow.entity.enums.OrderStatus;
//import com.example.order_flow.entity.enums.PaymentStatus;
//import com.example.order_flow.mockpayment.MockPaymentGateway;
//import com.example.order_flow.repository.orderflow.OrderRepository;
//import com.example.order_flow.repository.orderflow.PaymentRepository;
//import com.example.order_flow.service.OnlinePaymentService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
//
//import java.math.BigDecimal;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyInt;
//import static org.mockito.Mockito.doThrow;
//
//@SpringBootTest
//public class ProcessPaymentResultTransactionalTest {
//    @MockitoSpyBean
//    private OrderRepository orderRepository;
//    @Autowired
//    private MockPaymentGateway mockPaymentGateway;
//    @Autowired
//    private OnlinePaymentService onlinePaymentService;
//    @Autowired
//    private PaymentRepository paymentRepository;
//
//
//    @Test
//    public void databaseShouldRollbackWhenOrderStatusUpdateFails(){
//        doThrow(new RuntimeException("simulated error while update order"))
//                .when(orderRepository).changeOrderStatus(anyInt(), any(OrderStatus.class));
//
//
//        Integer paymentId = 6014;
//        String cardNumber = "726-901-115";
//        BigDecimal paymentAmount = BigDecimal.valueOf(100);
//        PaymentGatewayResultDto gatewayResult =
//                mockPaymentGateway.payment(cardNumber, paymentAmount);
//
//        Payment payment = paymentRepository.findById(paymentId).orElseThrow();
//        Order order = orderRepository.findById(payment.getOrderId()).orElseThrow();
//
//        //assert before invoke
//        assertEquals(PaymentStatus.PENDING, payment.getStatus());
//        assertNull(payment.getPaidAt());
//        assertEquals(0, payment.getAmount().compareTo(paymentAmount));
//        assertNull(payment.getTransactionReference());
//
//        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
//        assertEquals(0, payment.getAmount().compareTo(order.getTotalAmount()));
//
//        //act
//        assertThrows(RuntimeException.class,
//                () -> onlinePaymentService.processPaymentResult(paymentId, gatewayResult));
//
//        payment = paymentRepository.findById(paymentId).orElseThrow();
//        order = orderRepository.findById(payment.getOrderId()).orElseThrow();
//
//        //assert after
//        assertEquals(PaymentStatus.PENDING, payment.getStatus());
//        assertNull(payment.getPaidAt());
//        assertEquals(0, payment.getAmount().compareTo(paymentAmount));
//        assertNull(payment.getTransactionReference());
//
//        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
//        assertEquals(0, payment.getAmount().compareTo(order.getTotalAmount()));
//    }
//}
