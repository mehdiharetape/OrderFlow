package com.example.order_flow.controller;

import com.example.order_flow.dto.payment.PaymentRequestDto;
import com.example.order_flow.dto.payment.ProcessPaymentResultDto;
import com.example.order_flow.service.OnlinePaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {
    private final OnlinePaymentService paymentService;

    @Autowired
    public PaymentController(OnlinePaymentService paymentService){
        this.paymentService = paymentService;
    }

    @PostMapping("/payment")
    public ResponseEntity<ProcessPaymentResultDto> initialPayment(
            @RequestBody PaymentRequestDto requestDto)
    {
        var result = paymentService.initialPayment(requestDto);
        return ResponseEntity.status(HttpStatus.OK)
                .body(result);
    }
}
