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
        initializePaymentTransaction();
        initializeRefundTransaction();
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

        if(payTransaction.getCardNumber() == null || payTransaction.getCardNumber().isBlank())
            throw new RefundException("Card number is null!");

        //--------------------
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

        //transaction is belong to this cardNumber?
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

    //----------------------------
    public MockPaymentTransactions getTransactionByReference(String reference){
        return paymentTransactions.get(reference);
    }

    public Map<String, MockPaymentTransactions> getPaymentTransactions() {
        return paymentTransactions;
    }

    public Map<String , MockRefundTransactions> getRefundTransactions(){
        return refundTransactions;
    }

    public Map<String, MockBankAccount> getAccounts(){
        return accounts;
    }

    //----------------------------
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
    //----------------------------
    private void initializeAccounts()
    {
        MockBankAccount a1 = new MockBankAccount("190231", "10020",
                "726-901-115", BigDecimal.valueOf(340), true);

        MockBankAccount a2 = new MockBankAccount("180222", "10241",
                "816-920-215", BigDecimal.valueOf(260), true);

        MockBankAccount a3 = new MockBankAccount("170213", "10352",
                "906-903-785", BigDecimal.valueOf(310), false);

        MockBankAccount a4 = new MockBankAccount("120888", "12112",
                "316-204-005", BigDecimal.valueOf(60), true);

        accounts.put("726-901-115", a1);
        accounts.put("816-920-215", a2);
        accounts.put("906-903-785", a3);
        accounts.put("316-204-005", a4);
    }

    private void initializePaymentTransaction()
    {
        LocalDateTime createdAt = LocalDateTime.now(clock);
        //good
        MockPaymentTransactions t1 = new MockPaymentTransactions("190231","10020",
                BigDecimal.valueOf(60), "PAYMENT-SUCCESS-4050",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.SUCCESS, "726-901-115");

        //this transaction is for integration test - success refund
        MockPaymentTransactions t12 = new MockPaymentTransactions("190231","10020",
                BigDecimal.valueOf(41.37),
                "PAYMENT-SUCCESS-03a2e3b2-7741-4a3e-95cb-5060551cae78",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.SUCCESS, "726-901-115");

        MockPaymentTransactions t14 = new MockPaymentTransactions("190231","10020",
                BigDecimal.valueOf(55.00),
                "PAYMENT-SUCCESS-43a1e3b2-3341-2a3e-11cb-0020110cae00",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.SUCCESS, "726-901-115");

        //this transaction is for integration test
//        MockPaymentTransactions t13 = new MockPaymentTransactions("190231","10020",
//                BigDecimal.valueOf(110),
//                "PAYMENT-SUCCESS-20a2e3b2-7741-1a3e-45cb-0060551cae78",
//                createdAt, TransactionType.PAYMENT,
//                TransactionStatus.SUCCESS, "726-901-115");

        //success but REFUND
        MockPaymentTransactions t2 = new MockPaymentTransactions("180222","10241",
                BigDecimal.valueOf(80), "REFUND-SUCCESS-6070",
                createdAt, TransactionType.REFUND,
                TransactionStatus.SUCCESS, "816-920-215");

        //payment but FAILED-
        MockPaymentTransactions t8 = new MockPaymentTransactions("180222","10241",
                BigDecimal.valueOf(75), "PAYMENT-FAIL-90200",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.FAILED, "816-920-215");

        MockPaymentTransactions t3 = new MockPaymentTransactions("180222","10241",
                BigDecimal.valueOf(70), "PAYMENT-FAIL-90100",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.FAILED, null);

        MockPaymentTransactions t4 = new MockPaymentTransactions("180222","10241",
                BigDecimal.valueOf(40), "PAYMENT-SUCCESS-100100",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.SUCCESS, "   ");

        //wrong card number
        MockPaymentTransactions t5 = new MockPaymentTransactions("170213","10352",
                BigDecimal.valueOf(100), "PAYMENT-SUCCESS-100111",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.SUCCESS, "444-555");

        MockPaymentTransactions t6 = new MockPaymentTransactions("170213","10352",
                BigDecimal.valueOf(90), "PAYMENT-SUCCESS-2222050",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.SUCCESS, "906-903-785");

        //transaction not belong to this card number
        MockPaymentTransactions t7 = new MockPaymentTransactions("101120","20306",
                BigDecimal.valueOf(110), "PAYMENT-SUCCESS-666050",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.SUCCESS, "906-903-785");

        //negative or null amount
        MockPaymentTransactions t10 = new MockPaymentTransactions("190231","10020",
                BigDecimal.valueOf(0), "PAYMENT-SUCCESS-45",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.SUCCESS, "726-901-115");

        MockPaymentTransactions t11 = new MockPaymentTransactions("190231","10020",
                BigDecimal.valueOf(-10), "PAYMENT-SUCCESS-55",
                createdAt, TransactionType.PAYMENT,
                TransactionStatus.SUCCESS, "726-901-115");


        paymentTransactions.put("PAYMENT-SUCCESS-4050", t1);
        paymentTransactions.put("REFUND-SUCCESS-6070", t2);
        paymentTransactions.put("PAYMENT-FAIL-90100", t3);
        paymentTransactions.put("PAYMENT-SUCCESS-100100", t4);
        paymentTransactions.put("PAYMENT-SUCCESS-100111", t5);
        paymentTransactions.put("PAYMENT-SUCCESS-2222050", t6);
        paymentTransactions.put("PAYMENT-SUCCESS-666050", t7);
        paymentTransactions.put("PAYMENT-FAIL-90200", t8);
        paymentTransactions.put("PAYMENT-SUCCESS-45", t10);
        paymentTransactions.put("PAYMENT-SUCCESS-55", t11);
        paymentTransactions.put("PAYMENT-SUCCESS-03a2e3b2-7741-4a3e-95cb-5060551cae78",
                t12);
//        paymentTransactions.put("PAYMENT-SUCCESS-20a2e3b2-7741-1a3e-45cb-0060551cae78",
//                t13);
        paymentTransactions.put("PAYMENT-SUCCESS-43a1e3b2-3341-2a3e-11cb-0020110cae00",
                t14);
    }

    private void initializeRefundTransaction(){
        LocalDateTime createdAt = LocalDateTime.now(clock);
        MockRefundTransactions r1 = new MockRefundTransactions("170213", "10352",
                BigDecimal.valueOf(90),
                "PAYMENT-SUCCESS-2222050",
                "REFUND-SUCCESS-333555",
                createdAt, TransactionType.REFUND, TransactionStatus.SUCCESS);

//        MockRefundTransactions r2 = new MockRefundTransactions("190231", "10020",
//                BigDecimal.valueOf(41.37),
//                "PAYMENT-SUCCESS-03a2e3b2-7741-4a3e-95cb-5060551cae78",
//                "REFUND-SUCCESS-e42712ce-eee7-4bff-92ce-e9f67fe394d3",
//                createdAt, TransactionType.REFUND, TransactionStatus.SUCCESS);

        refundTransactions.put("REFUND-SUCCESS-621123", r1);
//        refundTransactions.put("REFUND-SUCCESS-e42712ce-eee7-4bff-92ce-e9f67fe394d3", r2);
    }

}
