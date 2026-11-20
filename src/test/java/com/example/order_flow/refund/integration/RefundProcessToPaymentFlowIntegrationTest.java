//package com.example.order_flow.refund.integration;
//
//import com.example.order_flow.entity.Refund;
//import com.example.order_flow.entity.enums.RefundOutcome;
//import com.example.order_flow.entity.enums.RefundStatus;
//import com.example.order_flow.exceptions.RefundException;
//import com.example.order_flow.repository.RefundRepository;
//import com.example.order_flow.service.RefundPayService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//
////test processRefund + refundPaymentResult
//@SpringBootTest
//public class RefundProcessToPaymentFlowIntegrationTest {
//    @Autowired
//    private RefundPayService refundPayService;
//    @Autowired
//    private RefundRepository refundRepository;
//
//    //@Test
//    public void successRefundOperationOutcomeRefundProcess(){
//        Integer refundId = 8007;
//
//        //act
//        refundPayService.processRefund(refundId,
//                RefundOutcome.SUCCESS_REFUND_OPERATION);
//
//        Optional<Refund> refundResult = refundRepository.findById(refundId);
//
//        //assert
//        assertEquals(RefundStatus.SUCCESS, refundResult.get().getStatus());
//        assertNotNull(refundResult.get().getRefundAt());
//        assertNotNull(refundResult.get().getRefundReference());
//        assertEquals(0, refundResult.get().getAttemptCount());
//    }
//
//    //@Test
//    public void failedRefundOperationOutcomeRefundProcess(){
//        Integer refundId = 8008;
//
//        //act
//        refundPayService.processRefund(refundId,
//                RefundOutcome.FAILED_REFUND_OPERATION);
//
//        Optional<Refund> refundResult = refundRepository.findById(refundId);
//
//        //assert
//        assertEquals(RefundStatus.FAILED, refundResult.get().getStatus());
//        assertNull(refundResult.get().getRefundAt());
//        assertNull(refundResult.get().getRefundReference());
//        assertEquals(0, refundResult.get().getAttemptCount());
//    }
//
//    @Test
//    public void refundStatusIsNotPending(){
//        Integer refundId = 8007; //status is success now
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.processRefund(refundId,
//                        RefundOutcome.SUCCESS_REFUND_OPERATION));
//
//        //Optional<Refund> refundResult = refundRepository.findById(refundId);
//
//        //assert
//        //assertEquals(RefundStatus.SUCCESS, refundResult.get().getStatus());
//        //assertNotNull(refundResult.get().getRefundAt());
//        //assertNotNull(refundResult.get().getRefundReference());
//        //assertEquals(0, refundResult.get().getAttemptCount());
//    }
//}
