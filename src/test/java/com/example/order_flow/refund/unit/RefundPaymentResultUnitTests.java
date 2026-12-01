//package com.example.order_flow.refund.unit;
//
//import com.example.order_flow.dto.refund.RefundGatewayResultDto;
//import com.example.order_flow.dto.refund.RefundGatewayStatus;
//import com.example.order_flow.entity.Refund;
//import com.example.order_flow.entity.enums.RefundStatus;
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
//import java.math.BigDecimal;
//import java.time.Clock;
//import java.time.Instant;
//import java.time.LocalDateTime;
//import java.time.ZoneOffset;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyInt;
//import static org.mockito.BDDMockito.given;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class RefundPaymentResultUnitTests {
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
//        refundPayService = new RefundPayService(refundRepository,paymentRepository,
//                paymentGateway, clock);
//    }
//
//    @Test
//    public void refundGatewayStatusIsSuccessAndNotNullReference(){
//        Integer refundId = 8001;
//
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.SUCCESS);
//        refundDto.setAmount(BigDecimal.valueOf(90));
//        refundDto.setTransactionReference("REFUND-SUCCESS-4050");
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
//        refundPayService.refundPaymentResult(refundId ,refundDto);
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    @Test
//    public void refundGatewayStatusIsFailed(){
//        Integer refundId = 8001;
//
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.FAILED);
//        refundDto.setAmount(BigDecimal.valueOf(90));
//        refundDto.setTransactionReference("REFUND-FAILED-456");
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//        when(refundRepository.updatePendingRefundToFailed(anyInt(), anyString()))
//                .thenReturn(1);
//
//        //act
//        refundPayService.refundPaymentResult(refundId ,refundDto);
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository).updatePendingRefundToFailed(anyInt(), anyString());
//    }
//
//    //result != 1 in success=true
//    @Test
//    public void updatePendingRefundToSuccessFails(){
//        Integer refundId = 8001;
//
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.SUCCESS);
//        refundDto.setAmount(BigDecimal.valueOf(90));
//        refundDto.setTransactionReference("REFUND-SUCCESS-4562");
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
//        RefundException ex = assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundId ,refundDto));
//
//        assertEquals("Can't update refund " + refundId + " to successful!",
//                ex.getMessage());
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //result != 1 when failed
//    @Test
//    public void updatePendingRefundToFailedFails(){
//        Integer refundId = 8001;
//
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.FAILED);
//        refundDto.setAmount(BigDecimal.valueOf(90));
//        refundDto.setTransactionReference("REFUND-FAILED-456");
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//        when(refundRepository.updatePendingRefundToFailed(anyInt(), anyString()))
//                .thenReturn(0);
//
//        //act
//        RefundException ex = assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundId ,refundDto));
//
//        assertEquals("Can't update refund " + refundId + " to failed!",
//                ex.getMessage());
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository).updatePendingRefundToFailed(anyInt(), anyString());
//    }
//
//    //refund success but refundReference=null
//    @Test
//    public void refundReferenceIsNullWhenRefundPaymentSuccessTrue(){
//        Integer refundId = 8001;
//
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.SUCCESS);
//        refundDto.setAmount(BigDecimal.valueOf(90));
//        refundDto.setTransactionReference(null);
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundId, refundDto));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //success=true but refundReference.isBlank()
//    @Test
//    public void refundReferenceIsBlankWhenRefundSuccess(){
//        Integer refundId = 8001;
//
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.SUCCESS);
//        refundDto.setAmount(BigDecimal.valueOf(90));
//        refundDto.setTransactionReference(" ");
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.PENDING);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundId ,refundDto));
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
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.SUCCESS);
//
//        Refund refund = new Refund(refundId);
//        refund.setStatus(RefundStatus.FAILED); //or SUCCESS
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.of(refund));
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundId ,refundDto));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt(),anyString());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//
//    //null or invalid refund Id
//    @Test
//    public void nullRefundIdTest(){
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.SUCCESS);
//
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(null, refundDto));
//
//        verify(refundRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt(), anyString());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    @Test
//    public void invalidRefundIdTest(){
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.SUCCESS);
//
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(7999, refundDto));
//
//        verify(refundRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt(), anyString());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //null dto
//    @Test
//    public void nullRefundPaymentResultDto(){
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(8001, null));
//
//        verify(refundRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt(), anyString());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//
//    //refund not found
//    @Test
//    public void refundNotFoundTest(){
//        Integer refundId = 8600;
//        RefundGatewayResultDto refundDto = new RefundGatewayResultDto();
//        refundDto.setPaymentStatus(RefundGatewayStatus.SUCCESS);
//
//        given(refundRepository.findById(refundId))
//                .willReturn(Optional.empty());
//
//        assertThrows(RefundException.class,
//                () -> refundPayService.refundPaymentResult(refundId ,refundDto));
//
//        verify(refundRepository).findById(refundId);
//        verify(refundRepository, never()).updatePendingRefundToFailed(anyInt(), anyString());
//        verify(refundRepository, never()).updatePendingRefundToSuccess(anyInt(),
//                any(LocalDateTime.class), any(String.class));
//    }
//}
