//package com.example.order_flow.refund.unit;
//
//import com.example.order_flow.dto.refund.RefundGatewayResultDto;
//import com.example.order_flow.entity.Refund;
//import com.example.order_flow.entity.enums.RefundStatus;
//import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
//import com.example.order_flow.exceptions.RefundException;
//import com.example.order_flow.properties.MockGatewayProperties;
//import com.example.order_flow.repository.orderflow.PaymentRepository;
//import com.example.order_flow.repository.orderflow.RefundRepository;
//import com.example.order_flow.service.RefundPayService;
//import com.example.order_flow.mockpayment.MockPaymentGateway;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.time.Clock;
//import java.time.Instant;
//import java.time.ZoneOffset;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.BDDMockito.given;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class ProcessRefundUnitTests {
//    @Mock
//    private PaymentRepository paymentRepository;
//    @Mock
//    private RefundRepository refundRepository;
//
//    private RefundPayService refundPayService;
//    private MockPaymentGateway paymentGateway;
//    private MockGatewayProperties properties;
//    private Clock clock = Clock.fixed(
//            Instant.parse("2026-11-09T16:00:00Z"),
//            ZoneOffset.UTC
//    );
//
//    @BeforeEach
//    void setUp(){
//        properties = new MockGatewayProperties();
//        paymentGateway = new MockPaymentGateway(properties, clock);
//
//        refundPayService = spy(new RefundPayService(refundRepository,paymentRepository,
//                paymentGateway, clock));
//    }
//
//    @Test
//    public void processRefundHappyFlow(){
//        properties.setRefundEnabled(true);
//        Integer refundId = 8600;
//        String transactionalReference = "PAYMENT-SUCCESS-4050";
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//        refund.setPaymentId(6001);
//        refund.setAttemptCount(0);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//        doNothing().when(refundPayService)
//                .refundPaymentResult(anyInt() ,any(RefundGatewayResultDto.class));
//
//        //act
//        refundPayService.processRefund(refundId, transactionalReference);
//
//        verify(refundRepository).findById(refundId);
//    }
//
//
//    // refund status != PENDING
//    @Test
//    public void refundStatusIsNotPendingTest(){
//        properties.setRefundEnabled(true);
//        Integer refundId = 8600;
//        String transactionalReference = "PAYMENT-SUCCESS-123";
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.SUCCESS); //or FAILED
//        refund.setPaymentId(6001);
//        refund.setAttemptCount(0);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.processRefund(refundId, transactionalReference));
//
//        verify(refundRepository).findById(refundId);
//    }
//
//    //refund not found
//    @Test
//    public void refundNotFoundTest(){
//        properties.setRefundEnabled(true);
//        Integer refundId = 8600;
//        String transactionalReference = "PAYMENT-SUCCESS-123";
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.empty());
//
//        //act
//        assertThrows(RuntimeException.class,
//                () -> refundPayService.processRefund(refundId, transactionalReference));
//
//        verify(refundRepository).findById(refundId);
//    }
//
//    //null or blank transactional reference
//    @Test
//    public void nullTransactionalReference(){
//        properties.setRefundEnabled(true);
//
//        assertThrows(IllegalOrNullArgumentException.class,
//                () -> refundPayService.processRefund(8001, null));
//
//        verify(refundRepository, never()).findById(anyInt());
//    }
//
//    @Test
//    public void blankTransactionalReference(){
//        properties.setRefundEnabled(true);
//
//        assertThrows(IllegalOrNullArgumentException.class,
//                () -> refundPayService.processRefund(8001, "  "));
//
//        verify(refundRepository, never()).findById(anyInt());
//    }
//
//    //null or invalid refund id
//    @Test
//    public void nullRefundId(){
//        properties.setRefundEnabled(true);
//        String transactionalReference = "PAYMENT-SUCCESS-123";
//
//        assertThrows(IllegalOrNullArgumentException.class,
//                () -> refundPayService.processRefund(null, transactionalReference));
//
//        verify(refundRepository, never()).findById(anyInt());
//    }
//
//    @Test
//    public void invalidRefundId(){
//        properties.setRefundEnabled(true);
//        String transactionalReference = "PAYMENT-SUCCESS-123";
//
//        assertThrows(IllegalOrNullArgumentException.class,
//                () -> refundPayService.processRefund(7999, transactionalReference));
//
//        verify(refundRepository, never()).findById(anyInt());
//    }
//}
