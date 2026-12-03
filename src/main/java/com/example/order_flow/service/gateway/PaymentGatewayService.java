package com.example.order_flow.service.gateway;

import com.example.order_flow.dto.payment.PaymentGatewayResultDto;
import com.example.order_flow.dto.payment.PaymentGatewayStatus;
import com.example.order_flow.dto.payment.TransactionStatus;
import com.example.order_flow.dto.payment.TransactionType;
import com.example.order_flow.dto.refund.RefundGatewayResultDto;
import com.example.order_flow.dto.refund.RefundGatewayStatus;
import com.example.order_flow.entity.gateway.MockBankAccount;
import com.example.order_flow.entity.gateway.MockPaymentTransaction;
import com.example.order_flow.entity.gateway.MockRefundTransaction;
import com.example.order_flow.exceptions.PayGatewayExceptions;
import com.example.order_flow.properties.MockGatewayProperties;
import com.example.order_flow.repository.gateway.BankAccountRepository;
import com.example.order_flow.repository.gateway.PaymentGatewayRepository;
import com.example.order_flow.repository.gateway.RefundGatewayRepository;
import com.example.order_flow.service.interfaces.GatewayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
    public class PaymentGatewayService implements GatewayService {

        private final BankAccountRepository accountRepository;
        private final PaymentGatewayRepository paymentGatewayRepository;
        private final RefundGatewayRepository refundGatewayRepository;
        private final MockGatewayProperties gatewayConfiguration;
        private final Clock clock;

        @Autowired
        public PaymentGatewayService(BankAccountRepository accountRepository,
                                     PaymentGatewayRepository paymentGatewayRepository,
                                     RefundGatewayRepository refundGatewayRepository,
                                     MockGatewayProperties gatewayConfiguration,
                                     Clock clock)
        {
            this.accountRepository = accountRepository;
            this.paymentGatewayRepository = paymentGatewayRepository;
            this.refundGatewayRepository = refundGatewayRepository;
            this.gatewayConfiguration = gatewayConfiguration;
            this.clock = clock;
        }

        //payment-----------------
        @Override
        @Transactional("mockGatewayTransactionalManager")
        public PaymentGatewayResultDto payment(String cardNumber, BigDecimal amount)
        {
            String transactionReference;
            LocalDateTime createdAt;
            MockPaymentTransaction transaction;
            int result;

            if (!gatewayConfiguration.isPaymentEnabled())
                throw new PayGatewayExceptions("Payment gateway is disable!");

            if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
                throw new PayGatewayExceptions("amount is invalid!");

            MockBankAccount account = accountRepository.findByCardNumber(cardNumber)
                    .orElseThrow(() -> new
                            PayGatewayExceptions("Account not found for this card number!"));

            if (!account.isEnabled()) {
                transactionReference = "PAYMENT-FAILED-" + UUID.randomUUID();
                createdAt = LocalDateTime.now(clock);
                transaction = new MockPaymentTransaction(account.getAccountId(),
                        amount, transactionReference, createdAt,
                        TransactionType.PAYMENT, TransactionStatus.FAILED);
                result = paymentGatewayRepository.savePaymentTransaction(transaction);

                if (result != 1)
                    throw new PayGatewayExceptions("Can't save payment transaction");

                return createPayResult(transactionReference, PaymentGatewayStatus.FAILED,
                        account.getCardNumber(), createdAt, amount);
            }

            //not enough amount
            if (account.getBalance().compareTo(amount) < 0) {
                transactionReference = "PAYMENT-FAILED-" + UUID.randomUUID();
                createdAt = LocalDateTime.now(clock);
                transaction = new MockPaymentTransaction(account.getAccountId(),
                        amount, transactionReference, createdAt,
                        TransactionType.PAYMENT, TransactionStatus.FAILED);
                result = paymentGatewayRepository.savePaymentTransaction(transaction);
                if (result != 1)
                    throw new PayGatewayExceptions("Can't save payment transaction for" +
                            " not enough balance");

                return createPayResult(transactionReference, PaymentGatewayStatus.FAILED,
                        account.getCardNumber(), createdAt, amount);
            }

            int updated = accountRepository.decreaseBalance(account.getAccountId(),
                    amount);
            if(updated != 1)
                throw new PayGatewayExceptions("(Payment)Decrease from balance failed!");

            createdAt = LocalDateTime.now(clock);
            transactionReference = "PAYMENT-SUCCESS-" + UUID.randomUUID();
            transaction = new MockPaymentTransaction(account.getAccountId(),
                    amount, transactionReference, createdAt,
                    TransactionType.PAYMENT, TransactionStatus.SUCCESS);
            result = paymentGatewayRepository.savePaymentTransaction(transaction);
            if (result != 1)
                throw new PayGatewayExceptions("Can't save payment transaction for successful payment");

            return createPayResult(transactionReference, PaymentGatewayStatus.SUCCESS,
                    account.getCardNumber(), createdAt, amount);
        }

        //refund-----------------
        @Override
        @Transactional("mockGatewayTransactionalManager")
        public RefundGatewayResultDto refund(String paymentTransactionReference) {
            LocalDateTime createdAt;
            String refundReference;
            MockRefundTransaction transaction;
            int result;

            if (!gatewayConfiguration.isRefundEnabled())
                throw new PayGatewayExceptions("Payment gateway is disable!");

            if(paymentTransactionReference == null || paymentTransactionReference.isBlank())
                throw new PayGatewayExceptions("Transaction can't be empty to refund!");

            MockPaymentTransaction payTransaction =
                    paymentGatewayRepository.findByReference(paymentTransactionReference)
                            .orElseThrow(() ->
                                    new PayGatewayExceptions("No Transaction for this reference"));

            //--------------------
            MockBankAccount account = accountRepository
                    .findByAccountId(payTransaction.getAccountId())
                    .orElseThrow(() -> new PayGatewayExceptions("No account for this account id"));

            boolean alreadyRefund =
                    refundGatewayRepository.exitSuccessfulRefund(paymentTransactionReference);
            if(alreadyRefund){
                createdAt = LocalDateTime.now(clock);
                refundReference = "REFUND-FAILED-" + UUID.randomUUID();

                result = saveFailedRefund(account.getAccountId(), payTransaction.getAmount(),
                        paymentTransactionReference, refundReference, createdAt);
                if (result != 1)
                    throw new PayGatewayExceptions("Can't save refund transaction");

                return createRefundResult(refundReference, RefundGatewayStatus.FAILED,
                        createdAt,account.getCardNumber(), payTransaction.getAmount());
            }

            if(payTransaction.getTransactionStatus() != TransactionStatus.SUCCESS
                    || payTransaction.getTransactionType() != TransactionType.PAYMENT)
            {
                createdAt = LocalDateTime.now(clock);
                refundReference = "REFUND-FAILED-" + UUID.randomUUID();

                result = saveFailedRefund(account.getAccountId(), payTransaction.getAmount(),
                        paymentTransactionReference, refundReference, createdAt);
                if (result != 1)
                    throw new PayGatewayExceptions("Can't save refund transaction!");

                return createRefundResult(refundReference, RefundGatewayStatus.FAILED,
                        createdAt,account.getCardNumber(), payTransaction.getAmount());
            }

            if (payTransaction.getAmount().compareTo(BigDecimal.ZERO) <= 0)
            {
                createdAt = LocalDateTime.now(clock);
                refundReference = "REFUND-FAILED-" + UUID.randomUUID();
                result = saveFailedRefund(account.getAccountId(), payTransaction.getAmount(),
                        paymentTransactionReference, refundReference, createdAt);
                if (result != 1)
                    throw new PayGatewayExceptions("Can't save refund transaction.");

                return createRefundResult(refundReference, RefundGatewayStatus.FAILED,
                        createdAt, account.getCardNumber(), payTransaction.getAmount());
            }

            int updated = accountRepository.increaseBalance(account.getAccountId(),
                    payTransaction.getAmount());
            if(updated != 1)
                throw new PayGatewayExceptions("(Refund)Increase to balance failed!");

            createdAt = LocalDateTime.now(clock);
            refundReference = "REFUND-SUCCESS-" + UUID.randomUUID();

            transaction = new MockRefundTransaction(
                    payTransaction.getAccountId(), payTransaction.getAmount(),
                    paymentTransactionReference,refundReference,
                    createdAt, TransactionType.REFUND, TransactionStatus.SUCCESS);
            result = refundGatewayRepository.saveRefundTransaction(transaction);
            if (result != 1)
                throw new PayGatewayExceptions("Can't save refund transaction");

            return createRefundResult(refundReference, RefundGatewayStatus.SUCCESS,
                    createdAt,account.getCardNumber(), payTransaction.getAmount());
        }


    //--------------------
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
                                                      LocalDateTime createdAt,
                                                      String cardNumber,
                                                      BigDecimal amount)
    {
        RefundGatewayResultDto resultDto = new RefundGatewayResultDto();
        resultDto.setTransactionReference(transactionReference);
        resultDto.setPaymentStatus(status);
        resultDto.setCreatedAt(createdAt);
        resultDto.setCardNumber(cardNumber);
        resultDto.setAmount(amount);

        return resultDto;
    }

    private int saveFailedRefund(Integer accountId, BigDecimal amount,
                                 String paymentReference, String refundReference,
                                 LocalDateTime createdAt)
    {
        MockRefundTransaction transaction = new MockRefundTransaction(
                accountId ,amount,
                paymentReference,refundReference,
                createdAt, TransactionType.REFUND, TransactionStatus.FAILED);

        return refundGatewayRepository.saveRefundTransaction(transaction);
    }
}
