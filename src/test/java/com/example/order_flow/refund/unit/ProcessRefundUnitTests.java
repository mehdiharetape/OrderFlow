//package com.example.order_flow.refund.unit;
//
//import com.example.order_flow.dto.payment.CompleteOnlineRefundDto;
//import com.example.order_flow.entity.Refund;
//import com.example.order_flow.entity.enums.RefundOutcome;
//import com.example.order_flow.entity.enums.RefundStatus;
//import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
//import com.example.order_flow.exceptions.RefundException;
//import com.example.order_flow.properties.MockGatewayProperties;
//import com.example.order_flow.repository.PaymentRepository;
//import com.example.order_flow.repository.RefundRepository;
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
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.BDDMockito.given;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class ProcessRefundUnitTests {
//    @Mock
//    private RefundRepository refundRepository;
//    @Mock
//    private PaymentRepository paymentRepository;
//
//    private MockPaymentGateway paymentGateway;
//
//    private RefundPayService refundPayService;
//
//    private Clock clock;
//
//    @BeforeEach
//    void setUp(){
//        clock = Clock.fixed(
//                Instant.parse("2026-11-14T14:00:00Z"),
//                ZoneOffset.UTC
//        );
//
//
//        paymentGateway = new MockPaymentGateway(new MockGatewayProperties(),clock);
//        refundPayService = spy(new RefundPayService(refundRepository,
//                paymentRepository, paymentGateway, clock));
//    }
//
//    @Test
//    public void processRefundHappyFlow(){
//        Integer refundId = 8001;
//        RefundOutcome refundOutcome = RefundOutcome.SUCCESS_REFUND_OPERATION;
//        //RefundOutcome refundOutcome = RefundOutcome.FAILED_REFUND_OPERATION;
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//        refund.setPaymentId(6001);
//        refund.setAttemptCount(0);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//        doNothing().when(refundPayService)
//                .refundPaymentResult(any(CompleteOnlineRefundDto.class));
//
//        //act
//        refundPayService.processRefund(refundId, refundOutcome);
//
//        verify(refundRepository).findById(refundId);
//        verify(refundPayService)
//                .refundPaymentResult(any(CompleteOnlineRefundDto.class));
//    }
//    //refund status != PENDING
//    @Test
//    public void refundStatusIsNotPendingTest(){
//        Integer refundId = 8001;
//        RefundOutcome refundOutcome = RefundOutcome.SUCCESS_REFUND_OPERATION;
//        //RefundOutcome refundOutcome = RefundOutcome.FAILED_REFUND_OPERATION;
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
//                () -> refundPayService.processRefund(refundId, refundOutcome));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundPayService, never())
//                .refundPaymentResult(any(CompleteOnlineRefundDto.class));
//    }
//
//    //refund not found
//    @Test
//    public void refundNotFoundTest(){
//        Integer refundId = 8600;
//        RefundOutcome refundOutcome = RefundOutcome.SUCCESS_REFUND_OPERATION;
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.empty());
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.processRefund(refundId, refundOutcome));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundPayService, never())
//                .refundPaymentResult(any(CompleteOnlineRefundDto.class));
//    }
//
//    //null refund outcome - null or invalid refund id
//    @Test
//    public void nullRefundOutcomeTest(){
//        assertThrows(RefundException.class,
//                () -> refundPayService.processRefund(8001, null));
//
//        verify(refundRepository, never()).findById(anyInt());
//        verify(refundPayService, never())
//                .refundPaymentResult(any(CompleteOnlineRefundDto.class));
//    }
//
//    @Test
//    public void nullRefundId(){
//        RefundOutcome refundOutcome = RefundOutcome.SUCCESS_REFUND_OPERATION;
//
//        assertThrows(IllegalOrNullArgumentException.class,
//                () -> refundPayService.processRefund(null, refundOutcome));
//
//        verify(refundRepository, never()).findById(anyInt());
//        verify(refundPayService, never())
//                .refundPaymentResult(any(CompleteOnlineRefundDto.class));
//    }
//
//    @Test
//    public void invalidRefundId(){
//        RefundOutcome refundOutcome = RefundOutcome.SUCCESS_REFUND_OPERATION;
//
//        assertThrows(IllegalOrNullArgumentException.class,
//                () -> refundPayService.processRefund(7999, refundOutcome));
//
//        verify(refundRepository, never()).findById(anyInt());
//        verify(refundPayService, never())
//                .refundPaymentResult(any(CompleteOnlineRefundDto.class));
//    }
//}
