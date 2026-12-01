package com.example.order_flow.repository.gateway;

import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class PaymentRepository {
    private final JdbcTemplate jdbc;

    @Autowired
    public PaymentRepository(
            @Qualifier("mockGatewayJdbcTemplate") JdbcTemplate jdbc)
    {
        this.jdbc = jdbc;
    }

    public int savePaymentTransaction(MockPaymentTransaction transaction){
        String sql = """
                INSERT INTO mock_payment_transaction
                (transaction_reference, account_id, amount, transaction_status,
                tranaction_type, created_at)
                VALUES (?,?,?,?,?,?)
                """;

        return jdbc.update(sql,
                transaction.getTransactionReference(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getTransactionStatus().name(),
                transaction.getTransactionType().name(),
                Timestamp.valueOf(transaction.getCreatedAt())
                );
    }

    public Optional<MockPaymentTransaction> findByReference(String reference)
    {
        String sql = """
                SELECT * FROM mock_payment_transaction
                WHERE transaction_reference = ?
                """;

        RowMapper<MockPaymentTransaction> rowMapper = (r, i) -> {
            MockPaymentTransaction transaction = new MockPaymentTransaction();
            transaction.setTransactionReference(r.getString("transaction_reference"));
            transaction.setAccountId(r.getInt("account_id"));
            transaction.setAmount(r.getBigDecimal("amount"));
            transaction.setTransactionStatus(
                    TransactionStatus.valueOf(r.getString("transaction_status")));
            transaction.setTransactionType(
                    TransactionType.valueOf(r.getString("tranaction_type")));
            transaction.setCreatedAt(
                   r.getTimestamp("created_at").toLocalDateTime());

            return transaction;
        };

        return jdbc.query(sql, rowMapper, reference).stream().findFirst();
    }
}
