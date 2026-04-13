package com.btg.pactual.funds.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.btg.pactual.funds.domain.Fund;
import com.btg.pactual.funds.domain.Subscription;
import com.btg.pactual.funds.domain.SubscriptionStatus;
import com.btg.pactual.funds.domain.UserAccount;
import com.btg.pactual.funds.exception.BusinessRuleException;
import com.btg.pactual.funds.exception.InsufficientBalanceException;
import com.btg.pactual.funds.notification.NotificationService;
import com.btg.pactual.funds.repository.FundRepository;
import com.btg.pactual.funds.repository.SubscriptionRepository;
import com.btg.pactual.funds.repository.TransactionRecordRepository;
import com.btg.pactual.funds.repository.UserAccountRepository;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private FundRepository fundRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private TransactionRecordRepository transactionRecordRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private SubscriptionService subscriptionService;

    private UserAccount user;
    private Fund fund;

    @BeforeEach
    void setUp() {
        user = new UserAccount();
        user.setId("user-1");
        user.setEmail("a@b.com");
        user.setBalanceCop(500_000L);

        fund = new Fund();
        fund.setFundNumber(4);
        fund.setName("FDO-ACCIONES");
        fund.setMinimumAmountCop(250_000L);
    }

    @Test
    void subscribe_insufficientBalance_usesExactBusinessMessage() {
        user.setBalanceCop(100_000L);
        when(userAccountRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(fundRepository.findByFundNumber(4)).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findByUserIdAndFundNumberAndStatus(
                        "user-1", 4, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> subscriptionService.subscribe("user-1", 4))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("No tiene saldo disponible para vincularse al fondo FDO-ACCIONES");

        verify(userAccountRepository, never()).save(any());
        verify(subscriptionRepository, never()).save(any());
        verify(notificationService, never()).notifySubscriptionOpened(any(), any());
    }

    @Test
    void subscribe_activeDuplicate_fails() {
        when(userAccountRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(fundRepository.findByFundNumber(4)).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findByUserIdAndFundNumberAndStatus(
                        "user-1", 4, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(new Subscription()));

        assertThatThrownBy(() -> subscriptionService.subscribe("user-1", 4))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("suscripción activa");
    }

    @Test
    void subscribe_ok_debitsAndNotifies() {
        when(userAccountRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(fundRepository.findByFundNumber(4)).thenReturn(Optional.of(fund));
        when(subscriptionRepository.findByUserIdAndFundNumberAndStatus(
                        "user-1", 4, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.empty());

        subscriptionService.subscribe("user-1", 4);

        ArgumentCaptor<UserAccount> userCap = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(userCap.capture());
        assertThat(userCap.getValue().getBalanceCop()).isEqualTo(250_000L);

        verify(subscriptionRepository).save(any());
        verify(transactionRecordRepository).save(any());
        verify(notificationService).notifySubscriptionOpened(user, fund);
    }
}
