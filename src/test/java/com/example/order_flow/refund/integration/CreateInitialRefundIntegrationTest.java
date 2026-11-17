package com.example.order_flow.refund.integration;

import com.example.order_flow.dto.refund.CreateRefundDto;
import com.example.order_flow.entity.Payment;
import com.example.order_flow.entity.Refund;
import com.example.order_flow.entity.enums.RefundStatus;
import com.example.order_flow.exceptions.PaymentNotFoundException;
import com.example.order_flow.exceptions.RefundException;
import com.example.order_flow.repository.RefundRepository;
import com.example.order_flow.service.RefundPayService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CreateInitialRefundIntegrationTest {
    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private RefundPayService refundPayService;

    //@Test
    public void createInitialRefundHappyFlow(){
        CreateRefundDto dto = new CreateRefundDto();
        dto.setPaymentId(6000);
        dto.setAmount(BigDecimal.valueOf(100));

        Integer refundId = refundPayService.createRefund(dto);
        Optional<Refund> refund = refundRepository.findById(refundId);

        assertEquals(refundId, refund.get().getRefundId());
        assertEquals(RefundStatus.PENDING, refund.get().getStatus());
        assertEquals(0, BigDecimal.valueOf(100)
                .compareTo(refund.get().getAmount()));
        assertNull(refund.get().getRefundAt());
        assertNull(refund.get().getRefundReference());
        assertEquals(0, refund.get().getAttemptCount());
    }

    //payment status != SUCCESS
    @Test
    public void paymentStatusNotSuccessForRefund(){
        CreateRefundDto dto = new CreateRefundDto();
        dto.setPaymentId(6001);
        dto.setAmount(BigDecimal.valueOf(120));

        assertThrows(RefundException.class,
                () -> refundPayService.createRefund(dto));
    }

    //payment not found
    @Test
    public void paymentNotFound(){
        CreateRefundDto dto = new CreateRefundDto();
        dto.setPaymentId(6100);
        dto.setAmount(BigDecimal.valueOf(100));

        assertThrows(PaymentNotFoundException.class,
                () -> refundPayService.createRefund(dto));
    }

    //refund exists already for this payment
    @Test
    public void refundExistsAlreadyForThisPayment(){
        Integer refundId = 8007;
        CreateRefundDto dto = new CreateRefundDto();
        dto.setPaymentId(6000);
        dto.setAmount(BigDecimal.valueOf(100));

        Integer result = refundPayService.createRefund(dto);
        Optional<Refund> refund = refundRepository.findById(refundId);

        assertEquals(refundId, result);
        assertEquals(refundId, refund.get().getRefundId());
        assertEquals(RefundStatus.PENDING, refund.get().getStatus());
        assertEquals(0, BigDecimal.valueOf(100)
                .compareTo(refund.get().getAmount()));
        assertNull(refund.get().getRefundAt());
        assertNull(refund.get().getRefundReference());
        assertEquals(0, refund.get().getAttemptCount());
    }
}
