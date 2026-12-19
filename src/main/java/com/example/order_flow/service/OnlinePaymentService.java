package com.example.order_flow.service;

import com.example.order_flow.dto.payment.*;
import com.example.order_flow.dto.refund.CreateRefundDto;
import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.Payment;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.PaymentStatus;
import com.example.order_flow.entity.enums.RefundStatus;
import com.example.order_flow.exceptions.*;
import com.example.order_flow.mapper.PaymentMapper;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.PaymentRepository;
import com.example.order_flow.service.gateway.PaymentGatewayService;
import com.example.order_flow.service.interfaces.PaymentService;
import com.example.order_flow.validation.OrderValidation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class OnlinePaymentService implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final RefundPayService refundPayService;
    private final PaymentGatewayService paymentGatewayService;
    private final Clock clock;

    @Autowired
    public OnlinePaymentService(PaymentRepository paymentRepository,
                                OrderRepository orderRepository,
                                RefundPayService refundPayService,
                                PaymentGatewayService paymentGatewayService,
                                Clock clock)
    {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.refundPayService = refundPayService;
        this.paymentGatewayService = paymentGatewayService;
        this.clock = clock;
    }

    //initial payment start
    //@Transactional
    public ProcessPaymentResultDto initialPayment(PaymentRequestDto requestDto)
    {
        Integer paymentId = createPayOrder(requestDto.getOrderId());

        BigDecimal paymentAmount = paymentRepository.findAmountById(paymentId);

        PaymentGatewayResultDto gatewayResult =
                paymentGatewayService.payment(requestDto.getCardNumber(), paymentAmount);


        ProcessPaymentResultDto resultDto =
                processPaymentResult(paymentId, gatewayResult);
        try {
            return resultDto;
        }
        catch (Exception ex){
            if (gatewayResult.getPaymentStatus() == PaymentGatewayStatus.SUCCESS)
            {
                CreateRefundDto dto = new CreateRefundDto();
                dto.setPaymentId(resultDto.getPaymentId());
                dto.setAmount(resultDto.getAmount());

                Integer refundId = refundPayService.createRefund(dto);
                if (refundId == null)
                    throw new RefundException("Can't create refund for uncomplete payment " +
                            resultDto.getPaymentId());
            }
            throw ex;
        }
    }

    //pay order
    @Transactional
    public Integer createPayOrder(Integer orderId)
    {
        OrderValidation.orderIdValidation(orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new PayOrderFailException("Can't pay order '" +
                    orderId + "' with status " + order.getStatus());
        }

        LocalDateTime createdAt = LocalDateTime.now(clock);
        return paymentRepository.save(PaymentMapper
                .createPrndingOrderPayment(order, createdAt)).getPaymentId();

    }

    //complete payment
    @Transactional
    public ProcessPaymentResultDto processPaymentResult(Integer paymentId,
                                                        PaymentGatewayResultDto gateWayResult)
    {
        int payResult;
        int orderResult;

        if (paymentId == null || paymentId < 6000)
            throw new IllegalOrNullArgumentException();

        if (gateWayResult == null)
            throw new PayOrderFailException("Gateway info is not complete or it's null!");

        if (gateWayResult.getPaymentStatus() == null)
            throw new PayOrderFailException("Payment status is not obvious!");

        Payment payment = paymentRepository.findById(paymentId).orElseThrow(
                () -> new PaymentNotFoundException("Payment '" + paymentId +"' not found"));
        if(payment.getStatus() != PaymentStatus.PENDING)
            throw new PayOrderFailException("Can't complete payment " + paymentId);

        Integer orderId = payment.getOrderId();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        //failed payment
        if (gateWayResult.getPaymentStatus() == PaymentGatewayStatus.FAILED)
        {
            int resultFail = paymentRepository.updatePendingFailPayment(paymentId,
                    gateWayResult.getTransactionReference());

            if (resultFail != 1)
                throw new PayOrderFailException("Payment could not be updated");

            return createProcessResult(paymentId, orderId, null, PaymentStatus.FAIL,
                    RefundStatus.NOT_REQUIRED, gateWayResult.getTransactionReference(),
                    gateWayResult.getCreatedAt(), gateWayResult.getAmount());
        }

        //----OrderStatus != PENDING_PAYMENT -> Refund
        if(order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            payResult = paymentRepository.updatePendingSuccessPayment(paymentId,
                    gateWayResult.getCreatedAt(), gateWayResult.getTransactionReference());

            if (payResult != 1)
                throw new PayOrderFailException("Payment could not be updated");

            CreateRefundDto dto = new CreateRefundDto();
            dto.setPaymentId(paymentId);
            dto.setAmount(payment.getAmount());

            Integer refundId = refundPayService.createRefund(dto);

            return createProcessResult(paymentId, orderId, refundId, PaymentStatus.SUCCESS,
                    RefundStatus.PENDING, gateWayResult.getTransactionReference(),
                    gateWayResult.getCreatedAt(), gateWayResult.getAmount());
        }

        //----order status = PENDING_PAYMENT
        payResult = paymentRepository.updatePendingSuccessPayment(paymentId,
                gateWayResult.getCreatedAt(), gateWayResult.getTransactionReference());
        orderResult = orderRepository.cancelOrder(orderId);

        if (payResult != 1)
            throw new PayOrderFailException("Payment could not be updated");
        if (orderResult != 1)
            throw new PayOrderFailException("Order could not be updated");

        return createProcessResult(paymentId, orderId, null, PaymentStatus.SUCCESS,
                RefundStatus.NOT_REQUIRED, gateWayResult.getTransactionReference(),
                gateWayResult.getCreatedAt(), gateWayResult.getAmount());
    }


    //create result for process
    private ProcessPaymentResultDto createProcessResult(Integer paymentId,
                                                        Integer orderId, Integer refundId,
                                                        PaymentStatus paymentStatus, RefundStatus refundStatus,
                                                        String transactionReference, LocalDateTime createdAt,
                                                        BigDecimal amount)
    {
        ProcessPaymentResultDto processResultDto = new ProcessPaymentResultDto();
        processResultDto.setPaymentId(paymentId);
        processResultDto.setOrderId(orderId);
        processResultDto.setRefundId(refundId);
        processResultDto.setPaymentStatus(paymentStatus);
        processResultDto.setRefundStatus(refundStatus);
        processResultDto.setTransactionReference(transactionReference);
        processResultDto.setCreatedAt(createdAt);
        processResultDto.setAmount(amount);
        return processResultDto;
    }
}
