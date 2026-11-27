package com.example.order_flow.repository;

import com.example.order_flow.entity.Payment;
import com.example.order_flow.entity.enums.PaymentStatus;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PaymentRepository extends
        CrudRepository<Payment, Integer>
{
    @Modifying
    @Query("UPDATE payment SET status = 'SUCCESS', paid_at = :paidAt, " +
            "transaction_reference = :transactionReference WHERE payment_id = :paymentId" +
            "  AND status = 'PENDING'")
    int updatePendingSuccessPayment(Integer paymentId, LocalDateTime paidAt,
                              String transactionReference);

    @Modifying
    @Query("UPDATE payment SET status = 'FAIL'," +
            "transaction_reference = :transactionReference WHERE payment_id = :paymentId" +
            "  AND status = 'PENDING'")
    int updatePendingFailPayment(Integer paymentId, String transactionReference);


    @Query("SELECT amount FROM payment WHERE payment_id = :paymentId")
    BigDecimal findAmountById(Integer paymentId);
}
