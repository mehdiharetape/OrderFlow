package com.example.order_flow.repository.gateway;

import com.example.order_flow.entity.gateway.MockBankAccount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public class BankAccountRepository {
    private final JdbcTemplate jdbc;

    @Autowired
    public BankAccountRepository(
            @Qualifier("mockGatewayJdbcTemplate") JdbcTemplate jdbc)
    {
        this.jdbc = jdbc;
    }

    public Optional<MockBankAccount> findByCardNumber(String cardNumber){
        String sql = """
                SELECT * FROM mock_bank_account 
                WHERE card_number=?
                """;

        return jdbc.query(sql, accountRowMapper(), cardNumber)
                .stream().findFirst();
    }

    public Optional<MockBankAccount> findByAccountId(Integer accountId){
        String sql = """
                SELECT * FROM mock_bank_account 
                WHERE account_id=?
                """;

        return jdbc.query(sql, accountRowMapper(), accountId)
                .stream().findFirst();
    }

    //increase balance
    public int increaseBalance(Integer accountId, BigDecimal amount){
        String sql = """
                UPDATE mock_bank_account
                SET balance = balance + ?
                WHERE account_id = ?
                AND enable = TRUE
                """;

        return jdbc.update(sql, amount, accountId);
    }

    //decrease balance
    public int decreaseBalance(Integer accountId, BigDecimal amount){
        String sql = """
                UPDATE mock_bank_account
                SET balance = balance - ?
                WHERE account_id = ?
                AND enable = TRUE
                AND balance >= ?
                """;

        return jdbc.update(sql, amount, accountId, amount);
    }

    //mapper
    private RowMapper<MockBankAccount> accountRowMapper()
    {
        return  (r, i) ->{
            MockBankAccount ba = new MockBankAccount();
            ba.setAccountId(r.getInt("account_id"));
            ba.setCardNumber(r.getString("card_number"));
            ba.setCustomerId(r.getInt("customer_id"));
            ba.setBalance(r.getBigDecimal("balance"));
            ba.setEnabled(r.getBoolean("enable"));

            return ba;
        };
    }
}
