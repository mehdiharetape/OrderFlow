package com.example.order_flow.entity.gateway;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Table("mock_bank_account")
@Getter
@Setter
@NoArgsConstructor
public class MockBankAccount {

    @Id
    private Integer accountId;
    private Integer customerId;
    private String cardNumber;
    private BigDecimal balance;
    private boolean enabled;

    public MockBankAccount(Integer accountId, Integer customerId,
                           String cardNumber, BigDecimal balance, boolean enabled)
    {
        this.accountId = accountId;
        this.customerId = customerId;
        this.cardNumber = cardNumber;
        this.balance = balance;
        this.enabled = enabled;
    }

}
