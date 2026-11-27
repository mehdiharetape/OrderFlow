package com.example.order_flow.scheduler;

import com.example.order_flow.entity.Refund;
import com.example.order_flow.repository.RefundRepository;
import com.example.order_flow.service.RefundPayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Component
public class RetryRefundScheduler {
    private static final Logger log
            = LoggerFactory.getLogger(RetryRefundScheduler.class);

    private final RefundRepository refundRepository;
    private final RefundPayService refundPayService;

    @Autowired()
    public RetryRefundScheduler(RefundRepository refundRepository,
                                RefundPayService refundPayService)
    {
        this.refundRepository = refundRepository;
        this.refundPayService = refundPayService;
    }

    //@Scheduled(fixedDelay = 600000)
    public void retryForRefund()
    {
        List<Integer> retryableRefunds = refundRepository.findAllRetryableRefunds();

        if (retryableRefunds.isEmpty())
            return;

        for (Integer refundId : retryableRefunds){
            try {
                refundPayService.retryRefund(refundId);
            }
            catch (Exception ex){
                log.error("Retry refund failed for refund with id : {}", refundId, ex);
            }
        }
    }
}
