//package com.example.order_flow.refund.integration;
//
//import com.example.order_flow.entity.Refund;
//import com.example.order_flow.entity.enums.RefundStatus;
//import com.example.order_flow.repository.orderflow.PaymentRepository;
//import com.example.order_flow.repository.orderflow.RefundRepository;
//import com.example.order_flow.service.RefundPayService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.doThrow;
//
//@SpringBootTest
//public class RetryRefundTransactionalTest {
//    @MockitoSpyBean
//    private MockPaymentGateway paymentGateway;
//    @Autowired
//    private RefundPayService refundPayService;
//    @Autowired
//    private PaymentRepository paymentRepository;
//    @Autowired
//    private RefundRepository refundRepository;
//
//    @Test
//    public void refundShouldRollbackWhenGatewayOperationFailed(){
//        doThrow(new RuntimeException("Simulated error when gateway running"))
//                .when(paymentGateway).refund(anyString());
//
//        Integer refundId = 8013;
//
//        //before
//        Refund refund = refundRepository.findById(refundId).orElseThrow();
//        String reference = refund.getRefundReference();
//        int attemptCount = refund.getAttemptCount();
//
//        assertEquals(RefundStatus.FAILED, refund.getStatus());
//        assertEquals(1, attemptCount);
//
//        //act
//        assertThrows(RuntimeException.class,
//                () -> refundPayService.retryRefund(refundId));
//
//        refund = refundRepository.findById(refundId).orElseThrow();
//
//        //after
//        assertEquals(RefundStatus.FAILED, refund.getStatus());
//        assertEquals(attemptCount, refund.getAttemptCount());
//        assertEquals(reference, refund.getRefundReference());
//        assertNull(refund.getRefundAt());
//    }
//}
