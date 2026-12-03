package com.example.order_flow.repository.gateway;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import com.example.order_flow.entity.gateway.MockRefundTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.Optional;

@Repository
public class RefundGatewayRepository {
    private final JdbcTemplate jdbc;

    @Autowired
    public RefundGatewayRepository(
            @Qualifier("mockGatewayJdbcTemplate") JdbcTemplate jdbc)
    {
        this.jdbc = jdbc;
    }

    public int saveRefundTransaction(MockRefundTransaction transaction){
        String sql = """
                INSERT INTO mock_refund_transaction
                (transaction_reference, payment_reference, account_id, amount,
                refund_status, transaction_type, created_at)
                VALUES (?,?,?,?,?,?,?)
                """;

        return jdbc.update(sql,
                transaction.getRefundTransactionReference(),
                transaction.getPaymentTransactionReference(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getTransactionStatus().name(),
                transaction.getTransactionType().name(),
                Timestamp.valueOf(transaction.getCreatedAt()));
    }

    public Optional<MockRefundTransaction> findByRefundReference(String reference)
    {
        String sql = """
                SELECT * FROM mock_refund_transaction
                WHERE transaction_reference = ?
                """;

        RowMapper<MockRefundTransaction> rowMapper = (r, i) -> {
            MockRefundTransaction t = new MockRefundTransaction();
            t.setRefundTransactionReference(r.getString("transaction_reference"));
            t.setPaymentTransactionReference(r.getString("payment_reference"));
            t.setAccountId(r.getInt("account_id"));
            t.setAmount(r.getBigDecimal("amount"));
            t.setTransactionStatus(TransactionStatus.valueOf(r.getString("refund_status")));
            t.setTransactionType(TransactionType.valueOf(r.getString("transaction_type")));
            t.setCreatedAt(r.getTimestamp("created_at").toLocalDateTime());
            return t;
        };

        return jdbc.query(sql, rowMapper, reference).stream().findFirst();
    }

    public boolean exitSuccessfulRefund(String paymentReference){
        String sql = """
                     SELECT EXISTS(
                         SELECT 1
                         FROM mock_refund_transaction
                         WHERE payment_reference = ?
                         AND refund_status = 'SUCCESS'
                     )
                     """;

        Boolean result = jdbc.queryForObject(sql, Boolean.class, paymentReference);
        return Boolean.TRUE.equals(result);
    }
}
