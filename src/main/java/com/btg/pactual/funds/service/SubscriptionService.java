package com.btg.pactual.funds.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.btg.pactual.funds.domain.Fund;
import com.btg.pactual.funds.domain.Subscription;
import com.btg.pactual.funds.domain.SubscriptionStatus;
import com.btg.pactual.funds.domain.TransactionRecord;
import com.btg.pactual.funds.domain.TransactionType;
import com.btg.pactual.funds.domain.UserAccount;
import com.btg.pactual.funds.exception.BusinessRuleException;
import com.btg.pactual.funds.exception.InsufficientBalanceException;
import com.btg.pactual.funds.exception.ResourceNotFoundException;
import com.btg.pactual.funds.notification.NotificationService;
import com.btg.pactual.funds.repository.FundRepository;
import com.btg.pactual.funds.repository.SubscriptionRepository;
import com.btg.pactual.funds.repository.TransactionRecordRepository;
import com.btg.pactual.funds.repository.UserAccountRepository;

@Service
public class SubscriptionService {

    private final UserAccountRepository userAccountRepository;
    private final FundRepository fundRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final NotificationService notificationService;

    public SubscriptionService(
            UserAccountRepository userAccountRepository,
            FundRepository fundRepository,
            SubscriptionRepository subscriptionRepository,
            TransactionRecordRepository transactionRecordRepository,
            NotificationService notificationService) {
        this.userAccountRepository = userAccountRepository;
        this.fundRepository = fundRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.transactionRecordRepository = transactionRecordRepository;
        this.notificationService = notificationService;
    }

    public Subscription subscribe(String userId, int fundNumber) {
        UserAccount user = userAccountRepository
                .findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        Fund fund = fundRepository
                .findByFundNumber(fundNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Fondo no encontrado"));

        subscriptionRepository
                .findByUserIdAndFundNumberAndStatus(userId, fundNumber, SubscriptionStatus.ACTIVE)
                .ifPresent(s -> {
                    throw new BusinessRuleException("Ya tiene una suscripción activa a este fondo");
                });

        long required = fund.getMinimumAmountCop();
        if (user.getBalanceCop() < required) {
            throw new InsufficientBalanceException(InsufficientBalanceException.messageForFund(fund.getName()));
        }

        user.setBalanceCop(user.getBalanceCop() - required);
        userAccountRepository.save(user);

        Subscription sub = new Subscription();
        sub.setId(UUID.randomUUID().toString());
        sub.setUserId(userId);
        sub.setFundNumber(fundNumber);
        sub.setFundName(fund.getName());
        sub.setAmountCop(required);
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setCreatedAt(Instant.now());
        subscriptionRepository.save(sub);

        appendTransaction(userId, TransactionType.OPEN, fund, required, user.getBalanceCop());

        notificationService.notifySubscriptionOpened(user, fund);

        return sub;
    }

    public void cancel(String userId, int fundNumber) {
        Subscription sub = subscriptionRepository
                .findByUserIdAndFundNumberAndStatus(userId, fundNumber, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No hay suscripción activa a este fondo"));

        UserAccount user = userAccountRepository
                .findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Fund fund = fundRepository
                .findByFundNumber(fundNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Fondo no encontrado"));

        long refund = sub.getAmountCop();
        user.setBalanceCop(user.getBalanceCop() + refund);
        userAccountRepository.save(user);

        sub.setStatus(SubscriptionStatus.CANCELLED);
        sub.setCancelledAt(Instant.now());
        subscriptionRepository.save(sub);

        appendTransaction(userId, TransactionType.CLOSE, fund, refund, user.getBalanceCop());
    }

    public List<Subscription> listActiveSubscriptions(String userId) {
        return subscriptionRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, SubscriptionStatus.ACTIVE);
    }

    public List<TransactionRecord> listTransactions(String userId) {
        return transactionRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    private void appendTransaction(
            String userId, TransactionType type, Fund fund, long amountCop, long balanceAfterCop) {
        TransactionRecord tx = new TransactionRecord();
        tx.setId(UUID.randomUUID().toString());
        tx.setUserId(userId);
        tx.setType(type);
        tx.setFundNumber(fund.getFundNumber());
        tx.setFundName(fund.getName());
        tx.setAmountCop(amountCop);
        tx.setBalanceAfterCop(balanceAfterCop);
        tx.setCreatedAt(Instant.now());
        transactionRecordRepository.save(tx);
    }
}
