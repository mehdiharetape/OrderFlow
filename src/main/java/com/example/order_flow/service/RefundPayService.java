package com.example.order_flow.service;

import com.example.order_flow.dto.refund.CreateRefundDto;
import com.example.order_flow.dto.refund.RefundGatewayResultDto;
import com.example.order_flow.dto.refund.RefundGatewayStatus;
import com.example.order_flow.entity.Payment;
import com.example.order_flow.entity.Refund;
import com.example.order_flow.entity.enums.PaymentStatus;
import com.example.order_flow.entity.enums.RefundStatus;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.PaymentNotFoundException;
import com.example.order_flow.exceptions.RefundException;
import com.example.order_flow.mapper.RefundMapper;
import com.example.order_flow.repository.orderflow.PaymentRepository;
import com.example.order_flow.repository.orderflow.RefundRepository;
import com.example.order_flow.service.gateway.PaymentGatewayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class RefundPayService {
    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGatewayService paymentGatewayService;
    private final Clock clock;

    @Autowired
    public RefundPayService(RefundRepository refundRepository,
                            PaymentRepository paymentRepository,
                            PaymentGatewayService paymentGatewayService,
                            Clock clock){
        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.paymentGatewayService = paymentGatewayService;
        this.clock = clock;
    }

    //create **
    public Integer createRefund(CreateRefundDto dto){
        if(dto == null)
            throw new RefundException("Refund Data can't be null");

        Integer paymentId = dto.getPaymentId();

        if(paymentId == null || paymentId < 6000)
            throw new IllegalOrNullArgumentException();
        if(dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new RefundException("Amount is negative!");

        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() ->
                new PaymentNotFoundException("Payment " + paymentId + " not found to refund"));

        if(payment.getStatus() != PaymentStatus.SUCCESS)
            throw new RefundException("Can't do refund for unsuccessful payment!");

        Optional<Refund> existRefund = refundRepository.findByPaymentId(paymentId);
        if(existRefund.isPresent())
            return existRefund.get().getRefundId();

        LocalDateTime createdAt = LocalDateTime.now(clock);
        return refundRepository.save(RefundMapper.createInitialRefund(dto, createdAt))
                .getRefundId();
    }

    //refund process
    @Transactional
    public void processRefund(Integer refundId,
                              String transactionReference)
    {
        if (refundId == null || refundId < 8000)
            throw new IllegalOrNullArgumentException();

        if (transactionReference == null || transactionReference.isBlank())
            throw new IllegalOrNullArgumentException();

        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new RefundException("Refund not found"));

        if (refund.getStatus() != RefundStatus.PENDING)
            throw new RefundException("Refund is not pending");

        RefundGatewayResultDto refundResult =
                paymentGatewayService.refund(transactionReference);

        refundPaymentResult(refundId ,refundResult);
    }

    //refund pay result
    public void refundPaymentResult(Integer refundId ,RefundGatewayResultDto dto) {

        if(dto == null || refundId == null || refundId < 8000)
            throw new RefundException("Invalid refund result!");

        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new RefundException("Refund " + refundId + " Not found"));

        if (refund.getStatus() != RefundStatus.PENDING)
            throw new RefundException(
                    "Only pending refunds can receive a result!");

        int result;
        if(dto.getRefundGatewayStatus() == RefundGatewayStatus.SUCCESS)
        {
            String reference = dto.getTransactionReference();
            if (reference == null || reference.isBlank())
                throw new RefundException(
                        "Refund reference can't be empty!");
            LocalDateTime refundAt = LocalDateTime.now(clock);
            result = refundRepository.updatePendingRefundToSuccess(refundId,
                    refundAt, reference);
            if(result != 1)
                throw new RefundException("Can't update refund " + refundId + " to successful!");
        }
        else{
            result = refundRepository.updatePendingRefundToFailed(refundId, dto.getTransactionReference());
            if(result != 1)
                throw new RefundException("Can't update refund " + refundId + " to failed!");
        }
    }

    //try to refund
    @Transactional
    public void retryRefund(Integer refundId){

        if (refundId == null || refundId < 8000)
            throw new IllegalOrNullArgumentException();

        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new RefundException("Refund not found!"));

        Payment payment = paymentRepository.findById(refund.getPaymentId())
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found!"));

        if (payment.getTransactionReference() == null ||
                payment.getTransactionReference().isBlank())
            throw new RefundException("Payment transactional reference can't be empty");

        if (payment.getStatus() != PaymentStatus.SUCCESS)
            throw new RefundException("Only successful payments can be refund!");
        if (refund.getStatus() != RefundStatus.FAILED)
            throw new RefundException("Only failed refunds can be retried!");
        if (refund.getAttemptCount() >= 3)
            throw new RefundException("Attempting to refund is beyond capacity!");

        int result = refundRepository.updateFailedRefundToPending(refundId);
        if (result != 1)
            throw new RefundException("Refund could not be prepared for retry!");

        RefundGatewayResultDto refundResult =
                paymentGatewayService.refund(payment.getTransactionReference());

        refundPaymentResult(refundId ,refundResult);
    }
}
