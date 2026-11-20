//package com.example.order_flow.refund.unit;
//
//import com.example.order_flow.dto.payment.CompleteOnlineRefundDto;
//import com.example.order_flow.entity.Refund;
//import com.example.order_flow.entity.enums.RefundStatus;
//import com.example.order_flow.exceptions.RefundException;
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
//import java.time.LocalDateTime;
//import java.time.ZoneOffset;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyInt;
//import static org.mockito.BDDMockito.given;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class RefundPaymentResultUnitTests {
//    @Mock
//    private RefundRepository refundRepository;
//    @Mock
//    private PaymentRepository paymentRepository;
//
//    private final MockPaymentGateway paymentGateway
//            = new MockPaymentGateway();
//
//    private RefundPayService refundPayService;
//    Clock clock = Clock.fixed(
//            Instant.parse("2026-11-14T01:55:00Z"),
//            ZoneOffset.UTC
//    );
//
//    @BeforeEach
//    void setUp(){
//        refundPayService = new RefundPayService(
//                refundRepository,
//                paymentRepository,
//                paymentGateway,
//                clock
//        );
//    }
//
//    @Test
//    public void refundPaymentResultTrueSuccess(){
//        Integer refundId = 8001;
//
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(refundId);
//        refundDto.setRefundReference("REFUNDED-SUCCESS-123");
//        refundDto.setSuccess(true);
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//        when(refundRepository.updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class)))
//                .thenReturn(1);
//
//        //act
//        refundPayService.refundPaymentResult(refundDto);
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    @Test
//    public void refundPaymentResultFalseSuccess(){
//        Integer refundId = 8001;
//
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(refundId);
//        refundDto.setRefundReference(null);
//        refundDto.setSuccess(false);
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//        when(refundRepository.updatePendingRefundToFailed(anyInt()))
//                .thenReturn(1);
//
//        //act
//        refundPayService.refundPaymentResult(refundDto);
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository).updatePendingRefundToFailed(anyInt());
//    }
//
//    //result != 1 in success=true
//    @Test
//    public void updatePendingRefundToSuccessFails(){
//        Integer refundId = 8001;
//
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(refundId);
//        refundDto.setRefundReference("REFUNDED-SUCCESS-123");
//        refundDto.setSuccess(true);
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//        when(refundRepository.updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class)))
//                .thenReturn(0);
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundDto));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //result != 1 in success=false
//    @Test
//    public void updatePendingRefundToFailedFails(){
//        Integer refundId = 8001;
//
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(refundId);
//        refundDto.setRefundReference(null);
//        refundDto.setSuccess(false);
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//        when(refundRepository.updatePendingRefundToFailed(anyInt()))
//                .thenReturn(0);
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundDto));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository).updatePendingRefundToFailed(anyInt());
//    }
//
//    //success=true but refundReference=null
//    @Test
//    public void refundReferenceIsNullWhenRefundPaymentSuccessTrue(){
//        Integer refundId = 8001;
//
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(refundId);
//        refundDto.setRefundReference(null);
//        refundDto.setSuccess(true);
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundDto));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //success=true but refundReference.isBlank()
//    @Test
//    public void refundReferenceIsBlankWhenRefundPaymentSuccessTrue(){
//        Integer refundId = 8001;
//
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(refundId);
//        refundDto.setRefundReference("   ");
//        refundDto.setSuccess(true);
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundDto));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //refund status != PENDING
//    @Test
//    public void refundStatusIsNotPendingTest(){
//        Integer refundId = 8001;
//
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(refundId);
//        refundDto.setRefundReference("REFUNDED-SUCCESS-123");
//        refundDto.setSuccess(true);
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.FAILED); //or SUCCESS
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundDto));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //null dto
//    @Test
//    public void nullCompleteOnlineRefundDto(){
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(null));
//
//        verify(refundRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //null or invalid refund Id
//    @Test
//    public void nullRefundIdTest(){
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(null);
//
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundDto));
//
//        verify(refundRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    @Test
//    public void invalidRefundIdTest(){
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(7999);
//
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundDto));
//
//        verify(refundRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //refund not found
//    @Test
//    public void refundNotFoundTest(){
//        Integer refundId = 8600;
//
//        CompleteOnlineRefundDto refundDto = new CompleteOnlineRefundDto();
//        refundDto.setRefundId(refundId);
//        refundDto.setRefundReference("REFUNDED-SUCCESS-123");
//        refundDto.setSuccess(true);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.empty());
//
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundDto));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//}
