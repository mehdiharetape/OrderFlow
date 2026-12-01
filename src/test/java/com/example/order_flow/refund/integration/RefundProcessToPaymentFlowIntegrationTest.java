//package com.example.order_flow.refund.integration;
//
//import com.example.order_flow.dto.payment.TransactionType;
//import com.example.order_flow.entity.Payment;
//import com.example.order_flow.entity.Refund;
//import com.example.order_flow.entity.enums.PaymentStatus;
//import com.example.order_flow.entity.enums.RefundStatus;
//import com.example.order_flow.mockpayment.MockPaymentGateway;
//import com.example.order_flow.entity.gateway.MockRefundTransaction;
//import com.example.order_flow.repository.orderflow.PaymentRepository;
//import com.example.order_flow.repository.orderflow.RefundRepository;
//import com.example.order_flow.service.RefundPayService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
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
//    @Autowired
//    private PaymentRepository paymentRepository;
//    @Autowired
//    private MockPaymentGateway paymentGateway;
//
//    //@Test
//    public void successRefund(){
//        Integer refundId = 8012;
//        String transactionReference =
//                "PAYMENT-SUCCESS-03a2e3b2-7741-4a3e-95cb-5060551cae78";
//
//        //act
//        refundPayService.processRefund(refundId, transactionReference);
//
//        Refund refund = refundRepository.findById(refundId).orElseThrow();
//        Payment payment = paymentRepository.findById(refund.getPaymentId()).orElseThrow();
//
//        //asserts
//        assertEquals(refundId, refund.getRefundId());
//        assertEquals(RefundStatus.SUCCESS, refund.getStatus());
//        assertNotNull(refund.getRefundAt());
//        assertEquals(0, refund.getAmount().compareTo(payment.getAmount()));
//        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
//
//        MockRefundTransaction refundTransactions = paymentGateway
//                .getRefundTransactions().entrySet()
//                .stream()
//                .filter(t->t.getValue().getTransactionType()
//                        == TransactionType.REFUND)
//                .filter(t -> t.getValue().getPaymentTransactionReference()
//                        .equals(transactionReference))
//                .findFirst().get().getValue();
//
//        assertEquals(refundTransactions.getRefundTransactionReference(),
//                refund.getRefundReference());
//    }
//
//    @Test
//    public void failedRefund(){
//        Integer refundId = 8013;
//        //refund already exists for this payment -> failed refund
//        String transactionReference =
//                "PAYMENT-SUCCESS-03a2e3b2-7741-4a3e-95cb-5060551cae78";
//        //act
//        refundPayService.processRefund(refundId, transactionReference);
//
//        Refund refund = refundRepository.findById(refundId).orElseThrow();
//        Payment payment = paymentRepository.findById(refund.getPaymentId()).orElseThrow();
//
//        //assert
//        assertEquals(refundId, refund.getRefundId());
//        assertEquals(RefundStatus.FAILED, refund.getStatus());
//        assertNull(refund.getRefundAt());
//        assertEquals(0, refund.getAmount().compareTo(payment.getAmount()));
//        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
//
//        MockRefundTransaction refundTransactions = paymentGateway
//                .getRefundTransactions().entrySet()
//                .stream()
//                .filter(t->t.getValue().getTransactionType()
//                        == TransactionType.REFUND)
//                .filter(t -> t.getValue().getPaymentTransactionReference()
//                        .equals(transactionReference))
//                .findFirst().get().getValue();
//
//        assertEquals(refundTransactions.getRefundTransactionReference(),
//                refund.getRefundReference());
//    }
//}
