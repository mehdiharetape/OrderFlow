package com.example.order_flow.refund.integration;

import com.example.order_flow.entity.Refund;
import com.example.order_flow.entity.enums.RefundStatus;
import com.example.order_flow.repository.orderflow.RefundRepository;
import com.example.order_flow.service.RefundPayService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doAnswer;

@SpringBootTest
public class ProcessRefundTransactionalTest {
    @MockitoSpyBean
    private RefundRepository refundRepository;
    @Autowired
    private RefundPayService refundPayService;


    @Test
    public void refundShouldRollbackWhenRefundUpdateFails(){
        doAnswer(invocation -> {
            int result = (int) invocation.callRealMethod();
            assertEquals(1, result); //ensure that update is really executed
            throw new RuntimeException("Simulated Exception!");
        }).when(refundRepository)
                .updatePendingRefundToSuccess(anyInt(), any(LocalDateTime.class), anyString());

        Integer refundId = 8014;
        String payReference = "PAYMENT-SUCCESS-43a1e3b2-3341-2a3e-11cb-0020110cae00";

        Refund refund = refundRepository.findById(refundId).orElseThrow();
        assertEquals(RefundStatus.PENDING, refund.getStatus());

        //act
        assertThrows(RuntimeException.class,
                () -> refundPayService.processRefund(refundId, payReference));

        refund = refundRepository.findById(refundId).orElseThrow();

        assertEquals(RefundStatus.PENDING, refund.getStatus());
        assertNull(refund.getRefundReference());
        assertNull(refund.getRefundAt());
        assertEquals(0, refund.getAttemptCount());
    }
}
