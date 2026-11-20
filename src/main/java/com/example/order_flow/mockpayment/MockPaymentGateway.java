package com.example.order_flow.mockpayment;
import com.example.order_flow.dto.payment.*;
import com.example.order_flow.dto.refund.RefundGatewayResultDto;
import com.example.order_flow.dto.refund.RefundGatewayStatus;
import com.example.order_flow.exceptions.PayGatewayExceptions;
import com.example.order_flow.exceptions.RefundException;
import com.example.order_flow.properties.MockGatewayProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MockPaymentGateway
{
    private final MockGatewayProperties gatewayConfiguration;

    private final Map<String, MockBankAccount> accounts
            = new ConcurrentHashMap<>();

    private final Map<String, MockPaymentTransactions> paymentTransactions =
            new ConcurrentHashMap<>();

    private final Map<String, MockRefundTransactions> refundTransactions =
            new ConcurrentHashMap<>();

    private final Clock clock;

    @Autowired
    public MockPaymentGateway(MockGatewayProperties gatewayConfiguration,
                              Clock clock)
    {
        initializeAccounts();
        this.gatewayConfiguration = gatewayConfiguration;
        this.clock = clock;
    }


    //payment
    public PaymentGatewayResultDto payment(String cardNumber, BigDecimal amount)
    {
        String transactionReference;
        LocalDateTime createdAt;
        if (!gatewayConfiguration.isPaymentEnabled())
            throw new PayGatewayExceptions("Payment gateway is disable!");

        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new PayGatewayExceptions("amount is invalid!");

        MockBankAccount account = accounts.get(cardNumber);

        if(account == null) {
            transactionReference = "PAYMENT-FAILED-" + UUID.randomUUID();
            createdAt = LocalDateTime.now(clock);
            paymentTransactions.put(transactionReference, new MockPaymentTransactions(null,
                    null, amount, transactionReference, createdAt,
                    TransactionType.PAYMENT, TransactionStatus.FAILED, cardNumber));

            return createPayResult(transactionReference, PaymentGatewayStatus.FAILED,
                    null, createdAt, amount);
        }

        if (!account.isEnabled()) {
            transactionReference = "PAYMENT-FAILED-" + UUID.randomUUID();
            createdAt = LocalDateTime.now(clock);
            paymentTransactions.put(transactionReference, new MockPaymentTransactions(account.getAccountId(),
                    account.getCostumerId(), amount, transactionReference, createdAt,
                    TransactionType.PAYMENT, TransactionStatus.FAILED, cardNumber));

            return createPayResult(transactionReference, PaymentGatewayStatus.FAILED,
                    account.getCardNumber(), createdAt, amount);
        }

        //not enough amount
        if (account.getBalance().compareTo(amount) < 0) {
            transactionReference = "PAYMENT-FAILED-" + UUID.randomUUID();
            createdAt = LocalDateTime.now(clock);
            paymentTransactions.put(transactionReference, new MockPaymentTransactions(account.getAccountId(),
                    account.getCostumerId(), amount, transactionReference, createdAt,
                    TransactionType.PAYMENT, TransactionStatus.FAILED, cardNumber));

            return createPayResult(transactionReference, PaymentGatewayStatus.FAILED,
                    account.getCardNumber(), createdAt, amount);
        }

        account.setBalance(account.getBalance().subtract(amount));
        createdAt = LocalDateTime.now(clock);
        transactionReference = "PAYMENT-SUCCESS-" + UUID.randomUUID();
        paymentTransactions.put(transactionReference, new MockPaymentTransactions(account.getAccountId(),
                account.getCostumerId(), amount, transactionReference, createdAt,
                TransactionType.PAYMENT, TransactionStatus.SUCCESS, cardNumber));

        return createPayResult(transactionReference, PaymentGatewayStatus.SUCCESS,
                account.getCardNumber(), createdAt, amount);
    }

    //refund
    public RefundGatewayResultDto refund(String paymentTransactionReference)
    {
        LocalDateTime createdAt;
        String refundReference;

        if (!gatewayConfiguration.isRefundEnabled())
            throw new PayGatewayExceptions("Payment gateway is disable!");

        if(paymentTransactionReference == null || paymentTransactionReference.isBlank())
            throw new PayGatewayExceptions("Transaction can't be empty to refund!");

        MockPaymentTransactions payTransaction = paymentTransactions.get(paymentTransactionReference);
        if(payTransaction == null)
            throw new RefundException("Can't find transaction for this reference!");

        //account exist
        if(payTransaction.getCardNumber() == null || payTransaction.getCardNumber().isBlank())
            throw new RefundException("Card number is null!");

        MockBankAccount account = accounts.get(payTransaction.getCardNumber());
        if (account == null)
        {
            createdAt = LocalDateTime.now(clock);
            refundReference = "REFUND-FAILED-" + UUID.randomUUID();
            refundTransactions.put(refundReference, new MockRefundTransactions(null,
                    null, payTransaction.getAmount(), paymentTransactionReference,
                    refundReference, createdAt, TransactionType.REFUND, TransactionStatus.FAILED));

            return createRefundResult(refundReference, RefundGatewayStatus.FAILED,
                    null, createdAt, payTransaction.getAmount());
        }

        //repetitive refund for a successful payment
        boolean alreadyRefund = refundTransactions.values().stream()
                .anyMatch(refund ->
                        refund.getPaymentTransactionReference().equals(paymentTransactionReference)
                                && refund.getTransactionStatus() == TransactionStatus.SUCCESS);
        if(alreadyRefund){
            createdAt = LocalDateTime.now(clock);
            refundReference = "REFUND-FAILED-" + UUID.randomUUID();
            refundTransactions.put(refundReference, new MockRefundTransactions(
                    payTransaction.getAccountId(),
                    payTransaction.getCostumerId(), payTransaction.getAmount(),
                    paymentTransactionReference,refundReference,
                    createdAt, TransactionType.REFUND, TransactionStatus.FAILED));

            return createRefundResult(refundReference, RefundGatewayStatus.FAILED,
                    payTransaction.getCardNumber(), createdAt, payTransaction.getAmount());
        }

        //transaction is belong to this cardNumber
        if (!payTransaction.getAccountId().equals(account.getAccountId()))
        {
            createdAt = LocalDateTime.now(clock);
            refundReference = "REFUND-FAILED-" + UUID.randomUUID();
            refundTransactions.put(refundReference, new MockRefundTransactions(
                    payTransaction.getAccountId(),
                    payTransaction.getCostumerId(), payTransaction.getAmount(),
                    paymentTransactionReference,refundReference,
                    createdAt, TransactionType.REFUND, TransactionStatus.FAILED));

            return createRefundResult(refundReference, RefundGatewayStatus.FAILED,
                    payTransaction.getCardNumber(), createdAt, payTransaction.getAmount());
        }


        if(payTransaction.getTransactionStatus() != TransactionStatus.SUCCESS
                || payTransaction.getTransactionType() != TransactionType.PAYMENT)
        {
            createdAt = LocalDateTime.now(clock);
            refundReference = "REFUND-FAILED-" + UUID.randomUUID();
            refundTransactions.put(refundReference, new MockRefundTransactions(
                    payTransaction.getAccountId(),
                    payTransaction.getCostumerId(), payTransaction.getAmount(),
                    paymentTransactionReference,refundReference,
                    createdAt, TransactionType.REFUND, TransactionStatus.FAILED));

            return createRefundResult(refundReference, RefundGatewayStatus.FAILED,
                    payTransaction.getCardNumber(), createdAt, payTransaction.getAmount());
        }

        if (payTransaction.getAmount().compareTo(BigDecimal.ZERO) <= 0)
        {
            createdAt = LocalDateTime.now(clock);
            refundReference = "REFUND-FAILED-" + UUID.randomUUID();
            refundTransactions.put(refundReference, new MockRefundTransactions(
                    payTransaction.getAccountId(),
                    payTransaction.getCostumerId(), payTransaction.getAmount(),
                    paymentTransactionReference,refundReference,
                    createdAt, TransactionType.REFUND, TransactionStatus.FAILED));

            return createRefundResult(refundReference, RefundGatewayStatus.FAILED,
                    payTransaction.getCardNumber(), createdAt, payTransaction.getAmount());
        }

        account.setBalance(account.getBalance().add(payTransaction.getAmount()));

        createdAt = LocalDateTime.now(clock);
        refundReference = "REFUND-SUCCESS-" + UUID.randomUUID();

        refundTransactions.put(refundReference, new MockRefundTransactions(
                payTransaction.getAccountId(),
                payTransaction.getCostumerId(), payTransaction.getAmount(),
                paymentTransactionReference,refundReference,
                createdAt, TransactionType.REFUND, TransactionStatus.SUCCESS));

        return createRefundResult(refundReference, RefundGatewayStatus.SUCCESS,
                payTransaction.getCardNumber(), createdAt, payTransaction.getAmount());
    }

    //get transaction by reference
    public MockPaymentTransactions getTransactionByReference(String reference){
        return paymentTransactions.get(reference);
    }

    //get all transactions
    public Map<String, MockPaymentTransactions> getPaymentTransactions() {
        return paymentTransactions;
    }

    public Map<String , MockRefundTransactions> getRefundTransactions(){
        return refundTransactions;
    }

    //get accounts
    public Map<String, MockBankAccount> getAccounts(){
        return accounts;
    }

    //method for loading accounts
    private void initializeAccounts()
    {
        MockBankAccount a1 = new MockBankAccount("190231", "10020",
                "726-901-115", BigDecimal.valueOf(340), true);

        MockBankAccount a2 = new MockBankAccount("180222", "10241",
                "816-920-215", BigDecimal.valueOf(260), true);

        MockBankAccount a3 = new MockBankAccount("170213", "10352",
                "906-903-785", BigDecimal.valueOf(310), false);

        accounts.put("726-901-115", a1);
        accounts.put("816-920-215", a2);
        accounts.put("906-903-785", a3);
    }

    private PaymentGatewayResultDto createPayResult(String transactionReference,
                                                    PaymentGatewayStatus status,
                                                    String cardNumber, LocalDateTime createdAt,
                                                    BigDecimal amount)
    {
        PaymentGatewayResultDto resultDto = new PaymentGatewayResultDto();
        resultDto.setTransactionReference(transactionReference);
        resultDto.setPaymentStatus(status);
        resultDto.setCardNumber(cardNumber);
        resultDto.setCreatedAt(createdAt);
        resultDto.setAmount(amount);

        return resultDto;
    }

    private RefundGatewayResultDto createRefundResult(String transactionReference,
                                                      RefundGatewayStatus status,
                                                      String cardNumber, LocalDateTime createdAt,
                                                      BigDecimal amount)
    {
        RefundGatewayResultDto resultDto = new RefundGatewayResultDto();
        resultDto.setTransactionReference(transactionReference);
        resultDto.setPaymentStatus(status);
        resultDto.setCardNumber(cardNumber);
        resultDto.setCreatedAt(createdAt);
        resultDto.setAmount(amount);

        return resultDto;
    }
}
