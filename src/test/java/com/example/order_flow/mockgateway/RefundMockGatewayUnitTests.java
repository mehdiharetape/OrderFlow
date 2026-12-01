//package com.example.order_flow.mockgateway;
//
//import com.example.order_flow.dto.payment.TransactionStatus;
//import com.example.order_flow.dto.payment.TransactionType;
//import com.example.order_flow.dto.refund.RefundGatewayResultDto;
//import com.example.order_flow.dto.refund.RefundGatewayStatus;
//import com.example.order_flow.exceptions.PayGatewayExceptions;
//import com.example.order_flow.exceptions.RefundException;
//import com.example.order_flow.entity.gateway.MockBankAccount;
//import com.example.order_flow.entity.gateway.MockRefundTransaction;
//import com.example.order_flow.properties.MockGatewayProperties;
//import com.example.order_flow.repository.gateway.BankAccountRepository;
//import com.example.order_flow.repository.gateway.PaymentRepository;
//import com.example.order_flow.repository.gateway.RefundRepository;
//import com.example.order_flow.service.gateway.PaymentGatewayService;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.math.BigDecimal;
//import java.time.Clock;
//import java.time.Instant;
//import java.time.ZoneOffset;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@ExtendWith(MockitoExtension.class)
//public class RefundMockGatewayUnitTests
//{
//    @Mock
//    private RefundRepository refundRepository;
//    @Mock
//    private PaymentRepository paymentRepository;
//    @Mock
//    private BankAccountRepository bankAccountRepository;
//
//    private final MockGatewayProperties gatewayProperties
//            = new MockGatewayProperties();
//
//    private final Clock clock = Clock.fixed(
//            Instant.parse("2026-11-22T12:30:00Z"),
//            ZoneOffset.UTC
//    );
//
//    private final PaymentGatewayService paymentGateway
//            = new PaymentGatewayService(bankAccountRepository
//            ,paymentRepository,refundRepository ,gatewayProperties, clock);
//
//    //happy flow
//    @Test
//    public void refundHappyFlow(){
//        gatewayProperties.setRefundEnabled(true);
//        String cardNumber = "726-901-115";
//        MockBankAccount account = new MockBankAccount();
//        account.setAccountId(1003);
//        account.setCustomerId(2003);
//        account.setEnabled(true);
//        account.setBalance(BigDecimal.valueOf(250));
//        account.setCardNumber(cardNumber);
//
//        BigDecimal balanceBeforeRefund = account.getBalance();
//
//        RefundGatewayResultDto result =
//                paymentGateway.refund("PAYMENT-SUCCESS-4050");
//
//        MockRefundTransaction transactions = paymentGateway
//                .getRefundTransactions().get(result.getTransactionReference());
//
//
//        BigDecimal balanceAfterRefund = account.getBalance();
//
//        assertEquals(account.getAccountId(), transactions.getAccountId());
//        assertEquals(balanceAfterRefund , balanceBeforeRefund.add(transactions.getAmount()));
//
//        //result
//        assertTrue(result.getTransactionReference().contains("REFUND-SUCCESS-"));
//        assertEquals(RefundGatewayStatus.SUCCESS, result.getRefundGatewayStatus());
//        assertEquals(BigDecimal.valueOf(60), result.getAmount());
//        assertEquals(cardNumber, result.getCardNumber());
//
//        //transaction
//        assertTrue(transactions.getRefundTransactionReference().contains("REFUND-SUCCESS-"));
//        assertEquals("190231",transactions.getAccountId());
//        assertEquals("10020" ,transactions.getCostumerId());
//        assertEquals(BigDecimal.valueOf(60), transactions.getAmount());
//        assertEquals("PAYMENT-SUCCESS-4050", transactions.getPaymentTransactionReference());
//        assertEquals(TransactionType.REFUND, transactions.getTransactionType());
//        assertEquals(TransactionStatus.SUCCESS, transactions.getTransactionStatus());
//    }
//
//    //account not exists for this card number
//    @Test
//    public void accountNotFoundForThisCardNumber(){
//        gatewayProperties.setRefundEnabled(true);
//
//        RefundGatewayResultDto result =
//                paymentGateway.refund("PAYMENT-SUCCESS-100111");
//
//        MockRefundTransaction transactions = paymentGateway
//                .getRefundTransactions().get(result.getTransactionReference());
//
//        //result
//        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
//        assertNull(result.getCardNumber());
//        assertEquals(BigDecimal.valueOf(100), result.getAmount());
//
//        //transaction
//        assertTrue(transactions.getRefundTransactionReference().contains("REFUND-FAILED-"));
//        assertNull(transactions.getAccountId());
//        assertNull(transactions.getCostumerId());
//        assertEquals(BigDecimal.valueOf(100), transactions.getAmount());
//        assertEquals("PAYMENT-SUCCESS-100111", transactions.getPaymentTransactionReference());
//        assertEquals(TransactionType.REFUND, transactions.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transactions.getTransactionStatus());
//    }
//
//    //refund exists for payment
//    @Test
//    public void refundExistsForThisPaymentTransaction(){
//        gatewayProperties.setRefundEnabled(true);
//
//        RefundGatewayResultDto result =
//                paymentGateway.refund("PAYMENT-SUCCESS-2222050");
//
//        MockRefundTransaction transactions = paymentGateway
//                .getRefundTransactions().get(result.getTransactionReference());
//
//        //result
//        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
//        assertEquals(BigDecimal.valueOf(90), result.getAmount());
//        assertEquals("906-903-785", result.getCardNumber());
//
//        //transaction
//        assertTrue(transactions.getRefundTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals("170213",transactions.getAccountId());
//        assertEquals("10352" ,transactions.getCostumerId());
//        assertEquals(BigDecimal.valueOf(90), transactions.getAmount());
//        assertEquals("PAYMENT-SUCCESS-2222050", transactions.getPaymentTransactionReference());
//        assertEquals(TransactionType.REFUND, transactions.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transactions.getTransactionStatus());
//    }
//
//    //transaction is not fo this card number
//    @Test
//    public void transactionNotBelongToCardNumber(){
//        gatewayProperties.setRefundEnabled(true);
//
//        RefundGatewayResultDto result =
//                paymentGateway.refund("PAYMENT-SUCCESS-666050");
//
//        MockRefundTransaction transactions = paymentGateway
//                .getRefundTransactions().get(result.getTransactionReference());
//
//        MockBankAccount account = paymentGateway.getAccounts().get(result.getCardNumber());
//
//        assertNotEquals(account.getAccountId(), transactions.getAccountId());
//
//        //result
//        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
//        assertEquals(BigDecimal.valueOf(110), result.getAmount());
//        assertEquals("906-903-785", result.getCardNumber());
//
//        //transaction
//        assertTrue(transactions.getRefundTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals("101120",transactions.getAccountId());
//        assertEquals("20306" ,transactions.getCostumerId());
//        assertEquals(BigDecimal.valueOf(110), transactions.getAmount());
//        assertEquals("PAYMENT-SUCCESS-666050", transactions.getPaymentTransactionReference());
//        assertEquals(TransactionType.REFUND, transactions.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transactions.getTransactionStatus());
//    }
//
//    //status != success | type != payment
//    @Test
//    public void paymentToRefundIsFailed(){
//        gatewayProperties.setRefundEnabled(true);
//
//        RefundGatewayResultDto result =
//                paymentGateway.refund("PAYMENT-FAIL-90200");
//
//        MockRefundTransaction transactions = paymentGateway
//                .getRefundTransactions().get(result.getTransactionReference());
//
//        //result
//        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
//        assertEquals(BigDecimal.valueOf(75), result.getAmount());
//        assertEquals("816-920-215", result.getCardNumber());
//
//        //transaction
//        assertTrue(transactions.getRefundTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals("180222",transactions.getAccountId());
//        assertEquals("10241" ,transactions.getCostumerId());
//        assertEquals(BigDecimal.valueOf(75), transactions.getAmount());
//        assertEquals("PAYMENT-FAIL-90200", transactions.getPaymentTransactionReference());
//        assertEquals(TransactionType.REFUND, transactions.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transactions.getTransactionStatus());
//    }
//
//    @Test
//    public void transactionTypeToRefundIsRefund(){
//        gatewayProperties.setRefundEnabled(true);
//
//        RefundGatewayResultDto result =
//                paymentGateway.refund("REFUND-SUCCESS-6070");
//
//        MockRefundTransaction transactions = paymentGateway
//                .getRefundTransactions().get(result.getTransactionReference());
//
//        //result
//        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
//        assertEquals(BigDecimal.valueOf(80), result.getAmount());
//        assertEquals("816-920-215", result.getCardNumber());
//
//        //transaction
//        assertTrue(transactions.getRefundTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals("180222",transactions.getAccountId());
//        assertEquals("10241" ,transactions.getCostumerId());
//        assertEquals(BigDecimal.valueOf(80), transactions.getAmount());
//        assertEquals("REFUND-SUCCESS-6070", transactions.getPaymentTransactionReference());
//        assertEquals(TransactionType.REFUND, transactions.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transactions.getTransactionStatus());
//    }
//
//    //zero or negative amount
//    @Test
//    public void zeroRefundAmount(){
//        gatewayProperties.setRefundEnabled(true);
//
//        RefundGatewayResultDto result =
//                paymentGateway.refund("PAYMENT-SUCCESS-45");
//
//        MockRefundTransaction transactions = paymentGateway
//                .getRefundTransactions().get(result.getTransactionReference());
//
//        //result
//        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
//        assertEquals(BigDecimal.valueOf(0), result.getAmount());
//        assertEquals("726-901-115", result.getCardNumber());
//
//        //transaction
//        assertTrue(transactions.getRefundTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals("190231",transactions.getAccountId());
//        assertEquals("10020" ,transactions.getCostumerId());
//        assertEquals(BigDecimal.valueOf(0), transactions.getAmount());
//        assertEquals("PAYMENT-SUCCESS-45", transactions.getPaymentTransactionReference());
//        assertEquals(TransactionType.REFUND, transactions.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transactions.getTransactionStatus());
//    }
//
//    @Test
//    public void negativeRefundAmount(){
//        gatewayProperties.setRefundEnabled(true);
//
//        RefundGatewayResultDto result =
//                paymentGateway.refund("PAYMENT-SUCCESS-55");
//
//        MockRefundTransaction transactions = paymentGateway
//                .getRefundTransactions().get(result.getTransactionReference());
//
//        //result
//        assertTrue(result.getTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals(RefundGatewayStatus.FAILED, result.getRefundGatewayStatus());
//        assertEquals(BigDecimal.valueOf(-10), result.getAmount());
//        assertEquals("726-901-115", result.getCardNumber());
//
//        //transaction
//        assertTrue(transactions.getRefundTransactionReference().contains("REFUND-FAILED-"));
//        assertEquals("190231",transactions.getAccountId());
//        assertEquals("10020" ,transactions.getCostumerId());
//        assertEquals(BigDecimal.valueOf(-10), transactions.getAmount());
//        assertEquals("PAYMENT-SUCCESS-55", transactions.getPaymentTransactionReference());
//        assertEquals(TransactionType.REFUND, transactions.getTransactionType());
//        assertEquals(TransactionStatus.FAILED, transactions.getTransactionStatus());
//    }
//
//    //disable gateway
//    @Test
//    public void disableRefundGateway(){
//        gatewayProperties.setRefundEnabled(false);
//
//        assertThrows(PayGatewayExceptions.class,
//                () -> paymentGateway.refund("PAYMENT-SUCCESS-123"));
//    }
//
//    //null or blank reference
//    @Test
//    public void nullPaymentTransactionReference(){
//        gatewayProperties.setRefundEnabled(true);
//        assertThrows(PayGatewayExceptions.class,
//                () -> paymentGateway.refund(null));
//    }
//
//    @Test
//    public void blankPaymentTransactionReference(){
//        gatewayProperties.setRefundEnabled(true);
//        assertThrows(PayGatewayExceptions.class,
//                () -> paymentGateway.refund("  "));
//    }
//
//    //null transaction -> payment transaction not found
//    @Test
//    public void nullPaymentTransactionEntity(){
//        gatewayProperties.setRefundEnabled(true);
//
//        assertThrows(RefundException.class,
//                () -> paymentGateway.refund("PAYMENT-SUCCESS-123"));
//    }
//
//    //null or blank card number
//    @Test
//    public void nullCardNumberOfTransaction(){
//        gatewayProperties.setRefundEnabled(true);
//
//        RefundException ex = assertThrows(RefundException.class,
//                () -> paymentGateway.refund("PAYMENT-FAIL-90100"));
//
//        assertEquals("Card number is null!",
//                ex.getMessage());
//    }
//
//    @Test
//    public void blankCardNumberOfTransaction(){
//        gatewayProperties.setRefundEnabled(true);
//
//        RefundException ex = assertThrows(RefundException.class,
//                () -> paymentGateway.refund("PAYMENT-SUCCESS-100100"));
//
//        assertEquals("Card number is null!",
//                ex.getMessage());
//    }
//}
