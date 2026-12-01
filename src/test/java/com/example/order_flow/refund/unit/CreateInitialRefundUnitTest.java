//package com.example.order_flow.refund.unit;
//
//import com.example.order_flow.dto.refund.CreateRefundDto;
//import com.example.order_flow.entity.Payment;
//import com.example.order_flow.entity.Refund;
//import com.example.order_flow.entity.enums.PaymentStatus;
//import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
//import com.example.order_flow.exceptions.PaymentNotFoundException;
//import com.example.order_flow.exceptions.RefundException;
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
//public class CreateInitialRefundUnitTest {
//    @Mock
//    private RefundRepository refundRepository;
//    @Mock
//    private PaymentRepository paymentRepository;
//    @Mock
//    private MockPaymentGateway paymentGateway;
//
//    private RefundPayService refundPayService;
//    private Clock clock = Clock.fixed(
//            Instant.parse("2026-11-14T00:10:00Z"),
//            ZoneOffset.UTC
//    );
//
//    @BeforeEach
//    void setUp(){
//        refundPayService = new RefundPayService(refundRepository,
//                paymentRepository, paymentGateway, clock);
//    }
//
//    //happy flow
//    @Test
//    public void createInitialRefundHappyFlow(){
//        Integer paymentId = 6001;
//        CreateRefundDto dto = new CreateRefundDto();
//        dto.setPaymentId(paymentId);
//        dto.setAmount(BigDecimal.valueOf(120));
//
//        Payment payment = new Payment(paymentId);
//        payment.setStatus(PaymentStatus.SUCCESS);
//
//        given(paymentRepository.findById(paymentId))
//                .willReturn(Optional.of(payment));
//        given(refundRepository.findByPaymentId(paymentId))
//                .willReturn(Optional.empty());
//
//        when(refundRepository.save(any(Refund.class)))
//                .thenAnswer(invocation -> {
//                    Refund refund = invocation.getArgument(0);
//                    refund.setRefundId(8001);
//                    return refund;
//                });
//
//        //act
//        Integer refundId = refundPayService.createRefund(dto);
//
//        //assert
//        assertEquals(8001, refundId);
//
//        verify(paymentRepository).findById(paymentId);
//        verify(refundRepository).findByPaymentId(paymentId);
//        verify(refundRepository).save(any(Refund.class));
//    }
//
//    //status != SUCCESS
//    @Test
//    public void paymentStatusIsNotSuccessTest(){
//        Integer paymentId = 6001;
//        CreateRefundDto dto = new CreateRefundDto();
//        dto.setPaymentId(paymentId);
//        dto.setAmount(BigDecimal.valueOf(120));
//
//        Payment payment = new Payment(paymentId);
//        payment.setStatus(PaymentStatus.PENDING); //or FAILED
//
//        given(paymentRepository.findById(paymentId))
//                .willReturn(Optional.of(payment));
//
//        //act
//        assertThrows(RefundException.class,
//                () -> refundPayService.createRefund(dto));
//
//        verify(paymentRepository).findById(paymentId);
//        verify(refundRepository, never()).findByPaymentId(paymentId);
//        verify(refundRepository, never()).save(any(Refund.class));
//    }
//
//    //refund exists already and return without save
//    @Test
//    public void refundExitsAlreadyAndReturnRefundId(){
//        Integer paymentId = 6001;
//        CreateRefundDto dto = new CreateRefundDto();
//        dto.setPaymentId(paymentId);
//        dto.setAmount(BigDecimal.valueOf(120));
//
//        Payment payment = new Payment(paymentId);
//        payment.setStatus(PaymentStatus.SUCCESS);
//
//        Refund refund = new Refund(8001);
//        refund.setPaymentId(paymentId);
//
//        given(paymentRepository.findById(paymentId))
//                .willReturn(Optional.of(payment));
//        given(refundRepository.findByPaymentId(paymentId))
//                .willReturn(Optional.of(refund));
//
//        //act
//        Integer refundId = refundPayService.createRefund(dto);
//
//        //assert
//        assertEquals(8001, refundId);
//
//        verify(paymentRepository).findById(paymentId);
//        verify(refundRepository).findByPaymentId(paymentId);
//        verify(refundRepository, never()).save(any(Refund.class));
//    }
//
//    //payment not found
//    @Test
//    public void paymentNotFoundTest(){
//        Integer paymentId = 6001;
//        CreateRefundDto dto = new CreateRefundDto();
//        dto.setPaymentId(paymentId);
//        dto.setAmount(BigDecimal.valueOf(120));
//
//        given(paymentRepository.findById(paymentId))
//                .willReturn(Optional.empty());
//
//        //act
//        assertThrows(PaymentNotFoundException.class,
//                () -> refundPayService.createRefund(dto));
//
//        verify(paymentRepository).findById(paymentId);
//        verify(refundRepository, never()).findByPaymentId(paymentId);
//        verify(refundRepository, never()).save(any(Refund.class));
//    }
//
//    //null or invalid paymentId
//    @Test
//    public void nullPaymentIdTest(){
//        CreateRefundDto dto = new CreateRefundDto();
//        dto.setAmount(BigDecimal.valueOf(120));
//
//        assertThrows(IllegalOrNullArgumentException.class,
//                () -> refundPayService.createRefund(dto));
//
//        verify(paymentRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).findByPaymentId(anyInt());
//        verify(refundRepository, never()).save(any(Refund.class));
//    }
//
//    @Test
//    public void invalidPaymentIdTest(){
//        CreateRefundDto dto = new CreateRefundDto();
//        dto.setPaymentId(5999);
//        dto.setAmount(BigDecimal.valueOf(120));
//
//        assertThrows(IllegalOrNullArgumentException.class,
//                () -> refundPayService.createRefund(dto));
//
//        verify(paymentRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).findByPaymentId(anyInt());
//        verify(refundRepository, never()).save(any(Refund.class));
//    }
//
//    //null-zero-negative amount
//    @Test
//    public void nullRefundAmountTest(){
//        CreateRefundDto dto = new CreateRefundDto();
//        dto.setPaymentId(6001);
//
//        assertThrows(RefundException.class,
//                () -> refundPayService.createRefund(dto));
//
//        verify(paymentRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).findByPaymentId(anyInt());
//        verify(refundRepository, never()).save(any(Refund.class));
//    }
//
//    @Test
//    public void zeroRefundAmountTest(){
//        CreateRefundDto dto = new CreateRefundDto();
//        dto.setPaymentId(6001);
//        dto.setAmount(BigDecimal.ZERO);
//
//        assertThrows(RefundException.class,
//                () -> refundPayService.createRefund(dto));
//
//        verify(paymentRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).findByPaymentId(anyInt());
//        verify(refundRepository, never()).save(any(Refund.class));
//    }
//
//    @Test
//    public void negativeRefundAmountTest(){
//        CreateRefundDto dto = new CreateRefundDto();
//        dto.setPaymentId(6001);
//        dto.setAmount(BigDecimal.valueOf(-110));
//
//        assertThrows(RefundException.class,
//                () -> refundPayService.createRefund(dto));
//
//        verify(paymentRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).findByPaymentId(anyInt());
//        verify(refundRepository, never()).save(any(Refund.class));
//    }
//
//    //null dto
//    @Test
//    public void nullInputDtoClassTest(){
//        assertThrows(RefundException.class,
//                () -> refundPayService.createRefund(null));
//
//        verify(paymentRepository, never()).findById(anyInt());
//        verify(refundRepository, never()).findByPaymentId(anyInt());
//        verify(refundRepository, never()).save(any(Refund.class));
//    }
//}
